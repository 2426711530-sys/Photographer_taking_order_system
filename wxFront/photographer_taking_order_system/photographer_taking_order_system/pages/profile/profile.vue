<template>
  <view class="page">
    <view class="header">
      <text class="page-title">服务</text>
    </view>

    <view class="hero-card">
      <view class="hero-user">
        <image v-if="userData.wxAvatar && !avatarLoadFailed" class="hero-avatar" :src="userData.wxAvatar" mode="aspectFill" @error="avatarLoadFailed = true"></image>
        <view v-else class="hero-avatar hero-avatar--fallback">
          <text class="hero-avatar__text">{{ userInitial }}</text>
        </view>
        <view class="hero-copy">
          <text class="hero-name">{{ userData.wxNickname || '点击设置昵称' }}</text>
          <text class="hero-id" v-if="userId">ID {{ userId }}</text>
        </view>
      </view>

      <view class="hero-actions">
        <view class="hero-action" @click="goQuickAction">
          <ProfileServiceIcon name="scan" />
          <text class="hero-action__title">收付款</text>
        </view>

        <view class="hero-divider"></view>

        <view class="hero-action" @click="openWallet">
          <ProfileServiceIcon name="wallet" />
          <text class="hero-action__title">钱包</text>
          <text class="hero-action__value">¥{{ formatAmount(wallet.balance) }}</text>
        </view>
      </view>
    </view>

    <view class="section-card" v-for="group in groups" :key="group.title">
      <view class="section-title">{{ group.title }}</view>
      <view class="section-grid">
        <view class="service-item" v-for="item in group.items" :key="item.text" @click="handleMenuClick(item)">
          <view class="service-icon-wrap">
            <ProfileServiceIcon :name="item.icon" />
            <view v-if="shouldShowBadge(item)" class="service-badge"></view>
          </view>
          <text class="service-text">{{ item.text }}</text>
          <text class="service-sub" v-if="item.sub">{{ item.sub }}</text>
        </view>
      </view>
    </view>

    <RedTabBar current="profile" />
  </view>
</template>

<script>
import { request } from '@/utils/request.js'
import RedTabBar from '@/components/RedTabBar.vue'
import ProfileServiceIcon from '@/components/ProfileServiceIcon.vue'

