<template>
  <view class="tab-shell">
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: current === 'home' }" @click="switchTab('/pages/home/home')">
        <view class="tab-icon home-icon">
          <view class="home-roof"></view>
          <view class="home-body"></view>
        </view>
        <text class="tab-text">首页</text>
      </view>

      <view class="tab-item tab-item--center" :class="{ active: current === 'message' }" @click="switchTab('/pages/message/message')">
        <view class="publish-anchor">
          <view class="publish-btn" @click.stop="goPublish">
            <text class="publish-plus">+</text>
          </view>
        </view>
        <view class="tab-icon msg-icon">
          <view class="msg-box"></view>
          <view class="msg-tail"></view>
        </view>
        <text class="tab-text">消息</text>
      </view>

      <view class="tab-item" :class="{ active: current === 'profile' }" @click="switchTab('/pages/profile/profile')">
        <view class="tab-icon user-icon">
          <view class="user-head"></view>
          <view class="user-body"></view>
        </view>
        <text class="tab-text">我的</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'RedTabBar',
  props: {
    current: {
      type: String,
      default: 'home'
    }
  },
  methods: {
    switchTab(url) {
      const map = {
        home: '/pages/home/home',
        message: '/pages/message/message',
        profile: '/pages/profile/profile'
      }
      if (map[this.current] === url) return
      uni.switchTab({ url })
    },
    goPublish() {
      uni.navigateTo({ url: '/pages/post/create' })
    }
  }
}
</script>

<style>
.tab-shell {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 30;
  padding: 0 18px calc(env(safe-area-inset-bottom) + 10px);
  pointer-events: none;
}

.tab-bar {
  height: 72px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 -4px 24px rgba(15, 23, 42, 0.08);
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding: 12px 18px 10px;
  position: relative;
  pointer-events: auto;
}

.tab-item {
  width: 78px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
}

.tab-item--center {
  position: relative;
  padding-top: 18px;
}

.tab-icon {
  position: relative;
  width: 24px;
  height: 24px;
  color: #9ca3af;
}

.tab-text {
  margin-top: 5px;
  font-size: 11px;
  color: #9ca3af;
}

.tab-item.active .tab-text {
  color: #111827;
  font-weight: 700;
}

.tab-item.active .tab-icon,
.tab-item.active .tab-icon view {
  border-color: #111827 !important;
  background: #111827 !important;
}

.publish-anchor {
  position: absolute;
  left: 50%;
  top: 2px;
  transform: translateX(-50%);
}

.publish-btn {
  width: 54px;
  height: 27px;
  border-radius: 13.5px;
  background: linear-gradient(90deg, #ff4d67 0%, #ff2442 100%);
  box-shadow: 0 12px 24px rgba(255, 36, 66, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
}

.publish-plus {
  color: #fff;
  font-size: 24px;
  line-height: 24px;
  font-weight: 700;
  margin-top: -1px;
}

.tab-item--center .tab-icon {
  margin-top: 12px;
}

.tab-item--center .tab-text {
  margin-top: 7px;
}

.home-roof {
  position: absolute;
  left: 4px;
  top: 3px;
  width: 16px;
  height: 16px;
  border-left: 2px solid #9ca3af;
  border-top: 2px solid #9ca3af;
  transform: rotate(45deg);
  background: transparent !important;
}

.home-body {
  position: absolute;
  left: 5px;
  bottom: 2px;
  width: 14px;
  height: 11px;
  border: 2px solid #9ca3af;
  border-top: none;
  border-radius: 0 0 4px 4px;
  background: transparent !important;
}

.msg-box {
  position: absolute;
  left: 2px;
  top: 3px;
  width: 20px;
  height: 16px;
  border: 2px solid #9ca3af;
  border-radius: 8px;
  background: transparent !important;
}

.msg-tail {
  position: absolute;
  left: 8px;
  bottom: 2px;
  width: 8px;
  height: 8px;
  border-left: 2px solid #9ca3af;
  border-bottom: 2px solid #9ca3af;
  transform: skewX(-18deg);
  background: transparent !important;
}

.user-head {
  position: absolute;
  left: 7px;
  top: 2px;
  width: 10px;
  height: 10px;
  border: 2px solid #9ca3af;
  border-radius: 50%;
  background: transparent !important;
}

.user-body {
  position: absolute;
  left: 4px;
  bottom: 3px;
  width: 16px;
  height: 10px;
  border: 2px solid #9ca3af;
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
  border-bottom: none;
  background: transparent !important;
}
</style>
