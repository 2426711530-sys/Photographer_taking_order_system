import { getCurrentEnvConfig } from './env.js'

function normalizeToken(token) {
  if (!token) return ''
  return String(token).replace(/^Bearer\s+/i, '').trim()
}

function httpToWs(url) {
  if (url.startsWith('https://')) return `wss://${url.substring('https://'.length)}`
  if (url.startsWith('http://')) return `ws://${url.substring('http://'.length)}`
  return url
}

function buildStompFrame(command, headers = {}, body = '') {
  const headerLines = Object.entries(headers)
    .map(([key, value]) => `${key}:${value}`)
    .join('\n')
  return `${command}\n${headerLines}\n\n${body}\0`
}

function splitFrames(buffer = '') {
  return String(buffer)
    .split('\0')
    .map(frame => frame.trim())
    .filter(Boolean)
}

function parseFrame(text = '') {
  const sepIndex = text.indexOf('\n\n')
  const headerPart = sepIndex >= 0 ? text.substring(0, sepIndex) : text
  const bodyPart = sepIndex >= 0 ? text.substring(sepIndex + 2) : ''
  const lines = headerPart.split('\n')
  const command = lines.shift()
  const headers = {}

  lines.forEach((line) => {
    const index = line.indexOf(':')
    if (index > 0) {
      headers[line.substring(0, index)] = line.substring(index + 1)
    }
  })

  return { command, headers, body: bodyPart }
}

class WsStompManager {
  constructor() {
    this.socketTask = null
    this.connected = false
    this.connecting = false
    this.subscriptions = new Map()
    this.pendingSubs = []
    this.pendingMessages = []
    this.heartbeatTimer = null
    this.accessToken = null
    this.userMessageCallbacks = new Set()
    this.subscribeUserPending = false
    this.userSubscribed = false
  }

  getEndpointUrl() {
    const config = getCurrentEnvConfig()
    const baseUrl = (config.baseUrl || '').replace(/\/$/, '')
    const wsBase = httpToWs(baseUrl)
    return `${wsBase}/ptos-websocket${this.accessToken ? `?token=${encodeURIComponent(this.accessToken)}` : ''}`
  }

