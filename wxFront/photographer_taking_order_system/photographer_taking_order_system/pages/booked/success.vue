<template>
  <view class="page">
    <view class="success-hero">
      <view class="success-icon">✓</view>
      <text class="success-title">预约已提交</text>
      <text class="success-sub">{{ bookingTip }}</text>
    </view>

    <view class="ticket-card">
      <view class="ticket-head">
        <view>
          <text class="ticket-head__title">预约单据</text>
          <text class="ticket-head__no">订单号 {{ data.orderNo || '生成中' }}</text>
        </view>
        <text class="ticket-head__status">{{ statusText(data.status) }}</text>
      </view>

      <view class="ticket-body">
        <view class="ticket-row">
          <text class="label">套餐项目</text>
          <text class="value strong">{{ data.packageTitle || '-' }}</text>
        </view>
        <view class="ticket-row">
          <text class="label">预约时间</text>
          <text class="value">{{ data.bookingTime || '-' }}</text>
        </view>
        <view class="ticket-row">
          <text class="label">摄影师</text>
          <text class="value">{{ data.photographerName || '-' }}</text>
        </view>
        <view class="ticket-row">
          <text class="label">联系电话</text>
          <text class="value">{{ data.photographerPhone || '-' }}</text>
        </view>
        <view class="ticket-row">
          <text class="label">参与人数</text>
          <text class="value">{{ data.numberOfPeople || 1 }}</text>
        </view>
        <view class="ticket-row" v-if="data.price !== undefined && data.price !== null">
          <text class="label">套餐价格</text>
          <text class="value price">￥{{ formatPrice(data.price) }}</text>
        </view>
        <view class="ticket-row" v-if="data.remarks">
          <text class="label">备注</text>
          <text class="value">{{ data.remarks }}</text>
        </view>
        <view class="ticket-row" v-if="data.serviceLocation">
          <text class="label">服务地点</text>
          <text class="value">{{ data.serviceLocation }}</text>
        </view>
      </view>
    </view>

    <view class="notice-card">
      <text class="notice-title">到店提醒</text>
      <text class="notice-text">摄影师会在消息页同步收到预约单，你可以直接进入聊天确认时间、地点和拍摄细节。</text>
    </view>

    <view class="actions">
      <view class="ghost-btn" @click="viewOrder">查看订单</view>
      <view class="ghost-btn" @click="goHome">返回首页</view>
      <view class="solid-btn" @click="contactPhotographer">联系摄影师</view>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      data: {},
      bookingTip: ''
    }
  },
  onLoad(options) {
    try {
      const payload = options?.data ? JSON.parse(decodeURIComponent(options.data)) : {}
      this.data = payload || {}
      this.bookingTip = this.buildTip(this.data.bookingTime)
    } catch (e) {
      console.error('parse book success failed', e)
    }
  },
  methods: {
    buildTip(bookingTime) {
      if (!bookingTime) return '预约信息已经发送给摄影师'
      return `请按 ${bookingTime} 准时赴约`
    },
    async contactPhotographer() {
      if (!this.data.photographerUserId) {
        uni.showToast({ title: '暂时无法建立会话', icon: 'none' })
        return
      }
      try {
        const res = await request({
          url: '/client/conversation/create',
          method: 'POST',
          data: {
            targetUserId: this.data.photographerUserId,
            orderNo: this.data.orderNo
          }
        })
        const convId = res?.data?.data
        if (!convId) {
          uni.showToast({ title: '创建会话失败', icon: 'none' })
          return
        }
        uni.navigateTo({
          url: `/pages/conversation/chat?convId=${encodeURIComponent(convId)}&targetUserId=${encodeURIComponent(this.data.photographerUserId)}&targetName=${encodeURIComponent(this.data.photographerName || '')}&orderNo=${encodeURIComponent(this.data.orderNo || '')}&orderTitle=${encodeURIComponent(this.data.packageTitle || '')}&bookingTime=${encodeURIComponent(this.data.bookingTime || '')}&orderStatus=${encodeURIComponent(this.data.status ?? '')}`
        })
      } catch (e) {
        uni.showToast({ title: '进入聊天失败', icon: 'none' })
      }
    },
    viewOrder() {
      if (this.data.orderId) {
        uni.navigateTo({ url: `/pages/order/detail/detail?id=${this.data.orderId}` })
        return
      }
      uni.switchTab({ url: '/pages/order/list' })
    },
    goHome() {
      uni.switchTab({ url: '/pages/home/home' })
    },
    formatPrice(price) {
      if (price === null || price === undefined) return '--'
      return Number(price).toFixed(2)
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
  padding: 28rpx 24rpx 40rpx;
  background:
    radial-gradient(circle at top, rgba(255, 224, 168, 0.45), transparent 34%),
    linear-gradient(180deg, #fff8ef 0%, #f4f7fb 100%);
}
.success-hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32rpx 0 24rpx;
}
.success-icon {
  width: 112rpx;
  height: 112rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: #fff;
  text-align: center;
  line-height: 112rpx;
  font-size: 50rpx;
  font-weight: 700;
  box-shadow: 0 20rpx 40rpx rgba(34, 197, 94, 0.28);
}
.success-title {
  margin-top: 20rpx;
  font-size: 42rpx;
  font-weight: 700;
  color: #1f2937;
}
.success-sub {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #7b8794;
}
.ticket-card {
  padding: 24rpx;
  border-radius: 30rpx;
  background: #fff;
  box-shadow: 0 18rpx 38rpx rgba(15, 23, 42, 0.08);
}
.ticket-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 18rpx;
  border-bottom: 2rpx dashed #ebeef3;
}
.ticket-head__title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #111827;
}
.ticket-head__no {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #8b95a7;
}
.ticket-head__status {
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: #fff3d6;
  color: #9a5b00;
  font-size: 22rpx;
}
.ticket-body { padding-top: 16rpx; }
.ticket-row {
  display: flex;
  justify-content: space-between;
  gap: 28rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f2f4f8;
}
.ticket-row:last-child { border-bottom: none; }
.label {
  font-size: 24rpx;
  color: #7b8794;
}
.value {
  flex: 1;
  text-align: right;
  font-size: 25rpx;
  color: #1f2937;
}
.strong { font-weight: 700; }
.price {
  color: #d97706;
  font-weight: 700;
}
.notice-card {
  margin-top: 22rpx;
  padding: 24rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.86);
}
.notice-title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #1f2937;
}
.notice-text {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: #6b7280;
}
.actions {
  display: flex;
  gap: 16rpx;
  margin-top: 28rpx;
}
.ghost-btn,
.solid-btn {
  flex: 1;
  height: 84rpx;
  border-radius: 24rpx;
  text-align: center;
  line-height: 84rpx;
  font-size: 26rpx;
}
.ghost-btn {
  background: rgba(255, 255, 255, 0.9);
  color: #374151;
}
.solid-btn {
  background: linear-gradient(135deg, #ffb703 0%, #ff8f00 100%);
  color: #452700;
  font-weight: 700;
}
</style>
