<template>
  <view class="page">
    <view class="topbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="topbar-inner">
        <view class="nav-btn" @click="goBack">
          <view class="nav-arrow"></view>
        </view>
        <image
          v-if="targetAvatar && !targetAvatarLoadFailed"
          class="topbar-avatar"
          :src="targetAvatar"
          mode="aspectFill"
          @error="targetAvatarLoadFailed = true"
        />
        <view v-else class="topbar-avatar topbar-avatar--fallback">
          <text class="avatar-fallback__text">{{ getInitial(targetName) }}</text>
        </view>
        <view class="topbar-meta">
          <text class="topbar-name">{{ targetName || '会话' }}</text>
          <text class="topbar-sub">{{ topbarSubtitle }}</text>
        </view>
        <view class="nav-btn nav-btn--ghost">
          <text class="nav-dots">...</text>
        </view>
      </view>
    </view>

    <scroll-view class="scroll" scroll-y :scroll-into-view="scrollIntoView">
      <view class="order-stack" v-if="orderCards.length">
        <view class="order-stack__deck" @click="toggleOrderStack">
          <view
            v-for="(card, index) in deckCards"
            :key="card.orderNo || index"
            class="order-stack__layer"
            :class="{ 'order-stack__layer--active': orderCard && card.orderNo === orderCard.orderNo }"
            :style="getDeckStyle(index)"
          >
            <view class="order-stack__layer-top">
              <text class="order-stack__layer-title">{{ card.orderTitle || orderTitleFallback || '预约单' }}</text>
              <text class="order-stack__layer-status">{{ statusText(card.orderStatus) }}</text>
            </view>
            <text class="order-stack__layer-sub">{{ card.bookingTime || '待确认时间' }}</text>
            <text class="order-stack__layer-no">订单号 {{ card.orderNo || '生成中' }}</text>
          </view>
        </view>

        <view class="order-stack__toggle" @click="toggleOrderStack">
          <text class="order-stack__toggle-text">
            {{ orderStackExpanded ? '收起预约单' : `展开查看全部预约单(${orderCards.length})` }}
          </text>
        </view>

        <view class="order-stack__expanded" v-if="orderStackExpanded">
          <scroll-view class="order-stack__list" scroll-y>
            <view
              v-for="(card, index) in orderCards"
              :key="card.orderNo || index"
              class="order-stack__item"
              :class="{ 'order-stack__item--active': orderCard && card.orderNo === orderCard.orderNo }"
              @click="selectOrderCard(card)"
            >
              <view class="order-stack__item-main">
                <text class="order-stack__item-title">{{ card.orderTitle || '预约单' }}</text>
                <text class="order-stack__item-time">{{ card.bookingTime || '待确认时间' }}</text>
              </view>
              <text class="order-stack__item-badge">{{ statusText(card.orderStatus) }}</text>
            </view>
          </scroll-view>
        </view>

        <view class="ticket-banner" v-if="orderCard">
          <view class="ticket-banner__head">
            <view class="ticket-banner__title-wrap">
              <text class="ticket-banner__title">{{ orderCard.orderTitle || orderTitleFallback || '预约单' }}</text>
              <text class="ticket-banner__desc">订单号 {{ orderCard.orderNo || '生成中' }}</text>
            </view>
            <text class="ticket-banner__status">{{ statusText(orderCard.orderStatus) }}</text>
          </view>

          <view class="ticket-banner__meta">
            <text class="ticket-chip">{{ orderCard.bookingTime || bookingTimeFallback || '待确认时间' }}</text>
            <text class="ticket-chip">{{ orderCard.numberOfPeople || '-' }}人</text>
            <text class="ticket-chip" v-if="orderCard.photographerPhone">{{ orderCard.photographerPhone }}</text>
          </view>

          <view class="ticket-banner__meta ticket-banner__meta--detail">
            <text class="ticket-detail" v-if="orderCard.serviceLocation">地点 {{ orderCard.serviceLocation }}</text>
            <text class="ticket-detail" v-if="orderCard.contactName">联系人 {{ orderCard.contactName }}</text>
            <text class="ticket-detail" v-if="orderCard.contactPhone">电话 {{ orderCard.contactPhone }}</text>
          </view>

          <view class="ticket-banner__actions">
            <view class="mini-action" @click="copyOrderNo">复制订单号</view>
            <view class="mini-action" @click="callPhotographer">电话</view>
            <view class="mini-action mini-action--primary" @click="viewOrder">查看详情</view>
          </view>
        </view>
      </view>

      <view class="chat-list">
        <view
          v-for="(item, index) in messages"
          :key="item.localId || item.messageId || index"
          :id="`msg-${index}`"
          :class="['message-row', item.self ? 'me' : 'other']"
        >
          <image
            v-if="item.self ? (myAvatar && !myAvatarLoadFailed) : (targetAvatar && !targetAvatarLoadFailed)"
            class="bubble-avatar"
            :src="item.self ? myAvatar : targetAvatar"
            mode="aspectFill"
            @error="handleBubbleAvatarError(item.self)"
          />
          <view v-else class="bubble-avatar bubble-avatar--fallback">
            <text class="avatar-fallback__text">{{ getInitial(item.self ? myNickname : targetName) }}</text>
          </view>
          <view class="bubble-wrap">
            <view v-if="!item.self" class="bubble-name">{{ targetName || '对方' }}</view>
            <view :class="['bubble', item.messageType === 'ORDER_CARD' ? 'bubble-order' : '']">
              <image
                v-if="item.messageType === 'IMAGE'"
                class="bubble-image"
                :src="item.content"
                mode="widthFix"
                @click="previewImage(item.content)"
              />
              <view v-else-if="item.messageType === 'ORDER_CARD'" class="bubble-order__inner">
                <text class="bubble-order__title">共享了一张预约单</text>
                <text class="bubble-order__text">{{ item.content }}</text>
              </view>
              <text v-else class="bubble-text">{{ item.content }}</text>
            </view>
            <text class="bubble-time" :class="{ 'bubble-time--me': item.self }">{{ item.time }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="toolbar">
      <view class="voice-btn">
        <text class="voice-icon">Mic</text>
      </view>
      <input class="input" v-model="inputText" placeholder="发消息..." confirm-type="send" @confirm="sendMessage" />
      <view class="send-btn" :class="{ disabled: !inputText.trim() }" @click="sendMessage">发送</view>
      <view class="plus-btn" @click="togglePanel">+</view>
    </view>

    <view class="panel" v-if="showPanel">
      <view class="panel-item" @click="chooseImage">
        <image src="/static/message.png" class="panel-icon" mode="aspectFit" />
        <text class="panel-text">照片</text>
      </view>
    </view>
  </view>
</template>

<script>
import wsManager from '@/utils/ws.js'
import { request } from '@/utils/request.js'
import { getCurrentEnvConfig } from '@/utils/env.js'

export default {
  data() {
    return {
      convId: '',
      targetUserId: '',
      targetName: '',
      targetAvatar: '',
      myAvatar: '',
      myNickname: '',
      myAvatarLoadFailed: false,
      targetAvatarLoadFailed: false,
      inputText: '',
      messages: [],
      showPanel: false,
      scrollIntoView: '',
      pageActive: false,
      statusBarHeight: 20,
      orderNoFallback: '',
      orderTitleFallback: '',
      bookingTimeFallback: '',
      orderStatusFallback: '',
      orderCard: null,
      orderCards: [],
      orderStackExpanded: false
    }
  },
  computed: {
    topbarSubtitle() {
      if (this.orderCard?.bookingTime) return this.orderCard.bookingTime
      if (this.bookingTimeFallback) return this.bookingTimeFallback
      return '在线沟通中'
    },
    deckCards() {
      return (this.orderCards || []).slice(0, 3)
    }
  },
  onLoad(options) {
    this.pageActive = true
    const systemInfo = uni.getSystemInfoSync ? uni.getSystemInfoSync() : {}
    this.statusBarHeight = systemInfo.statusBarHeight || 20
    this.convId = options.convId || ''
    this.targetUserId = options.targetUserId || ''
    this.targetName = decodeURIComponent(options.targetName || '')
    this.targetAvatar = decodeURIComponent(options.targetAvatar || '')
    this.orderNoFallback = decodeURIComponent(options.orderNo || '')
    this.orderTitleFallback = decodeURIComponent(options.orderTitle || '')
    this.bookingTimeFallback = decodeURIComponent(options.bookingTime || '')
    this.orderStatusFallback = decodeURIComponent(options.orderStatus || '')

    this.restoreCurrentUser()
    this.orderCard = {
      orderNo: this.orderNoFallback,
      orderTitle: this.orderTitleFallback,
      bookingTime: this.bookingTimeFallback,
      orderStatus: this.orderStatusFallback === '' ? null : Number(this.orderStatusFallback),
      photographerName: this.targetName
    }
    this.orderCards = this.orderCard.orderNo ? [this.orderCard] : []

    this.loadHistory()
    this.loadCurrentUserProfile()
    this.loadContext()
    this.clearUnread()

    wsManager.subscribeUserMessages((msg) => {
      if (!this.pageActive) return
      if (!msg?.conversationId || msg.conversationId !== this.convId) return
      this.receiveMessage(msg)
    })

    this.handleProfileUpdated = (payload = {}) => {
      const nickName = payload.wxNickName || payload.wxNickname || ''
      const avatar = payload.wxAvatar || ''
      if (nickName) this.myNickname = nickName
      this.myAvatar = avatar
      this.myAvatarLoadFailed = false
    }
    uni.$on('user-profile-updated', this.handleProfileUpdated)
  },
  onUnload() {
    this.pageActive = false
    if (this.handleProfileUpdated) {
      uni.$off('user-profile-updated', this.handleProfileUpdated)
    }
  },
  methods: {
    restoreCurrentUser() {
      try {
        const raw = uni.getStorageSync('userInfo')
        if (!raw) return
        const userInfo = JSON.parse(raw)
        this.myAvatar = userInfo.avatarUrl || userInfo.wxAvatar || ''
        this.myNickname = userInfo.nickName || userInfo.wxNickName || userInfo.wxNickname || ''
        this.myAvatarLoadFailed = false
      } catch (e) {
        console.error('restore current user failed', e)
      }
    },
    async loadCurrentUserProfile() {
      try {
        const res = await request({
          url: '/client/user/profile',
          method: 'GET'
        })
        const data = res?.data?.data
        if (!data) return
        if (data.wxAvatar) {
          this.myAvatar = data.wxAvatar
          this.myAvatarLoadFailed = false
        }
        if (data.wxNickName) {
          this.myNickname = data.wxNickName
        }
      } catch (e) {
        console.error('load current user profile failed', e)
      }
    },
    async loadHistory() {
      try {
        const res = await request({
          url: `/client/conversation/${this.convId}/messages`,
          method: 'GET',
          data: { limit: 50 }
        })
        const list = res?.data?.data || []
        this.messages = list.map((item, index) => this.normalizeMessage(item, index))
        this.scrollToBottom()
      } catch (e) {
        console.error('load history failed', e)
      }
    },
    async loadContext() {
      try {
        const res = await request({
          url: `/client/conversation/${this.convId}/context`,
          method: 'GET',
          data: { orderNo: this.orderNoFallback || '' }
        })
        const data = res?.data?.data
        if (!data) return
        if (data.nickName) this.targetName = data.nickName
        if (data.avatar) {
          this.targetAvatar = data.avatar
          this.targetAvatarLoadFailed = false
        }
        if (data.partnerUserId) this.targetUserId = data.partnerUserId
        if (data.orderCards?.length) {
          this.applyOrderCards(data.orderCards)
        } else if (data.orderCard) {
          this.applyOrderCards([data.orderCard])
        }
      } catch (e) {
        console.error('load context failed', e)
      }
    },
    async clearUnread() {
      try {
        await request({ url: `/client/conversation/${this.convId}/read`, method: 'POST' })
      } catch (e) {
        console.error('clear unread failed', e)
      }
    },
    normalizeMessage(item, index) {
      const senderId = item.senderId || item.fromUserId
      return {
        localId: item.localId || `history-${index}`,
        messageId: item.messageId,
        senderId,
        self: String(senderId) === String(uni.getStorageSync('userId')),
        content: item.content || '',
        messageType: item.messageType || 'TEXT',
        time: this.formatDateTime(item.timestamp || item.time)
      }
    },
    receiveMessage(item) {
      if (item.messageType === 'ORDER_CARD' || item.messageType === 'ORDER_STATUS_CHANGED') {
        this.loadContext()
      }
      const normalized = this.normalizeMessage(item, Date.now())
      const exists = this.messages.some(msg => msg.messageId && msg.messageId === normalized.messageId)
      if (exists) return
      this.messages.push(normalized)
      this.scrollToBottom()
      this.clearUnread()
    },
    sendMessage() {
      const text = (this.inputText || '').trim()
      if (!text) return
      const receiverId = this.targetUserId || this.guessPeerId()
      if (!receiverId) {
        uni.showToast({ title: '缺少接收方', icon: 'none' })
        return
      }
      wsManager.sendToApp('/app/chat/send', {
        conversationId: this.convId,
        receiverId,
        messageType: 'TEXT',
        content: text,
        orderNo: this.orderCard?.orderNo || this.orderNoFallback || ''
      })
      this.inputText = ''
    },
    guessPeerId() {
      const other = [...this.messages].reverse().find(item => !item.self && item.senderId)
      return other ? other.senderId : this.targetUserId
    },
    getInitial(name) {
      const text = (name || '').trim()
      return text ? text.slice(0, 1).toUpperCase() : 'U'
    },
    handleBubbleAvatarError(isSelf) {
      if (isSelf) {
        this.myAvatarLoadFailed = true
        return
      }
      this.targetAvatarLoadFailed = true
    },
    applyOrderCards(cards = []) {
      const normalized = (cards || [])
        .filter(Boolean)
        .map(item => ({
          ...item,
          orderNo: item.orderNo || ''
        }))

      if (!normalized.length) {
        this.orderCards = []
        this.orderCard = null
        return
      }

      const preferredOrderNo = this.orderCard?.orderNo || this.orderNoFallback || ''
      if (preferredOrderNo) {
        normalized.sort((a, b) => {
          if (a.orderNo === preferredOrderNo) return -1
          if (b.orderNo === preferredOrderNo) return 1
          return 0
        })
      }

      this.orderCards = normalized
      this.orderCard = normalized[0]
    },
    toggleOrderStack() {
      this.orderStackExpanded = !this.orderStackExpanded
    },
    selectOrderCard(card) {
      if (!card) return
      this.orderCard = card
      this.orderCards = [card, ...this.orderCards.filter(item => item.orderNo !== card.orderNo)]
      this.orderStackExpanded = false
    },
    getDeckStyle(index) {
      const translateY = this.orderStackExpanded ? index * 18 : index * 26
      const scale = this.orderStackExpanded ? 1 : 1 - index * 0.04
      const opacity = 1 - index * 0.12
      return {
        transform: `translateY(${translateY}rpx) scale(${scale})`,
        opacity,
        zIndex: 30 - index
      }
    },
    togglePanel() {
      this.showPanel = !this.showPanel
    },
    chooseImage() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const filePath = res.tempFilePaths?.[0]
          if (filePath) this.uploadImage(filePath)
        }
      })
    },
    uploadImage(filePath) {
      const config = getCurrentEnvConfig()
      const token = uni.getStorageSync('token')
      uni.uploadFile({
        url: config.baseUrl + '/upload/',
        filePath,
        name: 'fill',
        formData: { folder: 'chat' },
        header: {
          Authorization: token.startsWith('Bearer ') ? token : 'Bearer ' + token,
          ...(config.baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
        },
        success: (res) => {
          try {
            const data = JSON.parse(res.data)
            if (data.code === 200 && data.data?.url) {
              wsManager.sendToApp('/app/chat/send', {
                conversationId: this.convId,
                receiverId: this.targetUserId || this.guessPeerId(),
                messageType: 'IMAGE',
                content: data.data.url,
                orderNo: this.orderCard?.orderNo || this.orderNoFallback || ''
              })
            } else {
              uni.showToast({ title: '图片上传失败', icon: 'none' })
            }
          } catch (e) {
            uni.showToast({ title: '图片发送失败', icon: 'none' })
          }
        },
        fail: () => {
          uni.showToast({ title: '图片上传失败', icon: 'none' })
        }
      })
      this.showPanel = false
    },
    previewImage(url) {
      uni.previewImage({ urls: [url] })
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const lastIndex = this.messages.length - 1
        this.scrollIntoView = lastIndex >= 0 ? `msg-${lastIndex}` : ''
      })
    },
    copyOrderNo() {
      const orderNo = this.orderCard?.orderNo || this.orderNoFallback
      if (!orderNo) {
        uni.showToast({ title: '暂无订单号', icon: 'none' })
        return
      }
      uni.setClipboardData({
        data: orderNo,
        success: () => uni.showToast({ title: '订单号已复制', icon: 'none' })
      })
    },
    callPhotographer() {
      const phone = this.orderCard?.photographerPhone
      if (!phone) {
        uni.showToast({ title: '暂无联系电话', icon: 'none' })
        return
      }
      uni.makePhoneCall({ phoneNumber: phone })
    },
    viewOrder() {
      if (this.orderCard?.orderId) {
        uni.navigateTo({ url: `/pages/order/detail/detail?id=${this.orderCard.orderId}` })
        return
      }
      uni.switchTab({ url: '/pages/order/list' })
    },
    goBack() {
      uni.navigateBack({ delta: 1 })
    },
    formatDateTime(value) {
      if (!value) return ''
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return value
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      const hour = `${date.getHours()}`.padStart(2, '0')
      const minute = `${date.getMinutes()}`.padStart(2, '0')
      return `${month}-${day} ${hour}:${minute}`
    },
    statusText(status) {
      const map = {
        0: '待支付',
        1: '待接单',
        2: '待拍摄',
        3: '拍摄中',
        4: '待交付',
        5: '已完成',
        6: '已取消',
        7: '已关闭'
      }
      return map[status] || '处理中'
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f7f8;
}
.topbar {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(18rpx);
  border-bottom: 1rpx solid rgba(15, 23, 42, 0.05);
}
.topbar-inner {
  display: flex;
  align-items: center;
  height: 92rpx;
  padding: 0 18rpx;
}
.nav-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.nav-btn--ghost {
  margin-left: auto;
}
.nav-arrow {
  width: 20rpx;
  height: 20rpx;
  border-left: 4rpx solid #1f2937;
  border-bottom: 4rpx solid #1f2937;
  transform: rotate(45deg);
  margin-left: 8rpx;
}
.nav-dots {
  font-size: 28rpx;
  letter-spacing: 1rpx;
  color: #1f2937;
}
.topbar-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 20rpx;
  margin: 0 14rpx 0 6rpx;
  background: #eef2f7;
}
.topbar-avatar--fallback,
.bubble-avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
}
.avatar-fallback__text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
}
.topbar-meta {
  min-width: 0;
  flex: 1;
}
.topbar-name {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #111827;
}
.topbar-sub {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #9aa4b2;
}
.scroll {
  flex: 1;
  padding: 20rpx 0 24rpx;
}
.order-stack {
  margin: 0 24rpx 18rpx;
}
.order-stack__deck {
  position: relative;
  padding-top: 52rpx;
  min-height: 240rpx;
}
.order-stack__layer {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  padding: 24rpx 24rpx 28rpx;
  border-radius: 30rpx;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.3), transparent 28%),
    linear-gradient(135deg, #fff7e8 0%, #ffe4ba 100%);
  box-shadow: 0 18rpx 40rpx rgba(191, 119, 12, 0.15);
  transform-origin: top center;
  transition: all 0.22s ease;
}
.order-stack__layer:nth-child(2) {
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.24), transparent 28%),
    linear-gradient(135deg, #fff5df 0%, #ffdca0 100%);
}
.order-stack__layer:nth-child(3) {
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.2), transparent 28%),
    linear-gradient(135deg, #fff0d0 0%, #ffd18a 100%);
}
.order-stack__layer--active {
  box-shadow: 0 22rpx 48rpx rgba(249, 115, 22, 0.2);
}
.order-stack__layer-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}
.order-stack__layer-title {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  font-weight: 700;
  color: #7c4700;
}
.order-stack__layer-status {
  flex-shrink: 0;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.76);
  color: #8f4f00;
  font-size: 20rpx;
}
.order-stack__layer-sub,
.order-stack__layer-no {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #9f5a09;
}
.order-stack__toggle {
  margin-top: 18rpx;
  text-align: center;
}
.order-stack__toggle-text {
  display: inline-block;
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.88);
  color: #8f4f00;
  font-size: 22rpx;
  box-shadow: 0 8rpx 22rpx rgba(15, 23, 42, 0.06);
}
.order-stack__expanded {
  margin-top: 18rpx;
  padding: 18rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 12rpx 34rpx rgba(15, 23, 42, 0.08);
}
.order-stack__list {
  max-height: 320rpx;
}
.order-stack__item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  padding: 18rpx 10rpx;
  border-bottom: 1rpx solid #f1f5f9;
}
.order-stack__item:last-child {
  border-bottom: none;
}
.order-stack__item--active {
  background: linear-gradient(135deg, rgba(255, 247, 232, 0.9), rgba(255, 236, 199, 0.9));
  border-radius: 20rpx;
  padding-left: 16rpx;
  padding-right: 16rpx;
}
.order-stack__item-main {
  min-width: 0;
  flex: 1;
}
.order-stack__item-title {
  display: block;
  font-size: 25rpx;
  color: #7c4700;
  font-weight: 700;
}
.order-stack__item-time {
  display: block;
  margin-top: 8rpx;
  font-size: 21rpx;
  color: #9f5a09;
}
.order-stack__item-badge {
  flex-shrink: 0;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: #fff3dd;
  color: #8f4f00;
  font-size: 20rpx;
}
.ticket-banner {
  margin-top: 18rpx;
  padding: 20rpx;
  border-radius: 26rpx;
  background: linear-gradient(135deg, #fff7e8 0%, #fff2d7 100%);
  box-shadow: 0 8rpx 24rpx rgba(217, 119, 6, 0.08);
}
.ticket-banner__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.ticket-banner__title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #7c4700;
}
.ticket-banner__desc {
  display: block;
  margin-top: 8rpx;
  font-size: 20rpx;
  color: #b26a15;
}
.ticket-banner__status {
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.75);
  color: #8f4f00;
  font-size: 22rpx;
}
.ticket-banner__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 16rpx;
}
.ticket-banner__meta--detail {
  margin-top: 12rpx;
}
.ticket-chip,
.ticket-detail {
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.66);
  color: #9a5b00;
  font-size: 22rpx;
}
.ticket-banner__actions {
  display: flex;
  gap: 16rpx;
  margin-top: 18rpx;
}
.mini-action {
  flex: 1;
  height: 64rpx;
  border-radius: 18rpx;
  text-align: center;
  line-height: 64rpx;
  font-size: 22rpx;
  background: rgba(255, 255, 255, 0.62);
  color: #8f4f00;
}
.mini-action--primary {
  background: linear-gradient(135deg, #ffb703 0%, #ff9800 100%);
  color: #4c2d00;
  font-weight: 700;
}
.chat-list {
  padding: 8rpx 0 132rpx;
}
.message-row {
  display: flex;
  align-items: flex-end;
  margin-bottom: 24rpx;
  padding: 0 24rpx;
}
.message-row.me {
  flex-direction: row-reverse;
}
.bubble-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 22rpx;
  background: #e5e7eb;
}
.message-row.other .bubble-avatar {
  margin-right: 14rpx;
}
.message-row.me .bubble-avatar {
  margin-left: 14rpx;
}
.bubble-wrap {
  display: flex;
  flex-direction: column;
  max-width: 72%;
}
.message-row.me .bubble-wrap {
  align-items: flex-end;
}
.bubble-name {
  margin: 0 0 8rpx 10rpx;
  font-size: 20rpx;
  color: #9aa4b2;
}
.bubble {
  padding: 18rpx 22rpx;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 4rpx 14rpx rgba(15, 23, 42, 0.05);
}
.message-row.me .bubble {
  background: linear-gradient(135deg, #2f8cff 0%, #2d74f6 100%);
}
.bubble-order {
  background: linear-gradient(135deg, #fff6e4 0%, #ffecc7 100%) !important;
}
.bubble-text,
.bubble-order__text {
  font-size: 27rpx;
  color: #1f2937;
  line-height: 1.55;
}
.message-row.me .bubble-text,
.message-row.me .bubble-order__text {
  color: #ffffff;
}
.bubble-order__title {
  display: block;
  margin-bottom: 10rpx;
  font-size: 22rpx;
  font-weight: 600;
  color: #8f4f00;
}
.bubble-image {
  display: block;
  width: 280rpx;
  border-radius: 20rpx;
}
.bubble-time {
  margin-top: 10rpx;
  font-size: 20rpx;
  color: #a3aab6;
}
.bubble-time--me {
  text-align: right;
}
.toolbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 20rpx 24rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -8rpx 28rpx rgba(15, 23, 42, 0.06);
}
.voice-btn,
.plus-btn {
  width: 72rpx;
  height: 72rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f5f9;
  color: #1f2937;
  flex-shrink: 0;
}
.voice-icon {
  font-size: 22rpx;
}
.input {
  flex: 1;
  height: 72rpx;
  padding: 0 22rpx;
  border-radius: 22rpx;
  background: #f8fafc;
  font-size: 26rpx;
}
.send-btn {
  min-width: 108rpx;
  height: 72rpx;
  padding: 0 24rpx;
  border-radius: 22rpx;
  text-align: center;
  line-height: 72rpx;
  background: linear-gradient(135deg, #2f8cff 0%, #2d74f6 100%);
  color: #ffffff;
  font-size: 26rpx;
  font-weight: 600;
}
.send-btn.disabled {
  opacity: 0.45;
}
.panel {
  position: fixed;
  left: 20rpx;
  right: 20rpx;
  bottom: 118rpx;
  padding: 26rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.97);
  box-shadow: 0 18rpx 46rpx rgba(15, 23, 42, 0.12);
}
.panel-item {
  width: 120rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.panel-icon {
  width: 74rpx;
  height: 74rpx;
}
.panel-text {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #475569;
}
</style>
