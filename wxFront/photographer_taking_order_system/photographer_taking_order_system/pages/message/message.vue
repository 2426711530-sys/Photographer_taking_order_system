<template>
  <view class="page">
    <view class="hero">
      <text class="hero-title">消息中心</text>
      <text class="hero-sub">预约单和聊天消息会在这里同步更新</text>
    </view>

    <view v-if="loading" class="state-card">正在加载会话...</view>
    <view v-else-if="conversations.length === 0" class="state-card">
      还没有会话，预约成功后就可以直接联系摄影师
    </view>

    <view v-else class="list">
      <view
        v-for="item in conversations"
        :key="item.conversationId"
        class="conversation-card"
        @click="openChat(item)"
      >
        <view class="avatar-wrap">
          <image
            v-if="item.avatar && !item.avatarLoadFailed"
            class="avatar"
            :src="item.avatar"
            mode="aspectFill"
            @error="markAvatarFailed(item.conversationId)"
          />
          <view v-else class="avatar avatar--fallback">
            <text class="avatar__text">{{ getInitial(item.user) }}</text>
          </view>
          <view v-if="item.unreadCount" class="badge">
            {{ item.unreadCount > 99 ? '99+' : item.unreadCount }}
          </view>
        </view>

        <view class="content">
          <view class="row top">
            <text class="name">{{ item.user || '会话' }}</text>
            <text class="time">{{ item.time }}</text>
          </view>

          <view class="order-chip" v-if="item.orderTitle || item.bookingTime || item.orderCount">
            <view class="order-chip__main">
              <text class="order-chip__title">{{ item.orderTitle || '预约单' }}</text>
              <text class="order-chip__meta">
                {{ item.bookingTime || statusText(item.orderStatus) || '待确认时间' }}
              </text>
            </view>
            <view class="order-chip__side">
              <text class="order-chip__count" v-if="item.orderCount > 1">共{{ item.orderCount }}张</text>
              <text
                class="order-chip__status"
                v-if="item.orderStatus !== null && item.orderStatus !== undefined"
              >
                {{ statusText(item.orderStatus) }}
              </text>
            </view>
          </view>

          <view class="row bottom">
            <text class="preview">{{ item.content || '暂无消息' }}</text>
            <text class="hint" v-if="item.orderCount > 1">可切换预约单</text>
          </view>
        </view>
      </view>
    </view>

    <RedTabBar current="message" />
  </view>
</template>

<script>
import wsManager from '@/utils/ws.js'
import { request } from '@/utils/request.js'
import RedTabBar from '@/components/RedTabBar.vue'

