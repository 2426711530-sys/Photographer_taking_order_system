// 轻量 STOMP 客户端适配器（适用于 uni-app/微信小程序）
// 功能：连接、心跳、订阅/退订、消息分发
import { getCurrentEnvConfig } from './env.js';

function httpToWs(url) {
  if (url.startsWith('https://')) return 'wss://' + url.substring('https://'.length);
  if (url.startsWith('http://')) return 'ws://' + url.substring('http://'.length);
  return url;
}

function buildStompFrame(command, headers = {}, body = '') {
  const headerLines = Object.entries(headers)
    .map(([k, v]) => `${k}:${v}`)
    .join('\n');
  return `${command}\n${headerLines}\n\n${body}\0`;
}

function splitFrames(buffer) {
  // 按 STOMP 的 \0 分帧，去掉空帧
  return buffer
    .split('\0')
    .map(f => f.trim())
    .filter(f => f.length > 0);
}

function parseFrame(text) {
  const sepIndex = text.indexOf('\n\n');
  const headerPart = sepIndex >= 0 ? text.substring(0, sepIndex) : text;
  const bodyPart = sepIndex >= 0 ? text.substring(sepIndex + 2) : '';
  const lines = headerPart.split('\n');
  const command = lines.shift();
  const headers = {};
  for (const line of lines) {
    const i = line.indexOf(':');
    if (i > 0) headers[line.substring(0, i)] = line.substring(i + 1);
  }
  return { command, headers, body: bodyPart };
}

class WsStompManager {
  constructor() {
    this.socketTask = null;
    this.connected = false;
    this.connecting = false;
    this.subscriptions = new Map(); // roomId -> { id, callback }
    this.pendingSubs = []; // 连接前的订阅请求
    this.heartbeatTimer = null;
    this.sessionId = 1;
    this.accessToken = null;
    // 用户私有消息订阅（/user/topic/messages 或 /user/queue/messages）
    this.userMessageCallbacks = new Set();
    this.subscribeUserPending = false;
    this.userSubscribed = false;
  }

  getEndpointUrl() {
    const config = getCurrentEnvConfig();
    const baseUrl = config.baseUrl.replace(/\/$/, '');
    const wsBase = httpToWs(baseUrl);
    // 使用后端注册的 STOMP 端点：/ptos-websocket
    // 将 token 作为查询参数传递，便于后端鉴权（也可改为 cookie/Authorization 视后端支持）
    const url = `${wsBase}/ptos-websocket${this.accessToken ? `?token=${encodeURIComponent(this.accessToken)}` : ''}`;
    return url;
  }

  connect(accessToken) {
    if (this.connected || this.connecting) return;
    this.accessToken = accessToken || this.accessToken;
    const url = this.getEndpointUrl();

    this.connecting = true;
    try {
      // 在 uni-app/微信端使用 uni.connectSocket
      console.log('WS connect URL:', url);
      this.socketTask = uni.connectSocket({
        url,
        // STOMP 子协议（部分服务端会校验）。如遇到 CONNECTED 不返回可开启。
        protocols: ['v12.stomp'],
        success: () => {},
        fail: (err) => {
          console.error('WebSocket 连接失败:', err);
          this.connecting = false;
        }
      });

      this.socketTask.onOpen(() => {
        // 发送 STOMP CONNECT 帧
        const headers = {
          'accept-version': '1.1,1.2',
          'heart-beat': '10000,10000'
        };
        // 为兼容基于 STOMP ChannelInterceptor 的鉴权，附带 Authorization 头
        if (this.accessToken) {
          headers['Authorization'] = `Bearer ${this.accessToken}`;
        }
        const connectFrame = buildStompFrame('CONNECT', headers, '');
        this.socketTask.send({ data: connectFrame });
      });

      this.socketTask.onMessage((evt) => {
        const data = evt.data;
        // 心跳检测或空帧
        if (data === '\n' || data === '\r\n') return;

        const frames = splitFrames(data);
        for (const frameStr of frames) {
          const frame = parseFrame(frameStr);
          console.log('STOMP Frame:', frame.command, frame.headers); // 调试日志

          if (frame.command === 'CONNECTED') {
            this.connected = true;
            this.connecting = false;
            console.log('STOMP Connected');
            this.flushPendingSubs();
            // 启动心跳发送
            this.startHeartbeat();
          } else if (frame.command === 'MESSAGE') {
            // 处理消息推送
            const dest = frame.headers.destination;
            const body = frame.body;
            
            let parsedBody = body;
            try {
                // 尝试解析JSON
                parsedBody = JSON.parse(body);
            } catch (e) {
                // 不是JSON则保持原样
            }

            console.log('收到消息:', dest, parsedBody);

            // 1. 检查是否是用户私有消息 /user/topic/messages
            // Spring 推送回来的 destination 可能是 /user/queue/messages-user{sessionId} 或 /topic/messages-user{sessionId}
            // 或者直接就是 /user/topic/messages (取决于 Broker 实现)
            // 简单起见，只要是订阅了 /user/topic/messages 的回调，我们都尝试触发
            // 或者检查 destination 是否包含 /topic/messages
            
            if (dest && dest.includes('/topic/messages')) {
                this.userMessageCallbacks.forEach(cb => {
                    try { cb(parsedBody, frame); } catch (e) { console.error(e); }
                });
            }

            // 2. 检查是否是房间订阅
            // 遍历所有订阅，看 destination 是否匹配
            this.subscriptions.forEach((sub, roomId) => {
                // 简单的后缀匹配，例如订阅了 /topic/123，消息发到了 /topic/123
                if (dest && dest.endsWith(`/topic/${roomId}`)) {
                    if (sub.callback) sub.callback(parsedBody, frame);
                }
            });
          } else if (frame.command === 'ERROR') {
            console.error('STOMP Error:', frame.headers.message, frame.body);
          }
        }
      });

      this.socketTask.onClose((evt) => {
      this.connected = false;
      this.connecting = false;
      this.stopHeartbeat();
      console.warn('WebSocket 已关闭:', evt);
      // 用户目的地订阅状态复位
      this.userSubscribed = false;
      // 简易重连（指数退避可按需增强）
      setTimeout(() => {
        if (!this.connected) this.connect(this.accessToken);
      }, 3000);
    });

      this.socketTask.onError((err) => {
        console.error('WebSocket 错误:', err);
      });
    } catch (e) {
      console.error('建立 WebSocket 连接异常:', e);
      this.connecting = false;
    }
  }

