<template>
  <view class="container">
    <view class="balance-card">
      <text class="balance-label">当前余额</text>
      <text class="balance-value">￥{{ formatAmount(wallet.balance) }}</text>
      <view class="stat-row">
        <view class="stat-item">
          <text class="stat-label">累计充值</text>
          <text class="stat-value">￥{{ formatAmount(wallet.totalRecharged) }}</text>
        </view>
        <view class="stat-item">
          <text class="stat-label">累计消费</text>
          <text class="stat-value">￥{{ formatAmount(wallet.totalConsumed) }}</text>
        </view>
        <view class="stat-item">
          <text class="stat-label">累计退款</text>
          <text class="stat-value">￥{{ formatAmount(wallet.totalRefunded) }}</text>
        </view>
      </view>
    </view>

    <view class="panel">
      <view class="panel-title">快捷充值</view>
      <view class="amount-grid">
        <view
          v-for="amount in presetAmounts"
          :key="amount"
          class="amount-item"
          :class="{ active: selectedAmount === amount }"
          @click="selectPreset(amount)"
        >
          ￥{{ amount }}
        </view>
      </view>
      <view class="custom-row">
        <input
          v-model="customAmount"
          class="custom-input"
          type="digit"
          placeholder="输入自定义充值金额"
        />
        <button class="recharge-btn" @click="submitRecharge">立即充值</button>
      </view>
    </view>

    <view class="panel">
      <view class="panel-header">
        <text class="panel-title">最近流水</text>
        <text class="refresh-link" @click="refreshAll">刷新</text>
      </view>
      <view v-if="transactions.length === 0" class="empty">暂无流水记录</view>
      <view v-for="item in transactions" :key="item.id" class="transaction-item">
        <view class="transaction-main">
          <text class="transaction-type">{{ typeText(item.transactionType) }}</text>
          <text class="transaction-amount" :class="amountClass(item.transactionType)">
            {{ amountPrefix(item.transactionType) }}￥{{ formatAmount(item.amount) }}
          </text>
        </view>
        <view class="transaction-sub">
          <text>{{ item.remark || '-' }}</text>
          <text>{{ formatTime(item.createTime) }}</text>
        </view>
        <view class="transaction-balance">余额：￥{{ formatAmount(item.afterBalance) }}</view>
      </view>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      wallet: {
        balance: 0,
        totalRecharged: 0,
        totalConsumed: 0,
        totalRefunded: 0
      },
      transactions: [],
      presetAmounts: [100, 300, 500, 1000],
      selectedAmount: 100,
      customAmount: ''
    }
  },
  onShow() {
    this.refreshAll()
  },
  methods: {
    async refreshAll() {
      await Promise.all([this.fetchWallet(), this.fetchTransactions()])
    },
    async fetchWallet() {
      const res = await request({
        url: '/client/wallet/balance',
        method: 'GET'
      })
      if (res.data.code === 200 && res.data.data) {
        this.wallet = res.data.data
      }
    },
    async fetchTransactions() {
      const res = await request({
        url: '/client/wallet/transactions',
        method: 'GET',
        data: {
          pageNum: 1,
          pageSize: 10
        }
      })
      if (res.data.code === 200 && res.data.data) {
        this.transactions = res.data.data.list || []
      }
    },
    selectPreset(amount) {
      this.selectedAmount = amount
      this.customAmount = ''
    },
    async submitRecharge() {
      const amount = this.customAmount ? Number(this.customAmount) : this.selectedAmount
      if (!amount || amount <= 0) {
        uni.showToast({ title: '请输入有效充值金额', icon: 'none' })
        return
      }
      uni.showLoading({ title: '充值中...' })
      try {
        const res = await request({
          url: '/client/wallet/recharge',
          method: 'POST',
          data: { amount }
        })
        if (res.data.code === 200 && res.data.data) {
          this.wallet = res.data.data
          this.customAmount = ''
          uni.showToast({ title: '充值成功', icon: 'success' })
          this.fetchTransactions()
        } else {
          uni.showToast({ title: res.data.message || '充值失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: '充值失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    typeText(type) {
      const map = {
        RECHARGE: '模拟充值',
        PAY_ORDER: '订单支付',
        REFUND_ORDER: '订单退款',
        PHOTOGRAPHER_INCOME: '摄影师收入'
      }
      return map[type] || type
    },
    amountPrefix(type) {
      return type === 'PAY_ORDER' ? '-' : '+'
    },
    amountClass(type) {
      return type === 'PAY_ORDER' ? 'minus' : 'plus'
    },
    formatAmount(value) {
      const num = Number(value || 0)
      return Number.isNaN(num) ? '0.00' : num.toFixed(2)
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
    }
  }
}
</script>

<style>
.container {
  min-height: 100vh;
  background: #f5f6f8;
  padding: 24rpx;
  box-sizing: border-box;
}

.balance-card {
  background: linear-gradient(135deg, #1f8fff, #35c5ff);
  border-radius: 28rpx;
  padding: 32rpx 28rpx;
  color: #fff;
  box-shadow: 0 16rpx 32rpx rgba(31, 143, 255, 0.18);
}

.balance-label {
  font-size: 26rpx;
  opacity: 0.88;
}

.balance-value {
  display: block;
  margin-top: 20rpx;
  font-size: 64rpx;
  font-weight: 700;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  margin-top: 28rpx;
  gap: 12rpx;
}

.stat-item {
  flex: 1;
}

.stat-label {
  display: block;
  font-size: 22rpx;
  opacity: 0.82;
}

.stat-value {
  display: block;
  margin-top: 10rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.panel {
  margin-top: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
}

.refresh-link {
  color: #1f8fff;
  font-size: 24rpx;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
  margin-top: 20rpx;
}

.amount-item {
  text-align: center;
  padding: 24rpx 0;
  border-radius: 20rpx;
  background: #f6f8fb;
  color: #333;
  font-size: 30rpx;
  font-weight: 600;
  border: 2rpx solid transparent;
}

.amount-item.active {
  border-color: #1f8fff;
  background: #eef7ff;
  color: #1f8fff;
}

.custom-row {
  display: flex;
  gap: 20rpx;
  margin-top: 24rpx;
}

.custom-input {
  flex: 1;
  height: 84rpx;
  background: #f6f8fb;
  border-radius: 18rpx;
  padding: 0 24rpx;
  box-sizing: border-box;
  font-size: 28rpx;
}

.recharge-btn {
  width: 220rpx;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 18rpx;
  background: #1f8fff;
  color: #fff;
  font-size: 28rpx;
}

.transaction-item {
  padding: 22rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.transaction-item:last-child {
  border-bottom: none;
}

.transaction-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.transaction-type {
  font-size: 28rpx;
  color: #222;
  font-weight: 600;
}

.transaction-amount {
  font-size: 30rpx;
  font-weight: 700;
}

.transaction-amount.plus {
  color: #12a150;
}

.transaction-amount.minus {
  color: #e34d59;
}

.transaction-sub,
.transaction-balance {
  margin-top: 10rpx;
  display: flex;
  justify-content: space-between;
  color: #888;
  font-size: 22rpx;
}

.empty {
  text-align: center;
  color: #999;
  padding: 48rpx 0 20rpx;
}
</style>
