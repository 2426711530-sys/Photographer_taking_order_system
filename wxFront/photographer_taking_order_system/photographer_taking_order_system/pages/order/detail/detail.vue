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
        <view class="row"><text class="label">摄影师</text><text class="value">{{ order.photographerName || '-' }}</text></view>
        <view class="row"><text class="label">日期</text><text class="value">{{ formatDate(order.serviceDate) }}</text></view>
        <view class="row"><text class="label">时间</text><text class="value">{{ order.serviceTime || '-' }}</text></view>
        <view class="row"><text class="label">地点</text><text class="value">{{ order.serviceLocation || '-' }}</text></view>
        <view class="row"><text class="label">人数</text><text class="value">{{ order.peopleCount || '-' }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">金额信息</view>
        <view class="row"><text class="label">应付金额</text><text class="value price">￥{{ formatPrice(order.price) }}</text></view>
        <view class="row"><text class="label">原价</text><text class="value">￥{{ formatPrice(order.originalPrice) }}</text></view>
        <view class="row"><text class="label">支付方式</text><text class="value">{{ payTypeText(order.paymentType) }}</text></view>
        <view class="row"><text class="label">支付单号</text><text class="value">{{ order.paymentNo || '-' }}</text></view>
        <view class="row"><text class="label">支付时间</text><text class="value">{{ formatTime(order.paymentTime) }}</text></view>
      </view>

      <view class="card" v-if="order.refundStatus > 0">
        <view class="card-title">退款信息</view>
        <view class="row"><text class="label">退款状态</text><text class="value">{{ refundStatusText(order.refundStatus) }}</text></view>
        <view class="row" v-if="order.refundAmount"><text class="label">退款金额</text><text class="value">￥{{ formatPrice(order.refundAmount) }}</text></view>
        <view class="row" v-if="order.refundReason"><text class="label">退款原因</text><text class="value">{{ order.refundReason }}</text></view>
        <view class="row" v-if="order.refundTime"><text class="label">退款时间</text><text class="value">{{ formatTime(order.refundTime) }}</text></view>
        <view class="row" v-if="order.adminNote"><text class="label">管理员备注</text><text class="value">{{ order.adminNote }}</text></view>
      </view>

      <view class="card" v-if="deliveryInfo">
        <view class="card-title">交付信息</view>
        <view class="row"><text class="label">交付方式</text><text class="value">{{ deliveryInfo.deliveryType === 1 ? '网盘链接' : '在线图片' }}</text></view>
        <view class="row">
          <text class="label">交付链接</text>
          <text class="value link" @click="copyText(deliveryInfo.fileUrl)">{{ deliveryInfo.fileUrl }}</text>
        </view>
        <view class="row" v-if="deliveryInfo.accessCode">
          <text class="label">提取码</text>
          <text class="value link" @click="copyText(deliveryInfo.accessCode)">{{ deliveryInfo.accessCode }}</text>
        </view>
        <view class="row" v-if="deliveryInfo.remark"><text class="label">备注</text><text class="value">{{ deliveryInfo.remark }}</text></view>
        <view class="row"><text class="label">交付时间</text><text class="value">{{ formatTime(deliveryInfo.createTime) }}</text></view>
      </view>

      <view class="card">
        <view class="card-title">联系信息</view>
        <view class="row"><text class="label">客户昵称</text><text class="value">{{ order.wxNickname || '-' }}</text></view>
        <view class="row"><text class="label">联系人</text><text class="value">{{ order.contactName || '-' }}</text></view>
        <view class="row"><text class="label">联系电话</text><text class="value">{{ order.contactPhone || '-' }}</text></view>
      </view>

      <view class="action-bar">
        <button class="back-btn" @click="goBack">返回</button>
        <template v-if="order.customerId === userId">
          <button class="cancel-btn" v-if="order.status === 0" @click="confirmCancel">取消订单</button>
          <button class="pay-btn" v-if="order.status === 0" @click="openPay">余额支付</button>
          <button class="refund-btn" v-if="(order.status === 1 || order.status === 2) && order.refundStatus === 0" @click="openRefund">申请退款</button>
          <button class="confirm-btn" v-if="order.status === 4" @click="confirmReceipt">确认收货</button>
        </template>
        <template v-else-if="order.photographerId">
          <button class="confirm-btn" v-if="order.status === 1 && order.refundStatus === 0" @click="acceptOrder">确认接单</button>
          <button class="confirm-btn" v-if="order.status === 2 && order.refundStatus === 0" @click="startShooting">开始拍摄</button>
          <button class="confirm-btn" v-if="order.status === 3 && order.refundStatus === 0" @click="openDeliver">交付作品</button>
        </template>
      </view>
    </view>

    <view v-if="loading" class="loading">加载中...</view>

    <u-popup :show="showPay" mode="bottom" @close="closePay">
      <view class="pay-popup">
        <view class="pay-title">确认余额支付</view>
        <view class="pay-amount">￥{{ formatPrice(order?.price) }}</view>
        <button class="pay-confirm-btn" @click="confirmPay">立即支付</button>
      </view>
    </u-popup>

    <u-popup :show="showRefund" mode="bottom" @close="closeRefund">
      <view class="refund-popup">
        <view class="refund-title">申请退款</view>
        <u-textarea v-model="refundReason" placeholder="请输入退款原因" count maxlength="100"></u-textarea>
        <view class="refund-actions">
          <button class="refund-confirm-btn" @click="confirmRefund">提交申请</button>
        </view>
      </view>
    </u-popup>

    <u-popup :show="showDeliver" mode="bottom" @close="closeDeliver" :closeable="true">
      <view class="refund-popup">
        <view class="refund-title">交付作品</view>
        <u-form :model="deliveryForm" labelWidth="80">
          <u-form-item label="交付方式">
            <u-radio-group v-model="deliveryForm.deliveryType">
              <u-radio :name="1" label="网盘链接"></u-radio>
              <u-radio :name="2" label="在线图片" style="margin-left:20px;"></u-radio>
            </u-radio-group>
          </u-form-item>
          <u-form-item label="交付地址">
            <u-input v-model="deliveryForm.fileUrl" placeholder="请输入网盘链接或资源地址" />
          </u-form-item>
          <u-form-item label="提取码">
            <u-input v-model="deliveryForm.accessCode" placeholder="如有提取码请填写" />
          </u-form-item>
          <u-form-item label="备注">
            <u-textarea v-model="deliveryForm.remark" placeholder="给客户留一句话" count maxlength="100"></u-textarea>
          </u-form-item>
        </u-form>
        <view class="refund-actions">
          <button class="refund-confirm-btn" @click="confirmDeliver">确认交付</button>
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
      userId: Number(uni.getStorageSync('userId')) || 0,
      order: null,
      deliveryInfo: null,
      loading: false,
      showPay: false,
      showRefund: false,
      showDeliver: false,
      refundReason: '',
      deliveryForm: {
        deliveryType: 1,
        fileUrl: '',
        accessCode: '',
        remark: ''
      }
    }
  },
  onLoad(query) {
    try {
      const userInfoStr = uni.getStorageSync('userInfo')
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr)
        this.userId = Number(userInfo.id || this.userId || 0)
      }
    } catch (e) {}
    if (!query?.id) {
      uni.showToast({ title: '缺少订单ID', icon: 'none' })
      return
    }
    this.fetchDetail(query.id)
  },
  methods: {
    async fetchDetail(id) {
      this.loading = true
      try {
        const res = await request({ url: `/client/order/${id}`, method: 'GET' })
        if (res.data.code === 200 && res.data.data) {
          this.order = res.data.data
          if (this.order.status >= 4) {
            this.fetchDeliveryInfo(id)
          }
        } else {
          uni.showToast({ title: res.data.message || '获取订单详情失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async fetchDeliveryInfo(id) {
      try {
        const res = await request({ url: `/client/order/${id}/delivery`, method: 'GET' })
        if (res.data.code === 200 && res.data.data) {
          this.deliveryInfo = res.data.data
        }
      } catch (e) {
        console.error('获取交付信息失败', e)
      }
    },
    copyText(text) {
      if (!text) return
      uni.setClipboardData({
        data: text,
        success: () => uni.showToast({ title: '已复制', icon: 'success' })
      })
    },
    confirmCancel() {
      uni.showModal({
        title: '提示',
        content: '确定要取消该订单吗？',
        success: async (res) => {
          if (!res.confirm) return
          const result = await request({ url: `/client/order/${this.order.id}/cancel`, method: 'PUT' })
          if (result.data.code === 200) {
            uni.showToast({ title: '已取消', icon: 'success' })
            this.fetchDetail(this.order.id)
          } else {
            uni.showToast({ title: result.data.message || '取消失败', icon: 'none' })
          }
        }
      })
    },
    acceptOrder() {
      uni.showModal({
        title: '提示',
        content: '确认接下这笔订单吗？',
        success: async (res) => {
          if (!res.confirm) return
          const result = await request({ url: `/client/order/photographer/${this.order.id}/accept`, method: 'PUT' })
          if (result.data.code === 200) {
            uni.showToast({ title: '接单成功', icon: 'success' })
            this.fetchDetail(this.order.id)
          } else {
            uni.showToast({ title: result.data.message || '接单失败', icon: 'none' })
          }
        }
      })
    },
    startShooting() {
      uni.showModal({
        title: '提示',
        content: '确认开始拍摄吗？',
        success: async (res) => {
          if (!res.confirm) return
          const result = await request({ url: `/client/order/photographer/${this.order.id}/start`, method: 'PUT' })
          if (result.data.code === 200) {
            uni.showToast({ title: '状态已更新', icon: 'success' })
            this.fetchDetail(this.order.id)
          } else {
            uni.showToast({ title: result.data.message || '操作失败', icon: 'none' })
          }
        }
      })
    },
    openPay() {
      this.showPay = true
    },
    closePay() {
      this.showPay = false
    },
    async confirmPay() {
      if (!this.order || this.order.status !== 0) return
      uni.showLoading({ title: '支付中...' })
      try {
        const res = await request({
          url: '/client/pay/create',
          method: 'POST',
          data: { orderId: this.order.id },
          header: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        if (res.data.code === 200) {
          uni.showToast({ title: '支付成功', icon: 'success' })
          this.showPay = false
          this.fetchDetail(this.order.id)
        } else if ((res.data.message || '').includes('余额不足')) {
          this.showPay = false
          uni.showModal({
            title: '余额不足',
            content: '当前余额不足，是否前往钱包充值？',
            success: (modalRes) => {
              if (modalRes.confirm) {
                uni.navigateTo({ url: '/pages/wallet/index' })
              }
            }
          })
        } else {
          uni.showToast({ title: res.data.message || '支付失败', icon: 'none' })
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
    openDeliver() {
      this.deliveryForm = { deliveryType: 1, fileUrl: '', accessCode: '', remark: '' }
      this.showDeliver = true
    },
    closeDeliver() {
      this.showDeliver = false
    },
    async confirmRefund() {
      if (!this.refundReason.trim()) {
        uni.showToast({ title: '请输入退款原因', icon: 'none' })
        return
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
      } finally {
        uni.hideLoading()
      }
    },
    async confirmDeliver() {
      if (!this.deliveryForm.fileUrl.trim()) {
        uni.showToast({ title: '请填写交付地址', icon: 'none' })
        return
      }
      uni.showLoading({ title: '提交中...' })
      try {
        const res = await request({
          url: `/client/order/photographer/${this.order.id}/deliver`,
          method: 'POST',
          data: this.deliveryForm
        })
        if (res.data.code === 200) {
          uni.showToast({ title: '交付成功', icon: 'success' })
          this.showDeliver = false
          this.fetchDetail(this.order.id)
        } else {
          uni.showToast({ title: res.data.message || '交付失败', icon: 'none' })
        }
      } finally {
        uni.hideLoading()
      }
    },
    confirmReceipt() {
      uni.showModal({
        title: '提示',
        content: '确认收到作品并完成订单吗？',
        success: async (res) => {
          if (!res.confirm) return
          const result = await request({ url: `/client/order/${this.order.id}/confirm`, method: 'PUT' })
          if (result.data.code === 200) {
            uni.showToast({ title: '订单已完成', icon: 'success' })
            this.fetchDetail(this.order.id)
          } else {
            uni.showToast({ title: result.data.message || '确认失败', icon: 'none' })
          }
        }
      })
    },
    statusText(status) {
      const map = { 0: '待支付', 1: '待接单', 2: '待拍摄', 3: '拍摄中', 4: '待交付', 5: '已完成', 6: '已取消', 7: '已关闭' }
      return map[status] || '未知'
    },
    refundStatusText(status) {
      const map = { 0: '无退款', 1: '退款申请中', 2: '退款审核通过', 3: '已退款', 4: '退款已拒绝' }
      return map[status] || '-'
    },
    payTypeText(type) {
      return type === 3 ? '余额支付' : (type === 1 ? '微信支付' : '-')
    },
    formatTime(value) {
      if (!value) return '-'
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return value
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const hh = String(date.getHours()).padStart(2, '0')
      const mm = String(date.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${d} ${hh}:${mm}`
    },
    formatDate(value) {
      if (!value) return '-'
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return value
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}-${m}-${d}`
    },
    formatPrice(value) {
      const num = Number(value || 0)
      return Number.isNaN(num) ? '--' : num.toFixed(2)
    },
    goBack() {
      uni.navigateBack({ delta: 1 })
    }
  }
}
</script>

<style>
.container { display: flex; flex-direction: column; min-height: 100vh; background: #f5f5f5; }
.loading, .empty { text-align: center; color: #999; padding: 24px; }
.content { padding: 12px; }
.card { background: #fff; border-radius: 8px; box-shadow: 0 1px 5px rgba(0,0,0,0.06); padding: 12px; margin-bottom: 12px; }
.card-title { font-size: 16px; font-weight: 600; color: #111; margin-bottom: 8px; }
.row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee; gap: 18px; }
.row:last-child { border-bottom: none; }
.label { color: #666; font-size: 14px; }
.value { color: #333; font-size: 14px; text-align: right; flex: 1; }
.value.link { color: #007AFF; }
.price { color: #e60012; font-weight: 600; }
.action-bar { display: flex; justify-content: center; padding: 16px 0; gap: 10px; }
.back-btn, .pay-btn, .refund-btn, .cancel-btn, .confirm-btn { border: none; border-radius: 6px; padding: 10px 16px; flex: 1; color: #fff; }
.back-btn { background: #b0b4bb; }
.pay-btn { background: #007AFF; }
.refund-btn { background: #e60012; }
.cancel-btn { background: #999; }
.confirm-btn { background: #07c160; }
.pay-popup, .refund-popup { padding: 24px; background: #fff; border-radius: 16px 16px 0 0; }
.pay-title, .refund-title { font-size: 18px; font-weight: bold; text-align: center; margin-bottom: 16px; }
.pay-amount { font-size: 32px; font-weight: bold; color: #e60012; text-align: center; margin-bottom: 24px; }
.pay-confirm-btn, .refund-confirm-btn { background: #07c160; color: #fff; border-radius: 24px; font-size: 16px; padding: 12px 0; border: none; }
.refund-confirm-btn { background: #007AFF; margin-top: 24px; }
</style>
