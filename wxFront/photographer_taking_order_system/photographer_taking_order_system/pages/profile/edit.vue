<template>
  <view class="page">
    <view class="hero-card">
      <text class="hero-title">设置资料</text>
      <text class="hero-sub">编辑头像和昵称，聊天页与消息列表会同步更新。</text>
    </view>

    <view class="panel">
      <view class="avatar-row" @click="chooseAvatar">
        <view class="field-copy">
          <text class="field-label">头像</text>
          <text class="field-tip">点击更换头像</text>
        </view>
        <image
          v-if="form.wxAvatar && !avatarLoadFailed"
          class="avatar"
          :src="form.wxAvatar"
          mode="aspectFill"
          @error="avatarLoadFailed = true"
        />
        <view v-else class="avatar avatar--fallback">
          <text class="avatar__text">{{ initial }}</text>
        </view>
      </view>

      <view class="divider"></view>

      <view class="field-block">
        <text class="field-label">昵称</text>
        <input
          class="nickname-input"
          v-model.trim="form.wxNickName"
          maxlength="20"
          placeholder="请输入昵称"
          placeholder-class="nickname-placeholder"
        />
        <text class="field-count">{{ form.wxNickName.length }}/20</text>
      </view>
    </view>

    <view class="tips-card">
      <text class="tips-title">资料同步说明</text>
      <text class="tips-text">保存后会同步个人中心、聊天页自己的头像，以及消息页中的会话展示。</text>
    </view>

    <view class="footer">
      <button class="save-btn" :disabled="saving" @click="submit">
        {{ saving ? '保存中...' : '保存资料' }}
      </button>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'
import { getCurrentEnvConfig } from '@/utils/env.js'