export default {
  components: {
    RedTabBar
  },
  data() {
    return {
      conversations: [],
      loading: false,
      pageActive: false,
      subscribed: false
    }
  },
  onLoad() {
    this.pageActive = true
    if (!this.subscribed) {
      this.subscribed = true
      wsManager.subscribeUserMessages((msg) => {
        if (!this.pageActive) return
        if (!msg?.conversationId) return
        this.loadConversations()
      })
    }
    this.handleProfileUpdated = () => {
      if (!this.pageActive) return
      this.loadConversations()
    }
    uni.$on('user-profile-updated', this.handleProfileUpdated)
  },
  onShow() {
    this.pageActive = true
    try {
      uni.hideTabBar()
    } catch (_) {}
    this.loadConversations()
  },
  onUnload() {
    this.pageActive = false
    if (this.handleProfileUpdated) {
      uni.$off('user-profile-updated', this.handleProfileUpdated)
    }
  },
  methods: {
    async loadConversations() {
      this.loading = true
      try {
        const res = await request({ url: '/client/conversation/list', method: 'GET' })
        const list = res?.data?.data || []
        this.conversations = list.map(item => ({
          conversationId: item.conversationId,
          partnerUserId: item.partnerUserId,
          avatar: item.avatar,
          avatarLoadFailed: false,
          user: item.nickName,
          content: item.lastMessage,
          time: this.formatTime(item.lastTime),
          orderId: item.orderId,
          orderNo: item.orderNo,
          orderTitle: item.orderTitle,
          orderStatus: item.orderStatus,
          bookingTime: item.bookingTime,
          orderCount: Math.max(Number(item.orderCount || 0), item.orderNo ? 1 : 0),
          unreadCount: item.unreadCount || 0
        }))
      } catch (e) {
        console.error('load conversations failed', e)
        uni.showToast({ title: '获取会话失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async openChat(item) {
      let conversationId = item.conversationId
      if (!conversationId && item.partnerUserId) {
        const res = await request({
          url: '/client/conversation/create',
          method: 'POST',
          data: {
            targetUserId: item.partnerUserId,
            orderNo: item.orderNo
          }
        })
        conversationId = res?.data?.data
      }
      if (!conversationId) {
        uni.showToast({ title: '进入会话失败', icon: 'none' })
        return
      }
      uni.navigateTo({
        url: `/pages/conversation/chat?convId=${encodeURIComponent(conversationId)}&targetUserId=${encodeURIComponent(item.partnerUserId || '')}&targetName=${encodeURIComponent(item.user || '')}&targetAvatar=${encodeURIComponent(item.avatar || '')}&preferredOrderNo=${encodeURIComponent(item.orderNo || '')}&orderTitle=${encodeURIComponent(item.orderTitle || '')}&bookingTime=${encodeURIComponent(item.bookingTime || '')}&orderStatus=${encodeURIComponent(item.orderStatus ?? '')}&orderCount=${encodeURIComponent(item.orderCount || 0)}`
      })
    },
    formatTime(value) {
      if (!value) return ''
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return value
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      const hour = `${date.getHours()}`.padStart(2, '0')
      const minute = `${date.getMinutes()}`.padStart(2, '0')
      return `${month}-${day} ${hour}:${minute}`
    },
    getInitial(name) {
      const text = (name || '').trim()
      return text ? text.slice(0, 1).toUpperCase() : 'U'
    },
    markAvatarFailed(conversationId) {
      this.conversations = this.conversations.map(item => (
        item.conversationId === conversationId
          ? { ...item, avatarLoadFailed: true }
          : item
      ))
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
  padding: 24rpx 24rpx 220rpx;
  background:
    radial-gradient(circle at top left, rgba(255, 209, 102, 0.24), transparent 32%),
    linear-gradient(180deg, #fffaf3 0%, #f5f7fb 100%);
}
.hero {
  padding: 18rpx 8rpx 26rpx;
}
.hero-title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1f2a37;
}
.hero-sub {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #7b8794;
}
.state-card {
  margin-top: 16rpx;
  padding: 36rpx 28rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.9);
  color: #6b7280;
  text-align: center;
  box-shadow: 0 10rpx 40rpx rgba(31, 42, 55, 0.06);
}
.list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}
.conversation-card {
  display: flex;
  padding: 24rpx;
  border-radius: 30rpx;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 14rpx 40rpx rgba(15, 23, 42, 0.08);
}
.avatar-wrap {
  position: relative;
  width: 92rpx;
  height: 92rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.avatar {
  width: 92rpx;
  height: 92rpx;
  border-radius: 26rpx;
  background: #eef2f7;
}
.avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
}
.avatar__text {
  color: #fff;
  font-size: 34rpx;
  font-weight: 700;
}
.badge {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 10rpx;
  border-radius: 999rpx;
  background: #ef4444;
  color: #fff;
  font-size: 20rpx;
  line-height: 36rpx;
  text-align: center;
}
.content {
  flex: 1;
  min-width: 0;
}
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.top {
  margin-bottom: 12rpx;
}
.name {
  max-width: 68%;
  font-size: 30rpx;
  font-weight: 600;
  color: #111827;
}
.time {
  margin-left: 16rpx;
  font-size: 22rpx;
  color: #9aa4b2;
}
.order-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  margin-bottom: 14rpx;
  padding: 16rpx 18rpx;
  border-radius: 20rpx;
  background: linear-gradient(135deg, #fff0da 0%, #ffe7cc 100%);
}
.order-chip__main {
  flex: 1;
  min-width: 0;
}
.order-chip__title {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  color: #8f4f00;
}
.order-chip__meta {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #b26a15;
}
.order-chip__side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
  flex-shrink: 0;
}
.order-chip__count,
.order-chip__status {
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.72);
  font-size: 20rpx;
  color: #8f4f00;
}
.bottom {
  align-items: flex-end;
  gap: 20rpx;
}
.preview {
  flex: 1;
  min-width: 0;
  font-size: 25rpx;
  color: #5b6470;
}
.hint {
  flex-shrink: 0;
  font-size: 22rpx;
  color: #0f766e;
}
</style>
