<template>
  <view class="page">
    <view class="topbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="topbar-inner">
        <view class="nav-btn" @click="goBack"><view class="nav-arrow"></view></view>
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
        <view class="nav-btn nav-btn--ghost"><text class="nav-dots">...</text></view>
      </view>
    </view>

    <view class="order-dock" v-if="hasOrders" :style="orderDockStyle">
      <view class="order-stack" @click="toggleOrderPanel">
        <view class="order-stack__card">
          <view class="order-stack__head">
            <view class="order-stack__main">
              <text class="order-stack__title">{{ activeOrderTitle }}</text>
              <text class="order-stack__time">{{ activeOrderBookingTime }}</text>
            </view>
            <view class="order-stack__side">
              <text class="order-stack__count">{{ orderCards.length > 1 ? `共${orderCards.length}张` : '当前预约单' }}</text>
              <text class="order-stack__status">{{ activeOrderStatusText }}</text>
            </view>
          </view>
          <view class="order-stack__foot">
            <text class="order-stack__no">订单号 {{ orderCard?.orderNo || '生成中' }}</text>
            <text class="order-stack__toggle">{{ orderPanelVisible ? '收起详情' : orderCards.length > 1 ? '切换预约单' : '查看详情' }}</text>
          </view>
        </view>
      </view>

      <view class="order-panel" v-if="orderPanelVisible">
        <text class="order-panel__title">本会话关联了 {{ orderCards.length }} 张预约单</text>
        <text class="order-panel__sub">点击卡片切换当前沟通上下文</text>
        <scroll-view class="order-panel__list" scroll-y>
          <view
            v-for="(card, index) in orderCards"
            :key="card.orderNo || card.orderId || index"
            class="order-panel__item"
            :class="{ 'order-panel__item--active': isActiveOrder(card) }"
            @click="selectOrderCard(card)"
          >
            <view class="order-panel__item-main">
              <text class="order-panel__item-title">{{ card.orderTitle || '预约单' }}</text>
              <text class="order-panel__item-time">{{ card.bookingTime || '待确认时间' }}</text>
              <text class="order-panel__item-no">订单号 {{ card.orderNo || '生成中' }}</text>
            </view>
            <view class="order-panel__item-side">
              <text class="order-panel__item-badge">{{ statusText(card.orderStatus) }}</text>
              <text class="order-panel__item-meta">{{ formatPeople(card.numberOfPeople) }}</text>
            </view>
          </view>
        </scroll-view>

        <view class="order-detail" v-if="orderCard">
          <view class="order-detail__head">
            <view>
              <text class="order-detail__title">{{ activeOrderTitle }}</text>
              <text class="order-detail__no">订单号 {{ orderCard.orderNo || '生成中' }}</text>
            </view>
            <text class="order-detail__status">{{ activeOrderStatusText }}</text>
          </view>
          <view class="order-detail__chips">
            <text class="order-detail__chip">{{ activeOrderBookingTime }}</text>
            <text class="order-detail__chip">{{ formatPeople(orderCard.numberOfPeople) }}</text>
            <text class="order-detail__chip" v-if="orderCard.contactName">联系人 {{ orderCard.contactName }}</text>
            <text class="order-detail__chip" v-if="orderCard.contactPhone">电话 {{ orderCard.contactPhone }}</text>
            <text class="order-detail__chip" v-if="orderCard.serviceLocation">地点 {{ orderCard.serviceLocation }}</text>
            <text class="order-detail__chip" v-if="orderCard.photographerPhone">摄影师 {{ orderCard.photographerPhone }}</text>
          </view>
          <view class="order-detail__price" v-if="hasPrice(orderCard)">
            <text>订单金额</text>
            <text class="order-detail__price-value">￥{{ formatPrice(orderCard.price) }}</text>
          </view>
          <view class="order-detail__remark" v-if="orderCard.remarks">{{ orderCard.remarks }}</view>
          <view class="order-detail__actions">
            <view class="mini-action" @click="copyOrderNo">复制订单号</view>
            <view class="mini-action" @click="callPhotographer">拨打电话</view>
            <view class="mini-action mini-action--primary" @click="viewOrder">查看详情</view>
          </view>
        </view>
      </view>
    </view>

    <scroll-view
      class="scroll"
      scroll-y
      :scroll-into-view="scrollIntoView"
      :scroll-with-animation="true"
      :style="scrollStyle"
    >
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
      <view class="tool-btn"><text class="tool-btn__text">语音</text></view>
      <input class="input" v-model="inputText" placeholder="发送消息..." confirm-type="send" @confirm="sendMessage" />
      <view class="send-btn" :class="{ disabled: !inputText.trim() }" @click="sendMessage">发送</view>
      <view class="tool-btn" @click="togglePanel"><text class="tool-btn__text">+</text></view>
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
      preferredOrderNo: '',
      orderTitleFallback: '',
      bookingTimeFallback: '',
      orderStatusFallback: '',
      orderCard: null,
      orderCards: [],
      orderPanelVisible: false
    }
  },
  computed: {
    hasOrders() { return this.orderCards.length > 0 },
    topbarFixedHeight() { return this.statusBarHeight + this.rpxToPx(92) },
    orderDockStyle() {
      return {
        top: `${this.topbarFixedHeight + this.rpxToPx(18)}px`
      }
    },
    scrollStyle() {
      const topGap = this.rpxToPx(18)
      const dockReserve = this.hasOrders ? this.rpxToPx(148) : 0
      return {
        paddingTop: `${this.topbarFixedHeight + topGap + dockReserve}px`
      }
    },
    topbarSubtitle() {
      const bookingTime = this.orderCard?.bookingTime || this.bookingTimeFallback
      if (bookingTime && this.orderCards.length > 1) return `${bookingTime} · 共${this.orderCards.length}张预约单`
      if (bookingTime) return bookingTime
      if (this.orderCards.length > 1) return `共${this.orderCards.length}张预约单`
      return '在线沟通中'
    },
    activeOrderTitle() { return this.orderCard?.orderTitle || this.orderTitleFallback || '预约单' },
    activeOrderBookingTime() { return this.orderCard?.bookingTime || this.bookingTimeFallback || '待确认时间' },
    activeOrderStatusText() { return this.statusText(this.orderCard?.orderStatus) }
  },
  onLoad(options) {
    this.pageActive = true
    const systemInfo = uni.getSystemInfoSync ? uni.getSystemInfoSync() : {}
    this.statusBarHeight = systemInfo.statusBarHeight || 20
    this.convId = options.convId || ''
    this.targetUserId = options.targetUserId || ''
    this.targetName = decodeURIComponent(options.targetName || '')
    this.targetAvatar = decodeURIComponent(options.targetAvatar || '')
    this.preferredOrderNo = decodeURIComponent(options.preferredOrderNo || options.orderNo || '')
    this.orderTitleFallback = decodeURIComponent(options.orderTitle || '')
    this.bookingTimeFallback = decodeURIComponent(options.bookingTime || '')
    this.orderStatusFallback = decodeURIComponent(options.orderStatus || '')
    this.restoreCurrentUser()
    this.initFallbackOrder()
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
  onShow() {
    this.pageActive = true
    if (!this.convId) return
    this.loadCurrentUserProfile()
    this.loadContext()
    this.clearUnread()
  },
  onHide() { this.pageActive = false },
  onUnload() {
    this.pageActive = false
    if (this.handleProfileUpdated) uni.$off('user-profile-updated', this.handleProfileUpdated)
  },
  methods: {
    initFallbackOrder() {
      if (!this.preferredOrderNo && !this.orderTitleFallback && !this.bookingTimeFallback) return
      this.orderCard = {
        orderNo: this.preferredOrderNo,
        orderTitle: this.orderTitleFallback,
        bookingTime: this.bookingTimeFallback,
        orderStatus: this.orderStatusFallback === '' ? null : Number(this.orderStatusFallback),
        photographerName: this.targetName
      }
      this.orderCards = this.orderCard ? [this.orderCard] : []
    },
    restoreCurrentUser() {
      try {
        const raw = uni.getStorageSync('userInfo')
        if (!raw) return
        const userInfo = JSON.parse(raw)
        this.myAvatar = userInfo.avatarUrl || userInfo.wxAvatar || ''
        this.myNickname = userInfo.nickName || userInfo.wxNickName || userInfo.wxNickname || ''
        this.myAvatarLoadFailed = false
      } catch (e) { console.error('restore current user failed', e) }
    },
    async loadCurrentUserProfile() {
      try {
        const res = await request({ url: '/client/user/profile', method: 'GET' })
        const data = res?.data?.data
        if (!data) return
        if (data.wxAvatar) { this.myAvatar = data.wxAvatar; this.myAvatarLoadFailed = false }
        if (data.wxNickName) this.myNickname = data.wxNickName
      } catch (e) { console.error('load current user profile failed', e) }
    },
    async loadHistory() {
      try {
        const res = await request({ url: `/client/conversation/${this.convId}/messages`, method: 'GET', data: { limit: 50 } })
        const list = res?.data?.data || []
        this.messages = list.map((item, index) => this.normalizeMessage(item, index))
        this.scrollToBottom()
      } catch (e) { console.error('load history failed', e) }
    },
    async loadContext() {
      try {
        const res = await request({ url: `/client/conversation/${this.convId}/context`, method: 'GET', data: { orderNo: this.preferredOrderNo || '' } })
        const data = res?.data?.data
        if (!data) return
        if (data.nickName) this.targetName = data.nickName
        if (data.avatar) { this.targetAvatar = data.avatar; this.targetAvatarLoadFailed = false }
        if (data.partnerUserId) this.targetUserId = data.partnerUserId
        if (data.orderCards?.length) this.applyOrderCards(data.orderCards)
        else if (data.orderCard) this.applyOrderCards([data.orderCard])
      } catch (e) { console.error('load context failed', e) }
    },
    async clearUnread() {
      try { await request({ url: `/client/conversation/${this.convId}/read`, method: 'POST' }) }
      catch (e) { console.error('clear unread failed', e) }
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
        orderNo: item.orderNo || '',
        time: this.formatDateTime(item.timestamp || item.time)
      }
    },
    receiveMessage(item) {
      if (item.messageType === 'ORDER_CARD' || item.messageType === 'ORDER_STATUS_CHANGED' || (item.orderNo && !this.hasOrder(item.orderNo))) this.loadContext()
      const normalized = this.normalizeMessage(item, Date.now())
      if (this.messages.some(msg => msg.messageId && msg.messageId === normalized.messageId)) return
      this.messages.push(normalized)
      this.scrollToBottom()
      this.clearUnread()
    },
    sendMessage() {
      const text = (this.inputText || '').trim()
      if (!text) return
      const receiverId = this.targetUserId || this.guessPeerId()
      if (!receiverId) return uni.showToast({ title: '缺少接收方', icon: 'none' })
      wsManager.sendToApp('/app/chat/send', {
        conversationId: this.convId,
        receiverId,
        messageType: 'TEXT',
        content: text,
        orderNo: this.orderCard?.orderNo || this.preferredOrderNo || ''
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
      if (isSelf) { this.myAvatarLoadFailed = true; return }
      this.targetAvatarLoadFailed = true
    },
    hasOrder(orderNo) { return !!orderNo && this.orderCards.some(item => item.orderNo === orderNo) },
    applyOrderCards(cards = []) {
      const normalized = []
      const seen = new Set()
      ;(cards || []).forEach((item, index) => {
        if (!item) return
        const current = { ...item, orderNo: item.orderNo || '', orderId: item.orderId || null }
        const key = current.orderNo || `${current.orderId || 'order'}-${index}`
        if (seen.has(key)) return
        seen.add(key)
        normalized.push(current)
      })
      if (!normalized.length) { this.orderCards = []; this.orderCard = null; this.orderPanelVisible = false; return }
      const preferred = this.preferredOrderNo || this.orderCard?.orderNo || ''
      if (preferred) {
        normalized.sort((a, b) => {
          if (a.orderNo === preferred) return -1
          if (b.orderNo === preferred) return 1
          return 0
        })
      }
      const selected = normalized.find(item => item.orderNo === preferred) || normalized[0]
      this.orderCard = selected
      this.preferredOrderNo = selected?.orderNo || this.preferredOrderNo
      this.orderCards = selected?.orderNo ? [selected, ...normalized.filter(item => item.orderNo !== selected.orderNo)] : normalized
    },
    toggleOrderPanel() { if (!this.hasOrders) return; this.showPanel = false; this.orderPanelVisible = !this.orderPanelVisible },
    selectOrderCard(card) {
      if (!card) return
      this.orderCard = card
      if (card.orderNo) {
        this.preferredOrderNo = card.orderNo
        this.orderCards = [card, ...this.orderCards.filter(item => item.orderNo !== card.orderNo)]
      }
      this.orderPanelVisible = false
    },
    isActiveOrder(card) { return !!card && !!this.orderCard && card.orderNo === this.orderCard.orderNo },
    formatPeople(count) { const people = Number(count || 0); return people > 0 ? `${people}人` : '人数待确认' },
    hasPrice(card) { return card && card.price !== null && card.price !== undefined && card.price !== '' },
    formatPrice(price) { const amount = Number(price); return Number.isNaN(amount) ? price || '--' : amount.toFixed(2) },
    rpxToPx(value) {
      if (typeof uni !== 'undefined' && typeof uni.upx2px === 'function') return uni.upx2px(value)
      return value / 2
    },
    togglePanel() { this.orderPanelVisible = false; this.showPanel = !this.showPanel },
    chooseImage() {
      uni.chooseImage({ count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'], success: (res) => {
        const filePath = res.tempFilePaths?.[0]
        if (filePath) this.uploadImage(filePath)
      } })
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
          Authorization: token.startsWith('Bearer ') ? token : `Bearer ${token}`,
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
                orderNo: this.orderCard?.orderNo || this.preferredOrderNo || ''
              })
            } else uni.showToast({ title: '图片上传失败', icon: 'none' })
          } catch (e) { uni.showToast({ title: '图片发送失败', icon: 'none' }) }
        },
        fail: () => uni.showToast({ title: '图片上传失败', icon: 'none' })
      })
      this.showPanel = false
    },
    previewImage(url) { uni.previewImage({ urls: [url] }) },
    scrollToBottom() {
      this.$nextTick(() => {
        const lastIndex = this.messages.length - 1
        this.scrollIntoView = lastIndex >= 0 ? `msg-${lastIndex}` : ''
      })
    },
    copyOrderNo() {
      const orderNo = this.orderCard?.orderNo || this.preferredOrderNo
      if (!orderNo) return uni.showToast({ title: '暂无订单号', icon: 'none' })
      uni.setClipboardData({ data: orderNo, success: () => uni.showToast({ title: '订单号已复制', icon: 'none' }) })
    },
    callPhotographer() {
      const phone = this.orderCard?.photographerPhone || this.orderCard?.contactPhone
      if (!phone) return uni.showToast({ title: '暂无联系电话', icon: 'none' })
      uni.makePhoneCall({ phoneNumber: phone })
    },
    viewOrder() {
      if (this.orderCard?.orderId) return uni.navigateTo({ url: `/pages/order/detail/detail?id=${this.orderCard.orderId}` })
      uni.switchTab({ url: '/pages/order/list' })
    },
    goBack() { uni.navigateBack({ delta: 1 }) },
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
      const map = { 0: '待支付', 1: '待接单', 2: '待拍摄', 3: '拍摄中', 4: '待交付', 5: '已完成', 6: '已取消', 7: '已关闭' }
      return map[status] || '处理中'
    }
  }
}
</script>

