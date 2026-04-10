<template>
  <view class="container">
    <view class="status-tabs">
      <scroll-view class="tabs-scroll" scroll-x>
        <view
          class="tab"
          v-for="opt in statusOptions"
          :key="String(opt.value)"
          :class="{ active: currentStatus === opt.value }"
          @click="switchStatus(opt.value)"
        >
          {{ opt.label }}
        </view>
      </scroll-view>
    </view>

    <view class="orders-area">
      <scroll-view class="orders-scroll" scroll-y @scrolltolower="onScrollToLower">
        <view v-if="orders.length === 0 && !loading" class="empty">暂无订单</view>

        <view class="order-item" v-for="order in orders" :key="order.id" @click="goDetail(order.id)">
          <view class="order-header">
            <text class="order-no">订单号：{{ order.orderNo }}</text>
            <text class="order-status">{{ statusText(order.status) }}</text>
          </view>
          <view class="order-body">
            <text class="title">{{ order.packageTitle }}</text>
            <text class="price">￥{{ formatPrice(order.price) }}</text>
          </view>
          <view class="order-footer">
            <text class="contact">联系人：{{ order.contactName }} {{ order.contactPhone }}</text>
            <text class="time">{{ formatTime(order.createTime) }}</text>
          </view>
        </view>

        <view class="loading-more"><text v-if="loading">{{ loadingText }}</text></view>
      </scroll-view>
    </view>
  </view>
 </template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      statusOptions: [
        { label: '全部', value: null },
        { label: '待支付', value: 0 },
        { label: '待接单', value: 1 },
        { label: '待拍摄', value: 2 },
        { label: '拍摄中', value: 3 },
        { label: '待交付', value: 4 },
        { label: '已完成', value: 5 },
        { label: '已取消', value: 6 },
        { label: '已关闭', value: 7 }
      ],
      currentStatus: null,
      orders: [],
      pageNum: 1,
      pageSize: 10,
      totalPages: 0,
      loading: false,
      loadingText: '加载中...',
      noMore: false
    }
  },
  mounted() {
    this.loadOrders(true)
  },
  methods: {
    switchStatus(val) {
      if (this.currentStatus === val) return
      this.currentStatus = val
      this.loadOrders(true)
    },
    async loadOrders(reset = false) {
      if (this.loading || (this.noMore && !reset)) return
      this.loading = true
      if (reset) {
        this.pageNum = 1
        this.noMore = false
        this.orders = []
      }
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.currentStatus !== null && this.currentStatus !== undefined) {
          params.status = this.currentStatus
        }
        const res = await request({
          url: '/client/order/list',
          method: 'GET',
          data: params
        })
        // 兼容两种返回：
        // 1) { code:200, data:{ totalPages, list, ... } }
        // 2) { pageNum, pageSize, totalPages, list, ... }
        const hasCode = typeof res.data?.code !== 'undefined'
        const result = hasCode ? (res.data?.data || {}) : (res.data || {})
        if ((hasCode && res.data.code === 200) || (!hasCode && Array.isArray(result.list))) {
          this.totalPages = result.totalPages || result.pages || 0
          const list = result.list || result.items || []
          const mapped = list.map(o => ({
            id: o.id,
            orderNo: o.orderNo,
            packageTitle: o.packageTitle,
            price: o.price,
            status: o.status,
            contactName: o.contactName,
            contactPhone: o.contactPhone,
            createTime: o.createTime
          }))
          // 合并并去重，防止后端分页数据偏移导致重复
          const allList = reset ? mapped : this.orders.concat(mapped)
          const seen = new Set()
          this.orders = []
          for (const item of allList) {
            if (!seen.has(item.id)) {
              seen.add(item.id)
              this.orders.push(item)
            }
          }
          // 统一按创建时间倒序
          this.orders.sort((a, b) => {
            const ta = a.createTime ? new Date(a.createTime).getTime() : 0
            const tb = b.createTime ? new Date(b.createTime).getTime() : 0
            return tb - ta
          })
          if (this.pageNum >= (this.totalPages || 0)) {
            this.noMore = true
            this.loadingText = '没有更多数据了'
          } else {
            this.pageNum++
            this.loadingText = '加载中...'
          }
        } else {
          uni.showToast({
            title: res.data?.message || '获取订单失败',
            icon: 'none'
          })
        }
      } catch (e) {
        console.error('获取订单失败:', e)
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    onScrollToLower() {
      if (!this.noMore) this.loadOrders()
    },
    goDetail(id) {
      uni.navigateTo({ url: `/pages/order/detail/detail?id=${id}` })
    },
    statusText(st) {
      const map = { 0: '待支付', 1: '待接单', 2: '待拍摄', 3: '拍摄中', 4: '待交付', 5: '已完成', 6: '已取消', 7: '已关闭' }
      return map[st] || '未知'
    },
    formatTime(t) {
      if (!t) return ''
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
    formatPrice(p) {
      if (p == null) return '--'
      try {
        return Number(p).toFixed(2)
      } catch {
        return p
      }
    }
  }
}
</script>

<style>
.container { display: flex; flex-direction: column; height: 100vh; background-color: #f5f5f5; }
.status-tabs { background: #fff; border-bottom: 1px solid #eee; }
.tabs-scroll { white-space: nowrap; padding: 10px 12px; }
.tab { display: inline-block; padding: 8px 12px; margin-right: 8px; border-radius: 16px; background: #f0f0f0; color: #333; font-size: 14px; }
.tab.active { background: #007AFF; color: #fff; }
.orders-area { flex: 1; }
.orders-scroll { height: 100%; }
.empty { text-align: center; color: #999; padding: 24px; }
.order-item { background: #fff; margin: 10px 12px; padding: 12px; border-radius: 8px; box-shadow: 0 1px 5px rgba(0,0,0,0.06); }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-no { color: #333; font-size: 14px; }
.order-status { color: #007AFF; font-size: 14px; }
.order-body { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 8px; }
.title { color: #111; font-size: 16px; font-weight: 600; }
.price { color: #e60012; font-size: 16px; font-weight: 600; }
.order-footer { display: flex; justify-content: space-between; color: #666; font-size: 12px; }
.loading-more { text-align: center; color: #999; padding: 12px; }
</style>