  connect(accessToken) {
    if (this.connected || this.connecting) return true
    this.accessToken = normalizeToken(accessToken || this.accessToken || uni.getStorageSync('token'))

    if (!this.accessToken) return false

    const url = this.getEndpointUrl()
    this.connecting = true

    try {
      this.socketTask = uni.connectSocket({
        url,
        protocols: ['v12.stomp'],
        success: () => {},
        fail: (err) => {
          console.error('WebSocket connect failed:', err)
          this.connecting = false
        }
      })

      this.socketTask.onOpen(() => {
        const headers = {
          'accept-version': '1.1,1.2',
          'heart-beat': '10000,10000'
        }
        if (this.accessToken) {
          headers.Authorization = `Bearer ${this.accessToken}`
        }
        this.socketTask.send({ data: buildStompFrame('CONNECT', headers, '') })
      })

      this.socketTask.onMessage((evt) => {
        if (evt.data === '\n' || evt.data === '\r\n') return

        splitFrames(evt.data).forEach((frameStr) => {
          const frame = parseFrame(frameStr)

          if (frame.command === 'CONNECTED') {
            this.connected = true
            this.connecting = false
            this.flushPendingSubs()
            this.flushPendingMessages()
            this.startHeartbeat()
            return
          }

          if (frame.command === 'MESSAGE') {
            const destination = frame.headers.destination || ''
            let payload = frame.body

            try {
              payload = JSON.parse(frame.body)
            } catch (_) {}

            if (destination.includes('/topic/messages')) {
              this.userMessageCallbacks.forEach((callback) => {
                try {
                  callback(payload, frame)
                } catch (error) {
                  console.error(error)
                }
              })
            }

            this.subscriptions.forEach((sub, roomId) => {
              if (destination.endsWith(`/topic/${roomId}`) && typeof sub.callback === 'function') {
                sub.callback(payload, frame)
              }
            })
            return
          }

          if (frame.command === 'ERROR') {
            console.error('STOMP error:', frame.headers.message, frame.body)
          }
        })
      })

      this.socketTask.onClose((evt) => {
        this.connected = false
        this.connecting = false
        this.userSubscribed = false
        this.stopHeartbeat()
        console.warn('WebSocket closed:', evt)

        setTimeout(() => {
          if (!this.connected) {
            this.connect(this.accessToken)
          }
        }, 3000)
      })

      this.socketTask.onError((err) => {
        console.error('WebSocket error:', err)
      })
    } catch (error) {
      console.error('Create WebSocket failed:', error)
      this.connecting = false
      return false
    }

    return true
  }

  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      try {
        if (this.socketTask) {
          this.socketTask.send({ data: '\n' })
        }
      } catch (error) {
        console.warn('Heartbeat failed:', error)
      }
    }, 25000)
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  disconnect() {
    try {
      if (this.connected && this.socketTask) {
        this.socketTask.send({ data: buildStompFrame('DISCONNECT', {}, '') })
      }
    } catch (_) {}

    if (this.socketTask) {
      try {
        this.socketTask.close({ code: 1000, reason: 'client close' })
      } catch (_) {}
    }

    this.connected = false
    this.connecting = false
    this.userSubscribed = false
    this.stopHeartbeat()
  }

  flushPendingSubs() {
    const pending = this.pendingSubs.slice()
    this.pendingSubs = []
    pending.forEach(({ roomId, callback }) => this.subscribeRoom(roomId, callback))

    if (this.subscribeUserPending && this.userMessageCallbacks.size > 0) {
      this.subscribeUserPending = false
      this.subscribeUserMessages()
    }
  }

  flushPendingMessages() {
    if (!this.connected || !this.socketTask || this.pendingMessages.length === 0) return

    const queue = this.pendingMessages.slice()
    this.pendingMessages = []
    queue.forEach(({ destination, payload }) => {
      this.sendToApp(destination, payload)
    })
  }

  subscribeRoom(roomId, callback) {
    if (!roomId) return

    const id = `sub-${roomId}`
    this.subscriptions.set(roomId, { id, callback })

    if (!this.connected || !this.socketTask) {
      this.pendingSubs.push({ roomId, callback })
      return
    }

    try {
      this.socketTask.send({
        data: buildStompFrame('SUBSCRIBE', {
          id,
          destination: `/topic/${roomId}`
        }, '')
      })
    } catch (error) {
      console.error('Subscribe room failed:', error)
    }
  }

  unsubscribeRoom(roomId) {
    const sub = this.subscriptions.get(roomId)
    if (!sub) return

    this.subscriptions.delete(roomId)

    if (!this.connected || !this.socketTask) return

    try {
      this.socketTask.send({
        data: buildStompFrame('UNSUBSCRIBE', { id: sub.id }, '')
      })
    } catch (_) {}
  }

  sendToApp(destination, payload) {
    if (!destination) return false

    if (!this.connected || !this.socketTask) {
      const token = normalizeToken(this.accessToken || uni.getStorageSync('token'))
      if (!token) return false

      this.pendingMessages.push({ destination, payload })
      this.connect(token)
      return true
    }

    const body = typeof payload === 'string' ? payload : JSON.stringify(payload || {})
    const frame = buildStompFrame('SEND', {
      destination,
      'content-type': 'application/json'
    }, body)

    try {
      this.socketTask.send({ data: frame })
      return true
    } catch (error) {
      console.error('Send message failed:', error)
      this.pendingMessages.push({ destination, payload })
      return false
    }
  }

  subscribeUserMessages(callback) {
    if (typeof callback === 'function') {
      this.userMessageCallbacks.add(callback)
    }

    if (!this.connected || !this.socketTask) {
      this.subscribeUserPending = true
      const token = normalizeToken(this.accessToken || uni.getStorageSync('token'))
      if (token) {
        this.connect(token)
      }
      return
    }

    if (this.userSubscribed) return

    try {
      this.socketTask.send({
        data: buildStompFrame('SUBSCRIBE', {
          id: 'sub-user-msg',
          destination: '/user/topic/messages'
        }, '')
      })
      this.userSubscribed = true
    } catch (error) {
      console.error('Subscribe user messages failed:', error)
    }
  }
}

const wsManager = new WsStompManager()

export default wsManager