export default {
  components: {
    RedTabBar,
    ProfileServiceIcon
  },
  data() {
    return {
      userData: {
        wxAvatar: '',
        wxNickname: ''
      },
      avatarLoadFailed: false,
      userId: '',
      wallet: {
        balance: 0
      },
      photographerOrderBadge: false,
      groups: [
        {
          title: '创作管理',
          items: [
            { text: '我的订单', path: '/pages/order/list', icon: 'order' },
            { text: '我的接单', path: '/pages/order/photographer_orders', icon: 'bag' },
            { text: '我的帖子', path: '/pages/post/my_posts', icon: 'camera' },
            { text: '套餐管理', path: '/pages/package/list', icon: 'grid' }
          ]
        },
        {
          title: '账号服务',
          items: [
            { text: '我的收藏', path: '', icon: 'heart', sub: '开发中' },
            { text: '设置资料', path: '', icon: 'setting', sub: '编辑昵称头像' },
            { text: '帮助反馈', path: '', icon: 'help', sub: '开发中' },
            { text: '钱包明细', path: '/pages/wallet/index', icon: 'wallet' }
          ]
        }
      ]
    }
  },
  computed: {
    userInitial() {
      const nickname = (this.userData.wxNickname || '').trim()
      return nickname ? nickname.slice(0, 1).toUpperCase() : 'U'
    }
  },
  onShow() {
    try {
      uni.hideTabBar()
    } catch (_) {}
    this.restoreLocalUser()
    this.fetchUserProfile()
    this.fetchWallet()
    this.fetchPhotographerOrderBadge()
  },
  methods: {
    restoreLocalUser() {
      try {
        const userInfoStr = uni.getStorageSync('userInfo')
        if (!userInfoStr) return
        const userInfo = JSON.parse(userInfoStr)
        if (userInfo.id) this.userId = userInfo.id
        if (userInfo.avatarUrl || userInfo.wxAvatar) {
          this.userData.wxAvatar = userInfo.avatarUrl || userInfo.wxAvatar
          this.avatarLoadFailed = false
        }
        if (userInfo.nickName || userInfo.wxNickName || userInfo.wxNickname) {
          this.userData.wxNickname = userInfo.nickName || userInfo.wxNickName || userInfo.wxNickname
        }
      } catch (e) {
        console.error('读取本地用户信息失败', e)
      }
    },

    async fetchUserProfile() {
      try {
        const res = await request({
          url: '/client/user/profile',
          method: 'GET'
        })
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          const data = res.data.data || {}
          if (data.wxAvatar) {
            this.userData.wxAvatar = data.wxAvatar
            this.avatarLoadFailed = false
          }
          if (data.wxNickName) this.userData.wxNickname = data.wxNickName
        }
      } catch (e) {
        console.error('获取用户信息失败', e)
      }
    },

    async fetchWallet() {
      try {
        const res = await request({
          url: '/client/wallet/balance',
          method: 'GET'
        })
        if (res.data.code === 200 && res.data.data) {
          this.wallet = res.data.data
        }
      } catch (e) {
        console.error('获取钱包信息失败', e)
      }
    },

    async fetchPhotographerOrderBadge() {
      try {
        const [bookingRes, waitingRes] = await Promise.all([
          request({
            url: '/client/user/my-photographer-orders',
            method: 'GET',
            data: {
              status: 0,
              pageNum: 1,
              pageSize: 1
            }
          }),
          request({
            url: '/client/user/my-photographer-orders',
            method: 'GET',
            data: {
              status: 1,
              pageNum: 1,
              pageSize: 1
            }
          })
        ])

        const bookingTotal = this.extractOrderTotal(bookingRes)
        const waitingTotal = this.extractOrderTotal(waitingRes)
        this.photographerOrderBadge = bookingTotal + waitingTotal > 0
      } catch (e) {
        this.photographerOrderBadge = false
        console.error('fetch photographer badge failed', e)
      }
    },

    extractOrderTotal(res) {
      if (!res || !res.data) return 0
      if (res.data.code !== 200 || !res.data.data) return 0
      return Number(res.data.data.total || 0)
    },

    goQuickAction() {
      uni.showToast({
        title: '收付款功能待接入',
        icon: 'none'
      })
    },

    openWallet() {
      uni.navigateTo({ url: '/pages/wallet/index' })
    },

    handleMenuClick(item) {
      if (item.path) {
        uni.navigateTo({ url: item.path })
        return
      }
      if (item.text === '设置资料') {
        uni.navigateTo({ url: '/pages/profile/edit' })
        return
      }
      uni.showToast({
        title: '功能开发中',
        icon: 'none'
      })
    },

    formatAmount(value) {
      const num = Number(value || 0)
      return Number.isNaN(num) ? '0.00' : num.toFixed(2)
    },

    shouldShowBadge(item) {
      return item.path === '/pages/order/photographer_orders' && this.photographerOrderBadge
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  padding: 18px 12px 120px;
  background: #f5f6f8;
  box-sizing: border-box;
}

.header {
  padding: 6px 4px 14px;
  text-align: center;
}

.page-title {
  font-size: 18px;
  color: #111827;
  font-weight: 700;
}

.hero-card {
  background: linear-gradient(135deg, #2db468 0%, #2ebd72 100%);
  border-radius: 14px;
  padding: 16px 16px 18px;
  margin-bottom: 12px;
  box-shadow: 0 10px 30px rgba(46, 189, 114, 0.2);
}

.hero-user {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
}

.hero-avatar {
  width: 42px;
  height: 42px;
  border-radius: 21px;
  margin-right: 10px;
  border: 2px solid rgba(255, 255, 255, 0.38);
}

.hero-avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.18);
}

.hero-avatar__text {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
}

.hero-copy {
  display: flex;
  flex-direction: column;
}

.hero-name {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
}

.hero-id {
  margin-top: 2px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 11px;
}

.hero-actions {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 12px 8px;
  display: flex;
  align-items: center;
}

.hero-action {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.hero-action__title {
  margin-top: 8px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}

.hero-action__value {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.82);
  font-size: 12px;
}

.hero-divider {
  width: 1px;
  align-self: stretch;
  background: rgba(255, 255, 255, 0.18);
}

.section-card {
  background: #fff;
  border-radius: 14px;
  padding: 14px 10px 8px;
  margin-bottom: 12px;
  box-shadow: 0 6px 20px rgba(15, 23, 42, 0.05);
}

.section-title {
  padding: 0 4px 12px;
  font-size: 13px;
  color: #6b7280;
  font-weight: 600;
}

.section-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px 6px;
}

.service-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 82px;
}

.service-icon-wrap {
  position: relative;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.service-badge {
  position: absolute;
  top: 1px;
  right: 1px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ff2442;
  box-shadow: 0 0 0 2px #ffffff;
}

.service-text {
  margin-top: 8px;
  font-size: 12px;
  color: #1f2937;
  text-align: center;
}

.service-sub {
  margin-top: 3px;
  font-size: 10px;
  color: #9ca3af;
  text-align: center;
}
</style>
