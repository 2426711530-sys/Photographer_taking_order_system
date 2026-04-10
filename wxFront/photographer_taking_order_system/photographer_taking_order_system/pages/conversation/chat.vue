<template>
  <view class="chat-container">
    <scroll-view class="chat-scroll" :scroll-y="true" :scroll-top="scrollTop" @scroll="onScroll">
      <view class="chat-header">
        <image class="chat-avatar" :src="targetAvatar" mode="aspectFill" />
        <text class="chat-title">{{ targetName }}</text>
      </view>

      <view class="chat-list">
        <view v-for="(m, idx) in messages" :key="idx" :class="['chat-row', m.self ? 'me' : 'other']">
          <image class="bubble-avatar" :src="m.self ? myAvatar : targetAvatar" mode="aspectFill" />
          <view class="bubble">
            <image v-if="m.messageType === 'IMAGE'" :src="m.content" mode="widthFix" class="bubble-image" @click="previewImage(m.content)" />
            <text v-else class="bubble-text">{{ m.content }}</text>
            <text class="bubble-time">{{ m.time }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="chat-input-bar">
      <input class="chat-input" v-model="inputText" placeholder="输入消息..." confirm-type="send" @confirm="sendMessage" />
      <view class="chat-plus" @click="togglePanel">+</view>
      <button class="chat-send" type="primary" @click="sendMessage" v-if="inputText">发送</button>
      <button class="chat-send" type="primary" v-else disabled>发送</button>
    </view>

    <view class="chat-panel" v-if="showPanel">
      <view class="panel-item" @click="chooseImage">
        <image src="/static/message.png" class="panel-icon" mode="aspectFit" />
        <text class="panel-text">照片</text>
      </view>
      <view class="panel-item">
        <image src="/static/home.png" class="panel-icon" mode="aspectFit" />
        <text class="panel-text">位置</text>
      </view>
    </view>
  </view>
</template>

<script>
import wsManager from '@/utils/ws.js'
import { request } from '@/utils/request.js'
import { getCurrentEnvConfig } from '@/utils/env.js'
import { pollImageAvailability } from '@/utils/image-tools.js'

export default {
  data() {
    return {
      convId: '',
      targetUserId: '',
      targetName: '会话对象',
      targetAvatar: '/static/logo.png',
      myAvatar: '/static/logo.png',
      messages: [],
      inputText: '',
      scrollTop: 0,
      showPanel: false
    }
  },
  onLoad(options) {
    this.convId = options.convId || ''
    this.targetUserId = options.targetUserId || ''
    this.targetName = decodeURIComponent(options.targetName || '会话对象')
    this.targetAvatar = decodeURIComponent(options.targetAvatar || '/static/logo.png')

    // 检查当前用户ID是否存在
    const uid = uni.getStorageSync('userId')
    if (!uid) {
      console.warn('本地存储缺少 userId，历史消息可能无法正确区分发送者')
      // 尝试重新获取或提示用户
      // uni.showToast({ title: '用户信息缺失，请重新登录', icon: 'none' })
    }

    // 进入页面后优先加载最近消息历史
    if (this.convId) {
      this.loadHistory()
    }

    // 订阅用户私有消息并按会话ID过滤
    wsManager.subscribeUserMessages((msg) => {
      try {
        const cid = msg?.conversationId || msg?.cid
        if (!cid || cid !== this.convId) return
        const content = msg?.content || ''
        const ts = msg?.timestamp || Date.now()
        const timeStr = new Date(ts).toLocaleString()
        const senderId = msg?.senderId
        const messageType = msg?.messageType || 'TEXT' // 获取消息类型
        const self = senderId ? this.isSelf(senderId) : false
        
        // 简单去重：如果是自己发送的消息，且内容已存在于列表中（通常是本地回显），则不添加
        if (self) {
             const exists = this.messages.some(m => 
                 (m.content === content && m.self) || 
                 (m.serverUrl === content && m.self) // 检查待处理的本地消息
             );
             if (exists) return; 
        }
        
        this.messages = [...this.messages, { content, time: timeStr, self, senderId, messageType }]
        this.$nextTick(() => this.scrollToBottom())
      } catch (_) {}
    })

    // 可选：拉取历史消息（若后端提供）
    // this.loadHistory()
  },
  onUnload() {
    if (this.convId) wsManager.unsubscribeRoom(this.convId)
  },
  methods: {
    isSelf(senderId) {
      try {
        const uid = uni.getStorageSync('userId')
        return uid && String(uid) === String(senderId)
      } catch (_) { return false }
    },
    scrollToBottom() {
      // 简化处理：每次追加消息后滚到底
      this.scrollTop = this.scrollTop + 100
    },
    onScroll() {},
    togglePanel() {
      this.showPanel = !this.showPanel
      if (this.showPanel) {
        this.$nextTick(() => this.scrollToBottom())
      }
    },
    previewImage(url) {
      uni.previewImage({
        urls: [url]
      })
    },
    chooseImage() {
      uni.chooseImage({
        count: 9, // 支持选择多张
        sizeType: ['original', 'compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const tempFilePaths = res.tempFilePaths;
          // 遍历处理每一张图片
          tempFilePaths.forEach(path => {
             // 1. 本地回显（构造临时消息）
             const tempMsg = {
                 content: path,
                 time: new Date().toLocaleString(),
                 self: true,
                 senderId: uni.getStorageSync('userId'),
                 messageType: 'IMAGE',
                 isLocal: true // 标记为本地消息
             };
             this.messages.push(tempMsg);
             this.$nextTick(() => this.scrollToBottom());
             
             // 2. 压缩并上传
             this.compressAndUpload(path, tempMsg);
          });
          this.showPanel = false; // 选择后关闭面板
        }
      });
    },
    compressAndUpload(filePath, tempMsg) {
        // 调用微信小程序图片压缩接口
        uni.compressImage({
            src: filePath,
            quality: 80, // 压缩质量
            success: (res) => {
                console.log('压缩成功', res.tempFilePath);
                this.uploadSingleImage(res.tempFilePath, tempMsg);
            },
            fail: (err) => {
                console.error('压缩失败，使用原图', err);
                this.uploadSingleImage(filePath, tempMsg);
            }
        });
    },
    uploadSingleImage(filePath, tempMsg) {
        const config = getCurrentEnvConfig();
        const token = uni.getStorageSync('token');
        
        uni.uploadFile({
            url: config.baseUrl + '/upload/', // 使用单文件上传接口
            filePath: filePath,
            name: 'fill',
            formData: {
                folder: 'chat'
            },
            header: {
                'Authorization': token.startsWith('Bearer ') ? token : 'Bearer ' + token,
                ...(config.baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
            },
            success: (res) => {
                try {
                    const data = JSON.parse(res.data);
                    if (data.code === 200) {
                        // 上传成功，发送WS消息
                        const serverUrl = data.data.url;
                        
                        // 发送消息
                        this.sendImageMessage(serverUrl);
                        
                        // 标记该临时消息对应的服务端URL，用于去重判断
                        tempMsg.serverUrl = serverUrl;

                        // 轮询检测图片链接是否可用
                        pollImageAvailability(serverUrl).then(() => {
                            // 图片可用后，更新本地消息内容为服务器URL
                            tempMsg.content = serverUrl;
                            delete tempMsg.isLocal; 
                        }).catch(e => {
                            console.warn('图片轮询失败，保留本地路径显示', e);
                            // 即使失败，也可以选择保留 isLocal 状态，或者不做任何处理
                            // 用户要求访问失败就回显本地路径，所以这里不做替换
                        });
                    } else {
                        uni.showToast({ title: '上传失败: ' + (data.message || '未知错误'), icon: 'none' });
                    }
                } catch (e) {
                    console.error('解析失败', e);
                }
            },
            fail: (err) => {
                console.error('上传网络错误', err);
                uni.showToast({ title: '网络错误', icon: 'none' });
            }
        });
    },
    // 保留旧的 uploadImages 方法以防其他地方调用，但当前 chooseImage 已不再使用它
    async uploadImages(filePaths) {
      if (!filePaths || filePaths.length === 0) return;

      uni.showLoading({ title: '上传中...' });

      try {
        // 简单实现：逐个上传或使用 Promise.all
        // 注意：uni.uploadFile 只能一次传一个文件。
        // 用户的后端接口 /upload/multi 可能支持 multipart/form-data 的多文件，
        // 但 uni.uploadFile 在小程序端一次请求只能带一个 filePath。
        // 除非我们在 App/H5 端使用 FormData。
        // 为了兼容性，这里假设我们需要对每个文件调用一次上传，
        // 或者后端接口其实是支持单次多文件但我们需要看环境。
        // 鉴于用户说接口返回 List<Vo>，我们尝试构造一个循环上传，
        // 但用户描述 "这个接口会返回Result<List<UploadImageFileVo>>"，
        // 这暗示这可能是一个支持多文件的接口。
        // 在 uni-app 中，如果支持多文件上传（App/H5），可以使用 files 参数。
        // 如果是小程序，files 参数兼容性较差，通常循环调用。
        // 这里我们先尝试使用循环单文件上传，然后收集结果。
        // 如果用户强调用 /upload/multi 且一次性返回 list，那可能是针对 H5/App 的。
        // 我们这里采用通用的循环上传策略，每次上传一张，模拟多张效果。
        // 或者如果必须调用 /upload/multi 且一次传多张，需要使用 files 参数（仅 App/H5）。
        
        // 修正策略：既然是 photographer_taking_order_system，可能是多端。
        // 我们先尝试用 uni.uploadFile 的 files 参数（如果支持）。
        // 如果不支持（如微信小程序），则回退到循环上传。
        
        // 检查环境
        // #ifdef H5 || APP-PLUS
        /*
        const files = filePaths.map((path, index) => ({
           name: 'files', // 后端接收的字段名，通常是 files 或 file
           uri: path 
        }));
        // 这里需要确认后端字段名，用户未提供，通常是 'files'
        */
        // #endif
        
        // 为了稳妥和适应 "一条一条发送url" 的需求，
        // 我们循环上传，拿到一个发一个，或者全部传完再发。
        // 用户说："把这个返回的list只需要url，然后按照返回list的顺序一条一条的发送url"
        // 这意味着可能是一次请求上传了多张，然后返回了一个列表。
        // 让我们尝试用 files 参数（仅限支持的平台）。
        // 但考虑到微信小程序是主流，uni.uploadFile 不支持 files 参数传多文件。
        // 微信小程序只能一次传一个。
        // 所以我们必须模拟：
        // 方案 A: 循环调用 uni.uploadFile (调用 /upload/multi 但每次只传一个文件，后端应该能处理 List 包含 1 个元素)
        
        const config = getCurrentEnvConfig();
        const uploadUrl = config.baseUrl + '/upload/multi';
        const token = uni.getStorageSync('token');
        
        // 循环上传
        for (let i = 0; i < filePaths.length; i++) {
          await new Promise((resolve, reject) => {
            uni.uploadFile({
              url: uploadUrl, 
              filePath: filePaths[i],
              name: 'fills', // 后端参数名为 fills
              formData: {
                folder: 'chat' // 指定上传目录
              },
              header: {
                'Authorization': token.startsWith('Bearer ') ? token : 'Bearer ' + token,
                ...(config.baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
              },
              success: (uploadFileRes) => {
                if (uploadFileRes.statusCode === 200) {
                  try {
                    const data = JSON.parse(uploadFileRes.data);
                    if (data.code === 200 || data.code === 0 || data.success) { // 兼容常见结构
                      const list = data.data || [];
                      // 遍历结果列表发送消息
                      list.forEach(imgVo => {
                        if (imgVo && imgVo.url) {
                          this.sendImageMessage(imgVo.url);
                        }
                      });
                      resolve();
                    } else {
                      reject(new Error(data.message || '上传失败'));
                    }
                  } catch (e) {
                    reject(e);
                  }
                } else {
                  reject(new Error('HTTP ' + uploadFileRes.statusCode));
                }
              },
              fail: (err) => {
                reject(err);
              }
            });
          });
        }
        
        uni.hideLoading();
      } catch (e) {
        uni.hideLoading();
        console.error('上传图片失败:', e);
        uni.showToast({ title: '上传图片失败', icon: 'none' });
      }
    },
    async sendImageMessage(url) {
        try {
        const receiverId = this.targetUserId || this.guessPeerId()
        if (!receiverId) {
          try { uni.showToast({ title: '缺少接收方ID', icon: 'none' }) } catch (_) {}
          return
        }
        wsManager.sendToApp('/app/chat/send', {
          conversationId: this.convId,
          receiverId: receiverId,
          messageType: 'IMAGE', // 明确标识为图片类型
          content: url
        })
      } catch (e) {
        console.warn('通过WS发送图片失败:', e)
      }
    },
    async sendMessage() {
      const text = (this.inputText || '').trim()
      if (!text) return
      // const now = new Date().toLocaleString()
      // 移除本地回显，完全依赖 WebSocket 推送更新
      // this.messages = [...this.messages, { content: text, time: now, self: true }]
      this.inputText = ''
      // this.$nextTick(() => this.scrollToBottom())

      // 通过 STOMP 发送（后端需实现 /app/chat/send 或业务地址）
      try {
        const receiverId = this.targetUserId || this.guessPeerId()
        if (!receiverId) {
          try { uni.showToast({ title: '缺少接收方ID', icon: 'none' }) } catch (_) {}
          return
        }
        wsManager.sendToApp('/app/chat/send', {
          conversationId: this.convId,
          receiverId: receiverId,
          messageType: 'TEXT',
          content: text
        })
      } catch (e) {
        console.warn('通过WS发送失败:', e)
        uni.showToast({ title: '发送失败', icon: 'none' })
      }
    },
    guessPeerId() {
      // 从历史消息中找最近的非自己消息的 senderId 作为对方用户ID
      for (let i = this.messages.length - 1; i >= 0; i--) {
        const m = this.messages[i]
        if (m && m.senderId && !m.self) return m.senderId
      }
      return null
    },
    async loadHistory() {
      if (!this.convId) return
      try {
        const res = await request({
          url: `/client/conversation/${this.convId}/messages`,
          method: 'GET',
          data: { limit: 50 }
        })
        // 兼容 Result.success(data) 或直接数组
        const raw = (res && res.data && res.data.data !== undefined) ? res.data.data : (res && res.data ? res.data : [])
        const list = Array.isArray(raw) ? raw : []
        
        // Debug: 打印第一条消息结构以排查 senderId 字段
        if (list.length > 0) {
          console.log('Historical message sample:', list[0])
        }

        // 标准化字段
        const normalized = list.map((m) => {
          const content = m.content || m.text || m.message || m.msg || ''
          const ts = m.timestamp || m.time || m.createdAt || m.createdTime || m.sendTime || Date.now()
          // 尝试多种字段名获取发送者ID
          const senderId = m.senderId || m.fromUserId || m.fromId || m.userId || m.sender || m.from
          const messageType = m.messageType || 'TEXT' // 获取消息类型
          
          return {
            content,
            time: ts ? new Date(ts).toLocaleString() : '',
            self: this.isSelf(senderId),
            senderId: senderId, // 必须保存 senderId 供 guessPeerId 使用
            messageType
          }
        })
        // 按时间升序显示，若 ts 缺失则保持原顺序
        // 因为我们已将 ts 转成字符串，先临时按原列表索引排序以避免无 ts 排序错误
        this.messages = normalized
        this.$nextTick(() => this.scrollToBottom())
      } catch (e) {
        console.warn('加载历史消息失败:', e)
        try { uni.showToast({ title: '加载历史消息失败', icon: 'none' }) } catch (_) {}
      }
    }
  }
}
</script>

<style>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f5f5;
}
.chat-scroll { flex: 1; }
.chat-header {
  display: flex;
  align-items: center;
  padding: 10px;
}
.chat-avatar { width: 36px; height: 36px; border-radius: 50%; margin-right: 8px; }
.chat-title { font-size: 16px; font-weight: bold; color: #333; }
.chat-list { padding: 10px; }
.chat-row { display: flex; margin-bottom: 10px; align-items: flex-end; }
.chat-row.other { flex-direction: row; }
.chat-row.me { flex-direction: row-reverse; }
.bubble-avatar { width: 28px; height: 28px; border-radius: 50%; margin: 0 6px; }
.bubble { max-width: 70%; background: #fff; border-radius: 8px; padding: 8px 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.chat-row.me .bubble { background: #d9f0ff; }
.bubble-text { font-size: 14px; color: #333; }
.bubble-time { display: block; font-size: 10px; color: #999; margin-top: 4px; text-align: right; }
.chat-input-bar { display: flex; padding: 8px; background: #fff; border-top: 1px solid #eee; align-items: center; }
.chat-input { flex: 1; border: 1px solid #ddd; border-radius: 6px; padding: 8px; margin-right: 8px; }
.chat-plus { width: 36px; height: 36px; border-radius: 50%; border: 1px solid #ccc; color: #666; font-size: 24px; line-height: 34px; text-align: center; margin-right: 8px; }
.chat-send { width: 80px; height: 36px; line-height: 36px; font-size: 14px; padding: 0; }

.chat-panel {
  height: 150px;
  background: #f5f5f5;
  border-top: 1px solid #eee;
  display: flex;
  padding: 20px;
}
.panel-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 30px;
}
.panel-icon {
  width: 60px;
  height: 60px;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 8px;
}
.panel-text {
  font-size: 12px;
  color: #666;
}
.bubble-image {
  max-width: 100%;
  border-radius: 4px;
}
</style>