<style>
.page{min-height:100vh;display:flex;flex-direction:column;background:radial-gradient(circle at top left,rgba(255,224,168,.2),transparent 30%),linear-gradient(180deg,#fffaf4 0%,#f6f7fb 100%);}
.topbar{position:fixed;top:0;left:0;right:0;z-index:20;background:rgba(255,255,255,.96);backdrop-filter:blur(18rpx);border-bottom:1rpx solid rgba(15,23,42,.05);}
.topbar-inner{display:flex;align-items:center;height:92rpx;padding:0 18rpx;}
.nav-btn{width:64rpx;height:64rpx;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.nav-btn--ghost{margin-left:auto;}
.nav-arrow{width:20rpx;height:20rpx;border-left:4rpx solid #1f2937;border-bottom:4rpx solid #1f2937;transform:rotate(45deg);margin-left:8rpx;}
.nav-dots{font-size:28rpx;color:#1f2937;}
.topbar-avatar,.bubble-avatar{background:#eef2f7;}
.topbar-avatar{width:64rpx;height:64rpx;border-radius:20rpx;margin:0 14rpx 0 6rpx;}
.topbar-avatar--fallback,.bubble-avatar--fallback{display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#22c55e 0%,#16a34a 100%);}
.avatar-fallback__text{color:#fff;font-size:28rpx;font-weight:700;}
.topbar-meta{min-width:0;flex:1;}
.topbar-name{display:block;font-size:30rpx;font-weight:600;color:#111827;}
.topbar-sub{display:block;margin-top:4rpx;font-size:20rpx;color:#9aa4b2;}
.order-dock{position:fixed;left:24rpx;right:24rpx;z-index:18;}
.order-stack{position:relative;}
.order-stack__card{position:relative;z-index:2;padding:18rpx 20rpx;border-radius:24rpx;background:radial-gradient(circle at top right,rgba(255,255,255,.3),transparent 28%),linear-gradient(135deg,#fff7e8 0%,#ffe4ba 100%);box-shadow:0 14rpx 28rpx rgba(191,119,12,.12);}
.order-stack__head,.order-detail__head,.order-detail__price{display:flex;justify-content:space-between;gap:16rpx;}
.order-stack__main,.order-panel__item-main{flex:1;min-width:0;}
.order-stack__title,.order-detail__title,.order-panel__item-title{display:block;font-size:26rpx;font-weight:700;color:#7c4700;}
.order-stack__time,.order-detail__no,.order-panel__item-time,.order-panel__item-no{display:block;margin-top:6rpx;font-size:20rpx;color:#9a5b00;}
.order-stack__side,.order-panel__item-side{display:flex;flex-direction:column;align-items:flex-end;gap:10rpx;flex-shrink:0;}
.order-stack__count,.order-stack__status,.order-panel__item-badge,.order-panel__item-meta,.order-detail__status,.order-detail__chip{padding:8rpx 14rpx;border-radius:999rpx;background:rgba(255,255,255,.76);font-size:20rpx;color:#8f4f00;}
.order-stack__foot{display:flex;justify-content:space-between;gap:18rpx;margin-top:12rpx;align-items:center;}
.order-stack__no{flex:1;min-width:0;font-size:20rpx;color:#a15b07;}
.order-stack__toggle{font-size:20rpx;color:#8f4f00;font-weight:600;}
.order-detail__actions{display:flex;gap:14rpx;margin-top:16rpx;}
.mini-action{flex:1;height:66rpx;border-radius:20rpx;line-height:66rpx;text-align:center;font-size:22rpx;background:rgba(255,255,255,.92);color:#7c4700;box-shadow:0 8rpx 22rpx rgba(15,23,42,.05);}
.mini-action--primary{background:linear-gradient(135deg,#ffb703 0%,#ff9800 100%);color:#4c2d00;font-weight:700;}
.order-panel{margin-top:16rpx;padding:20rpx;border-radius:28rpx;background:rgba(255,255,255,.96);box-shadow:0 18rpx 44rpx rgba(15,23,42,.1);}
.order-panel__title{display:block;font-size:28rpx;font-weight:700;color:#1f2937;}
.order-panel__sub{display:block;margin-top:6rpx;font-size:22rpx;color:#94a3b8;}
.order-panel__list{max-height:300rpx;margin-top:16rpx;}
.order-panel__item{display:flex;justify-content:space-between;gap:18rpx;padding:18rpx;border-radius:22rpx;background:#f8fafc;margin-bottom:12rpx;}
.order-panel__item:last-child{margin-bottom:0;}
.order-panel__item--active{background:linear-gradient(135deg,rgba(255,247,232,.96),rgba(255,235,199,.96));box-shadow:inset 0 0 0 2rpx rgba(255,183,3,.22);}
.order-detail{margin-top:18rpx;padding:22rpx;border-radius:24rpx;background:linear-gradient(135deg,#fff7e8 0%,#fff0d0 100%);}
.order-detail__chips{display:flex;flex-wrap:wrap;gap:12rpx;margin-top:18rpx;}
.order-detail__price{margin-top:18rpx;padding-top:18rpx;border-top:1rpx dashed rgba(180,108,10,.2);font-size:22rpx;color:#9a5b00;}
.order-detail__price-value{font-size:28rpx;font-weight:700;color:#d97706;}
.order-detail__remark{margin-top:16rpx;padding:16rpx 18rpx;border-radius:18rpx;background:rgba(255,255,255,.7);font-size:22rpx;line-height:1.6;color:#7c4700;}
.scroll{flex:1;padding:18rpx 0 24rpx;box-sizing:border-box;}
.chat-list{padding:6rpx 0 148rpx;}
.message-row{display:flex;align-items:flex-end;margin-bottom:24rpx;padding:0 24rpx;}
.message-row.me{flex-direction:row-reverse;}
.bubble-avatar{width:72rpx;height:72rpx;border-radius:22rpx;}
.message-row.other .bubble-avatar{margin-right:14rpx;}
.message-row.me .bubble-avatar{margin-left:14rpx;}
.bubble-wrap{display:flex;flex-direction:column;max-width:72%;}
.message-row.me .bubble-wrap{align-items:flex-end;}
.bubble-name{margin:0 0 8rpx 10rpx;font-size:20rpx;color:#9aa4b2;}
.bubble{padding:18rpx 22rpx;border-radius:24rpx;background:#fff;box-shadow:0 4rpx 14rpx rgba(15,23,42,.05);}
.message-row.me .bubble{background:linear-gradient(135deg,#2f8cff 0%,#2d74f6 100%);}
.bubble-order{background:linear-gradient(135deg,#fff6e4 0%,#ffecc7 100%)!important;}
.bubble-text,.bubble-order__text{font-size:27rpx;color:#1f2937;line-height:1.55;}
.message-row.me .bubble-text,.message-row.me .bubble-order__text{color:#fff;}
.message-row.me .bubble-order .bubble-order__text,.message-row.me .bubble-order .bubble-order__title{color:#8f4f00;}
.bubble-order__title{display:block;margin-bottom:10rpx;font-size:22rpx;font-weight:600;color:#8f4f00;}
.bubble-image{display:block;width:280rpx;border-radius:20rpx;}
.bubble-time{margin-top:10rpx;font-size:20rpx;color:#a3aab6;}
.bubble-time--me{text-align:right;}
.toolbar{position:fixed;left:0;right:0;bottom:0;z-index:22;display:flex;align-items:center;gap:16rpx;padding:16rpx 20rpx 24rpx;background:rgba(255,255,255,.96);box-shadow:0 -8rpx 28rpx rgba(15,23,42,.06);}
.tool-btn{width:72rpx;height:72rpx;border-radius:22rpx;display:flex;align-items:center;justify-content:center;background:#f1f5f9;color:#1f2937;flex-shrink:0;}
.tool-btn__text{font-size:22rpx;}
.input{flex:1;height:72rpx;padding:0 22rpx;border-radius:22rpx;background:#f8fafc;font-size:26rpx;}
.send-btn{min-width:108rpx;height:72rpx;padding:0 24rpx;border-radius:22rpx;text-align:center;line-height:72rpx;background:linear-gradient(135deg,#2f8cff 0%,#2d74f6 100%);color:#fff;font-size:26rpx;font-weight:600;}
.send-btn.disabled{opacity:.45;}
.panel{position:fixed;left:20rpx;right:20rpx;bottom:118rpx;z-index:24;padding:26rpx;border-radius:28rpx;background:rgba(255,255,255,.97);box-shadow:0 18rpx 46rpx rgba(15,23,42,.12);}
.panel-item{width:120rpx;display:flex;flex-direction:column;align-items:center;}
.panel-icon{width:74rpx;height:74rpx;}
.panel-text{margin-top:10rpx;font-size:22rpx;color:#475569;}
</style>