export default {
  data() {
    return {
      form: {
        wxNickName: '',
        wxAvatar: ''
      },
      saving: false,
      avatarLoadFailed: false
    }
  },
  computed: {
    initial() {
      const nickname = (this.form.wxNickName || '').trim()
      return nickname ? nickname.slice(0, 1).toUpperCase() : 'U'
    }
  },
  onLoad() {
    this.restoreLocalProfile()
    this.fetchProfile()
  },
  onUnload() {
    if (this._navigateTimer) {
      clearTimeout(this._navigateTimer)
      this._navigateTimer = null
    }
  },
  methods: {
    restoreLocalProfile() {
      try {
        const raw = uni.getStorageSync('userInfo')
        if (!raw) return
        const userInfo = JSON.parse(raw)
        this.form.wxNickName = userInfo.nickName || userInfo.wxNickName || userInfo.wxNickname || ''
        this.form.wxAvatar = userInfo.avatarUrl || userInfo.wxAvatar || ''
        this.avatarLoadFailed = false
      } catch (e) {
        console.error('restore local profile failed', e)
      }
    },
    async fetchProfile() {
      try {
        const res = await request({
          url: '/client/user/profile',
          method: 'GET'
        })
        const data = res?.data?.data
        if (!data) return
        this.form.wxNickName = data.wxNickName || this.form.wxNickName
        this.form.wxAvatar = data.wxAvatar || this.form.wxAvatar
        this.avatarLoadFailed = false
      } catch (e) {
        console.error('fetch profile failed', e)
      }
    },
    chooseAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const filePath = res.tempFilePaths?.[0]
          if (filePath) this.uploadAvatar(filePath)
        }
      })
    },
    uploadAvatar(filePath) {
      const config = getCurrentEnvConfig()
      const token = uni.getStorageSync('token') || ''
      uni.showLoading({ title: '上传头像中...' })
      uni.uploadFile({
        url: config.baseUrl + '/upload/',
        filePath,
        name: 'fill',
        formData: { folder: 'avatar' },
        header: {
          Authorization: token.startsWith('Bearer ') ? token : 'Bearer ' + token,
          ...(config.baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
        },
        success: (res) => {
          uni.hideLoading()
          try {
            const data = JSON.parse(res.data)
            if (data.code === 200 && data.data?.url) {
              this.form.wxAvatar = data.data.url
              this.avatarLoadFailed = false
              return
            }
          } catch (e) {
            console.error('parse avatar upload failed', e)
          }
          uni.showToast({ title: '头像上传失败', icon: 'none' })
        },
        fail: (err) => {
          uni.hideLoading()
          console.error('upload avatar failed', err)
          uni.showToast({ title: '头像上传失败', icon: 'none' })
        }
      })
    },
    async submit() {
      const nickname = (this.form.wxNickName || '').trim()
      if (!nickname) {
        uni.showToast({ title: '请输入昵称', icon: 'none' })
        return
      }
      this.saving = true
      try {
        const res = await request({
          url: '/client/user/profile',
          method: 'POST',
          data: {
            wxNickName: nickname,
            wxAvatar: this.form.wxAvatar || ''
          }
        })
        if (res?.data?.code !== 200) {
          throw new Error(res?.data?.msg || res?.data?.message || '保存失败')
        }
        this.syncLocalStorage()
        uni.$emit('user-profile-updated', {
          wxNickName: nickname,
          wxAvatar: this.form.wxAvatar || ''
        })
        uni.showToast({ title: '保存成功', icon: 'success' })
        this._navigateTimer = setTimeout(() => {
          uni.navigateBack({ delta: 1 })
        }, 500)
      } catch (e) {
        console.error('save profile failed', e)
        uni.showToast({ title: e.message || '保存失败', icon: 'none' })
      } finally {
        this.saving = false
      }
    },
    syncLocalStorage() {
      try {
        const raw = uni.getStorageSync('userInfo')
        const userInfo = raw ? JSON.parse(raw) : {}
        userInfo.nickName = this.form.wxNickName
        userInfo.wxNickName = this.form.wxNickName
        userInfo.wxNickname = this.form.wxNickName
        userInfo.avatarUrl = this.form.wxAvatar || ''
        userInfo.wxAvatar = this.form.wxAvatar || ''
        uni.setStorageSync('userInfo', JSON.stringify(userInfo))
      } catch (e) {
        console.error('sync local storage failed', e)
      }
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  padding: 24rpx 24rpx 160rpx;
  box-sizing: border-box;
  background:
    radial-gradient(circle at top right, rgba(34, 197, 94, 0.18), transparent 34%),
    linear-gradient(180deg, #f9fbfd 0%, #f1f5f9 100%);
}
.hero-card {
  padding: 32rpx 10rpx 24rpx;
}
.hero-title {
  display: block;
  font-size: 42rpx;
  font-weight: 700;
  color: #111827;
}
.hero-sub {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #6b7280;
}
.panel {
  padding: 12rpx 28rpx;
  border-radius: 32rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 18rpx 50rpx rgba(15, 23, 42, 0.08);
}
.avatar-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 26rpx 0;
}
.field-copy {
  display: flex;
  flex-direction: column;
}
.field-label {
  font-size: 28rpx;
  font-weight: 600;
  color: #0f172a;
}
.field-tip {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #94a3b8;
}
.avatar {
  width: 110rpx;
  height: 110rpx;
  border-radius: 32rpx;
  background: #e2e8f0;
}
.avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
}
.avatar__text {
  color: #fff;
  font-size: 40rpx;
  font-weight: 700;
}
.divider {
  height: 1rpx;
  background: #eef2f7;
}
.field-block {
  padding: 26rpx 0 30rpx;
}
.nickname-input {
  height: 88rpx;
  margin-top: 18rpx;
  padding: 0 24rpx;
  border-radius: 24rpx;
  background: #f8fafc;
  font-size: 28rpx;
  color: #111827;
}
.nickname-placeholder {
  color: #94a3b8;
}
.field-count {
  display: block;
  margin-top: 12rpx;
  text-align: right;
  font-size: 22rpx;
  color: #94a3b8;
}
.tips-card {
  margin-top: 24rpx;
  padding: 24rpx 26rpx;
  border-radius: 28rpx;
  background: rgba(240, 253, 244, 0.92);
  border: 1rpx solid rgba(34, 197, 94, 0.12);
}
.tips-title {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: #166534;
}
.tips-text {
  display: block;
  margin-top: 10rpx;
  font-size: 23rpx;
  line-height: 1.7;
  color: #4b5563;
}
.footer {
  position: fixed;
  left: 24rpx;
  right: 24rpx;
  bottom: 34rpx;
}
.save-btn {
  height: 92rpx;
  line-height: 92rpx;
  border-radius: 28rpx;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
  box-shadow: 0 18rpx 40rpx rgba(34, 197, 94, 0.24);
}
.save-btn[disabled] {
  opacity: 0.7;
}
</style>