  startHeartbeat() {
    this.stopHeartbeat();
    this.heartbeatTimer = setInterval(() => {
      try {
        // STOMP 心跳是一个换行（或空消息）；部分服务可接受空字符串
        if (this.socketTask) this.socketTask.send({ data: '\n' });
      } catch (e) {
        console.warn('心跳发送失败:', e);
      }
    }, 25000);
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
  }

  disconnect() {
    try {
      if (this.connected && this.socketTask) {
        const frame = buildStompFrame('DISCONNECT', {}, '');
        this.socketTask.send({ data: frame });
      }
    } catch (_) {}
    if (this.socketTask) {
      try { this.socketTask.close({ code: 1000, reason: 'client close' }); } catch (_) {}
    }
    this.connected = false;
    this.connecting = false;
    this.stopHeartbeat();
  }

  flushPendingSubs() {
    const pending = this.pendingSubs.slice();
    this.pendingSubs = [];
    for (const { roomId, callback } of pending) {
      this.subscribeRoom(roomId, callback);
    }
    // 连接完成后处理用户消息订阅
    if (this.subscribeUserPending && this.userMessageCallbacks && this.userMessageCallbacks.size > 0) {
      this.subscribeUserPending = false;
      this.subscribeUserMessages();
    }
  }

  subscribeRoom(roomId, callback) {
    if (!roomId) return;
    const id = `sub-${roomId}`;
    this.subscriptions.set(roomId, { id, callback });

    if (!this.connected || !this.socketTask) {
      // 连接未就绪，先挂起
      this.pendingSubs.push({ roomId, callback });
      return;
    }

    const frame = buildStompFrame('SUBSCRIBE', {
      id,
      destination: `/topic/${roomId}`
    }, '');
    try {
      this.socketTask.send({ data: frame });
    } catch (e) {
      console.error('订阅发送失败:', e);
    }
  }

  unsubscribeRoom(roomId) {
    const sub = this.subscriptions.get(roomId);
    if (!sub) return;
    this.subscriptions.delete(roomId);

    if (!this.connected || !this.socketTask) return;
    const frame = buildStompFrame('UNSUBSCRIBE', { id: sub.id }, '');
    try { this.socketTask.send({ data: frame }); } catch (e) {}
  }

  sendToApp(destination, payload) {
    if (!this.connected || !this.socketTask) return;
    // destination 例如：/app/chat/send 或你的业务地址
    const body = typeof payload === 'string' ? payload : JSON.stringify(payload || {});
    const frame = buildStompFrame('SEND', {
      destination,
      'content-type': 'application/json'
    }, body);
    try { this.socketTask.send({ data: frame }); } catch (e) {}
  }

  // 订阅用户私有消息，如 /user/topic/messages
  subscribeUserMessages(callback) {
    if (typeof callback === 'function') {
      this.userMessageCallbacks.add(callback);
    }

    if (!this.connected || !this.socketTask) {
      // 连接未就绪，标记待订阅
      this.subscribeUserPending = true;
      return;
    }

    if (this.userSubscribed) {
      // 已订阅过用户目的地，不重复发送 SUBSCRIBE
      return;
    }

    const frame = buildStompFrame('SUBSCRIBE', {
      id: 'sub-user-msg',
      destination: '/user/topic/messages'
    }, '');
    try {
      this.socketTask.send({ data: frame });
      this.userSubscribed = true;
    } catch (e) {
      console.error('用户消息订阅发送失败:', e);
    }
  }
}

const wsManager = new WsStompManager();
export default wsManager;