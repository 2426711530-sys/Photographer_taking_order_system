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

      <view class="card" v-if="order.refundStatus > 0">
        <view class="card-title">退款信息</view>
        <view class="row"><text class="label">退款状态</text><text class="value">{{ refundStatusText(order.refundStatus) }}</text></view>
        <view class="row" v-if="order.refundAmount"><text class="label">退款金额</text><text class="value">￥{{ formatPrice(order.refundAmount) }}</text></view>
        <view class="row" v-if="order.refundReason"><text class="label">退款原因</text><text class="value">{{ order.refundReason }}</text></view>
        <view class="row" v-if="order.refundNo"><text class="label">退款单号</text><text class="value">{{ order.refundNo }}</text></view>
        <view class="row" v-if="order.refundTime"><text class="label">退款时间</text><text class="value">{{ formatTime(order.refundTime) }}</text></view>
        <view class="row" v-if="order.adminNote"><text class="label">管理员备注</text><text class="value">{{ order.adminNote }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">联系人</view>
        <view class="row"><text class="label">客户昵称</text><text class="value">{{ order.wxNickname || '-' }}</text></view>
        <view class="row"><text class="label">姓名</text><text class="value">{{ order.contactName || '-' }}</text></view>
        <view class="row"><text class="label">电话</text><text class="value">{{ order.contactPhone || '-' }}</text></view>
      </view>

      <view class="action-bar">
        <button class="back-btn" @click="goBack">返回</button>
        <button class="pay-btn" v-if="order.status === 0" @click="openPay">立即支付</button>
        <button class="refund-btn" v-if="(order.status === 1 || order.status === 2) && order.refundStatus === 0" @click="openRefund">申请退款</button>
      </view>
    </view>

    <view v-if="loading" class="loading">加载中...</view>

    <!-- 支付弹窗 -->
    <u-popup :show="showPay" mode="bottom" @close="closePay">
      <view class="pay-popup">
        <view class="pay-title">确认支付</view>
        <view class="pay-amount">￥{{ formatPrice(order?.price) }}</view>
        <button class="pay-confirm-btn" @click="confirmPay">微信支付</button>
      </view>
    </u-popup>

    <!-- 退款弹窗 -->
    <u-popup :show="showRefund" mode="bottom" @close="closeRefund">
      <view class="refund-popup">
        <view class="refund-title">申请退款</view>
        <u-textarea v-model="refundReason" placeholder="请输入退款原因" count maxlength="100"></u-textarea>
        <view class="refund-actions">
          <button class="refund-confirm-btn" @click="confirmRefund">提交申请</button>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      order: null,
      loading: false,
      showPay: false,
      showRefund: false,
      refundReason: ''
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
    refundStatusText(st) {
      const map = { 0: '无退款', 1: '退款申请中', 2: '退款审核通过(退款中)', 3: '已退款', 4: '退款拒绝' }
      return map[st] || '-'
    },
    openPay() {
      this.showPay = true
    },
    closePay() {
      this.showPay = false
    },
    async confirmPay() {
      if (!this.order || this.order.status !== 0) return
      uni.showLoading({ title: '正在发起支付...' })
      try {
        const res = await request({
          url: '/client/pay/create',
          method: 'POST',
          data: { orderId: this.order.id },
          header: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        if (res.data.code === 200 && res.data.data) {
          const payParams = res.data.data
          // 这里是模拟支付，所以直接调用后端 notify 进行状态扭转
          uni.showModal({
            title: '模拟支付',
            content: '确认支付 ￥' + this.formatPrice(this.order.price) + '？',
            success: async (mRes) => {
              if (mRes.confirm) {
                const notifyRes = await request({
                  url: '/client/pay/notify',
                  method: 'POST',
                  data: { mockOrderId: payParams.mockOrderId }
                })
                if (notifyRes.data.code === 200) {
                  uni.showToast({ title: '支付成功', icon: 'success' })
                  this.showPay = false
                  this.fetchDetail(this.order.id)
                } else {
                  uni.showToast({ title: '支付失败', icon: 'none' })
                }
              }
            }
          })
        } else {
          uni.showToast({ title: res.data.message || '发起支付失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    openRefund() {
      this.refundReason = ''
      this.showRefund = true
    },
    closeRefund() {
      this.showRefund = false
    },
    async confirmRefund() {
      if (!this.refundReason.trim()) {
        return uni.showToast({ title: '请输入退款原因', icon: 'none' })
      }
      uni.showLoading({ title: '提交中...' })
      try {
        const res = await request({
          url: '/client/order/refund/apply',
          method: 'POST',
          data: { orderId: this.order.id, reason: this.refundReason },
          header: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        if (res.data.code === 200) {
          uni.showToast({ title: '退款申请已提交', icon: 'success' })
          this.showRefund = false
          this.fetchDetail(this.order.id)
        } else {
          uni.showToast({ title: res.data.message || '申请失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: '请求失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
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
.back-btn { background: #f0f0f0; color: #333; border: none; border-radius: 6px; padding: 10px 16px; margin: 0 8px; flex: 1; }
.pay-btn { background: #007AFF; color: #fff; border: none; border-radius: 6px; padding: 10px 16px; margin: 0 8px; flex: 2; }
.refund-btn { background: #e60012; color: #fff; border: none; border-radius: 6px; padding: 10px 16px; margin: 0 8px; flex: 2; }
.empty { text-align: center; color: #999; padding: 24px; }

.pay-popup { padding: 24px; background: #fff; border-radius: 16px 16px 0 0; }
.pay-title { font-size: 18px; font-weight: bold; text-align: center; margin-bottom: 16px; }
.pay-amount { font-size: 32px; font-weight: bold; color: #e60012; text-align: center; margin-bottom: 24px; }
.pay-confirm-btn { background: #07c160; color: #fff; border-radius: 24px; font-size: 16px; padding: 12px 0; border: none; }

.refund-popup { padding: 24px; background: #fff; border-radius: 16px 16px 0 0; }
.refund-title { font-size: 18px; font-weight: bold; text-align: center; margin-bottom: 16px; }
.refund-actions { margin-top: 24px; }
.refund-confirm-btn { background: #007AFF; color: #fff; border-radius: 24px; font-size: 16px; padding: 12px 0; border: none; }
</style>