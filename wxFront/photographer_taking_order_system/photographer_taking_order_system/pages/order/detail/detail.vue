<template>
  <view class="container">
    <view v-if="!order && !loading" class="empty">暂无订单数据</view>

    <view v-if="order" class="content">
      <view class="card">
        <view class="card-title">基本信息</view>
        <view class="row"><text class="label">订单号</text><text class="value">{{ order.orderNo }}</text></view>
        <view class="row"><text class="label">状态</text><text class="value">{{ statusText(order.status) }}</text></view>
        <view class="row"><text class="label">创建时间</text><text class="value">{{ formatTime(order.createTime) }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">服务信息</view>
        <view class="row"><text class="label">套餐</text><text class="value">{{ order.packageTitle }}</text></view>
        <view class="row"><text class="label">摄影师</text><text class="value">{{ order.photographerName }}</text></view>
        <view class="row"><text class="label">日期</text><text class="value">{{ formatDate(order.serviceDate) }}</text></view>
        <view class="row"><text class="label">时间</text><text class="value">{{ order.serviceTime }}</text></view>
        <view class="row"><text class="label">地点</text><text class="value">{{ order.serviceLocation || '-' }}</text></view>
        <view class="row"><text class="label">人数</text><text class="value">{{ order.peopleCount }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">支付与金额</view>
        <view class="row"><text class="label">实付金额</text><text class="value price">￥{{ formatPrice(order.price) }}</text></view>
        <view class="row"><text class="label">原价</text><text class="value">￥{{ formatPrice(order.originalPrice) }}</text></view>
        <view class="row"><text class="label">支付方式</text><text class="value">{{ payTypeText(order.paymentType) }}</text></view>
        <view class="row"><text class="label">支付单号</text><text class="value">{{ order.paymentNo || '-' }}</text></view>
        <view class="row"><text class="label">支付时间</text><text class="value">{{ formatTime(order.paymentTime) }}</text></view>
      </view>

      <view class="card" v-if="order.cancelReason || order.cancelTime">
        <view class="card-title">取消信息</view>
        <view class="row"><text class="label">取消原因</text><text class="value">{{ order.cancelReason || '-' }}</text></view>
        <view class="row"><text class="label">取消时间</text><text class="value">{{ formatTime(order.cancelTime) }}</text></view>
      </view>

      <view class="card" v-if="order.refundAmount || order.refundNo || order.refundTime || order.refundReason">
        <view class="card-title">退款信息</view>
        <view class="row"><text class="label">退款金额</text><text class="value">￥{{ formatPrice(order.refundAmount) }}</text></view>
        <view class="row"><text class="label">退款原因</text><text class="value">{{ order.refundReason || '-' }}</text></view>
        <view class="row"><text class="label">退款单号</text><text class="value">{{ order.refundNo || '-' }}</text></view>
        <view class="row"><text class="label">退款时间</text><text class="value">{{ formatTime(order.refundTime) }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">联系人</view>
        <view class="row"><text class="label">客户昵称</text><text class="value">{{ order.wxNickname || '-' }}</text></view>
        <view class="row"><text class="label">姓名</text><text class="value">{{ order.contactName || '-' }}</text></view>
        <view class="row"><text class="label">电话</text><text class="value">{{ order.contactPhone || '-' }}</text></view>
      </view>

      <view class="action-bar">
        <button class="back-btn" @click="goBack">返回</button>
      </view>
    </view>

    <view v-if="loading" class="loading">加载中...</view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      order: null,
      loading: false
    }
  },
  onLoad(query) {
    const id = query?.id
    if (!id) {
      uni.showToast({ title: '缺少订单ID', icon: 'none' })
      return
    }
    this.fetchDetail(id)
  },
  methods: {
    async fetchDetail(id) {
      this.loading = true
      try {
        const res = await request({ url: `/client/order/${id}`, method: 'GET' })
        if (res.data.code === 200 && res.data.data) {
          this.order = res.data.data
        } else {
          uni.showToast({ title: res.data.message || '获取订单详情失败', icon: 'none' })
        }
      } catch (e) {
        console.error('获取订单详情失败:', e)
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    statusText(st) {
      const map = { 0: '待支付', 1: '待接单', 2: '待拍摄', 3: '拍摄中', 4: '待交付', 5: '已完成', 6: '已取消', 7: '已关闭' }
      return map[st] || '未知'
    },
    payTypeText(t) {
      const map = { 1: '微信', 2: '支付宝' }
      return map[t] || '-'
    },
    formatTime(t) {
      if (!t) return '-'
      try {
        const d = new Date(t)
        const y = d.getFullYear()
        const m = ('0' + (d.getMonth() + 1)).slice(-2)
        const day = ('0' + d.getDate()).slice(-2)
        const hh = ('0' + d.getHours()).slice(-2)
        const mm = ('0' + d.getMinutes()).slice(-2)
        return `${y}-${m}-${day} ${hh}:${mm}`
      } catch {
        return t
      }
    },
    formatDate(t) {
      if (!t) return '-'
      try {
        const d = new Date(t)
        const y = d.getFullYear()
        const m = ('0' + (d.getMonth() + 1)).slice(-2)
        const day = ('0' + d.getDate()).slice(-2)
        return `${y}-${m}-${day}`
      } catch { return '-' }
    },
    formatPrice(p) {
      if (p == null) return '--'
      try { return Number(p).toFixed(2) } catch { return p }
    },
    goBack() {
      uni.navigateBack({ delta: 1 })
    }
  }
}
</script>

<style>
.container { display: flex; flex-direction: column; min-height: 100vh; background: #f5f5f5; }
.loading { text-align: center; color: #999; padding: 24px; }
.content { padding: 12px; }
.card { background: #fff; border-radius: 8px; box-shadow: 0 1px 5px rgba(0,0,0,0.06); padding: 12px; margin-bottom: 12px; }
.card-title { font-size: 16px; font-weight: 600; color: #111; margin-bottom: 8px; }
.row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee; }
.row:last-child { border-bottom: none; }
.label { color: #666; font-size: 14px; }
.value { color: #333; font-size: 14px; }
.price { color: #e60012; font-weight: 600; }
.action-bar { display: flex; justify-content: center; padding: 16px 0; }
.back-btn { background: #007AFF; color: #fff; border: none; border-radius: 6px; padding: 10px 16px; }
.empty { text-align: center; color: #999; padding: 24px; }
</style>