<template>
  <view class="container">
    <swiper
      class="image-swiper"
      :indicator-dots="true"
      :autoplay="false"
      :circular="true"
    >
      <swiper-item v-for="image in sortedImages" :key="image.orderNum">
        <image class="post-image" :src="image.storagePath" mode="aspectFit"></image>
      </swiper-item>
    </swiper>

    <view class="author-info" @click="goToPublisherPosts">
      <image class="author-avatar" :src="postDetail.userWxAvatar || '/static/logo.png'" mode="aspectFill"></image>
      <text class="author-nickname">{{ postDetail.userWxNickname || '匿名用户' }}</text>
    </view>

    <view class="card">
      <view class="post-title">{{ postDetail.title }}</view>
      <view class="post-description">{{ postDetail.description }}</view>

      <view class="post-tags" v-if="postDetail.tags">
        <text class="tag-text">{{ postDetail.tags }}</text>
      </view>

      <view class="post-location" v-if="postDetail.location">
        <text class="location-text">拍摄地点：{{ postDetail.location }}</text>
      </view>

      <view class="post-actions">
        <view class="action-box" @click="toggleLike">
          <text class="action-title">{{ postDetail.likedByCurrentUser ? '已点赞' : '点赞' }}</text>
          <text class="action-value">{{ postDetail.likeCount || 0 }}</text>
        </view>
        <view class="action-box" @click="focusCommentInput">
          <text class="action-title">评论</text>
          <text class="action-value">{{ postDetail.commentCount || 0 }}</text>
        </view>
      </view>
    </view>

    <view class="package-link-area" v-if="postDetail.packageId" @click="goToPackageDetail">
      <text class="package-link-text">查看关联套餐</text>
      <text class="package-link-arrow">></text>
    </view>

    <view class="chat-link-area" @click="startOnlineChat">
      <text class="chat-link-text">在线沟通</text>
      <text class="chat-link-arrow">></text>
    </view>

    <view class="card comment-editor">
      <view class="editor-title">写评论</view>
      <textarea
        class="comment-input"
        v-model="commentContent"
        maxlength="500"
        placeholder="说点什么吧，最多 500 字"
        :focus="commentInputFocus"
        @blur="commentInputFocus = false"
      />
      <view class="editor-actions">
        <text class="editor-count">{{ commentContent.length }}/500</text>
        <button class="submit-btn" @click="submitComment" :disabled="submittingComment">
          {{ submittingComment ? '提交中...' : '发表评论' }}
        </button>
      </view>
    </view>

    <view class="card">
      <view class="comments-title">评论 ({{ comments.length }})</view>
      <view v-if="comments.length">
        <view class="comment-item" v-for="comment in comments" :key="comment.id">
          <view class="comment-header">
            <image class="comment-avatar" :src="comment.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
            <view class="comment-user-info">
              <text class="comment-username">{{ comment.userNickname || '匿名用户' }}</text>
              <text class="comment-time">{{ formatTime(comment.createTime) }}</text>
            </view>
          </view>
          <view class="comment-content">{{ comment.content }}</view>
        </view>
      </view>
      <view class="no-comments" v-else>
        <text>暂无评论</text>
      </view>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      postId: null,
      postDetail: {
        userId: null,
        title: '',
        userWxNickname: '',
        packageId: null,
        userWxAvatar: '',
        description: '',
        tags: '',
        location: '',
        likeCount: 0,
        commentCount: 0,
        likedByCurrentUser: false,
        imageInfoList: []
      },
      comments: [],
      commentContent: '',
      commentInputFocus: false,
      submittingComment: false
    }
  },
  computed: {
    sortedImages() {
      return [...(this.postDetail.imageInfoList || [])].sort((a, b) => (a.orderNum || 0) - (b.orderNum || 0))
    }
  },
  onLoad(options) {
    this.postId = options.id
    if (this.postId) {
      this.loadPostDetail()
      this.loadComments()
    }
  },
  methods: {
    async loadPostDetail() {
      uni.showLoading({ title: '加载中...' })
      try {
        const res = await request({
          url: `/client/post/detail/${this.postId}`,
          method: 'GET'
        })
        if (res.data.code === 200 && res.data.data) {
          this.postDetail = {
            ...this.postDetail,
            ...res.data.data
          }
        } else {
          uni.showToast({ title: res.data.message || '获取帖子详情失败', icon: 'none' })
        }
      } catch (error) {
        console.error('获取帖子详情失败:', error)
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },

    async loadComments() {
      try {
        const res = await request({
          url: `/client/post/${this.postId}/comments`,
          method: 'GET'
        })
        if (res.data.code === 200) {
          this.comments = res.data.data || []
        } else {
          uni.showToast({ title: res.data.message || '获取评论失败', icon: 'none' })
        }
      } catch (error) {
        console.error('获取评论失败:', error)
        uni.showToast({ title: '评论加载失败', icon: 'none' })
      }
    },

    async toggleLike() {
      const originalLiked = !!this.postDetail.likedByCurrentUser
      const originalCount = this.postDetail.likeCount || 0
      this.postDetail.likedByCurrentUser = !originalLiked
      this.postDetail.likeCount = originalLiked ? Math.max(0, originalCount - 1) : originalCount + 1

      try {
        const res = await request({
          url: `/client/post/${this.postId}/like`,
          method: originalLiked ? 'DELETE' : 'POST'
        })
        if (res.data.code !== 200) {
          throw new Error(res.data.message || '操作失败')
        }
      } catch (error) {
        this.postDetail.likedByCurrentUser = originalLiked
        this.postDetail.likeCount = originalCount
        uni.showToast({ title: error.message || '操作失败', icon: 'none' })
      }
    },

    focusCommentInput() {
      this.commentInputFocus = true
    },

    async submitComment() {
      const content = (this.commentContent || '').trim()
      if (!content) {
        uni.showToast({ title: '评论内容不能为空', icon: 'none' })
        return
      }
      this.submittingComment = true
      try {
        const res = await request({
          url: `/client/post/${this.postId}/comments`,
          method: 'POST',
          data: { content }
        })
        if (res.data.code !== 200) {
          throw new Error(res.data.message || '评论失败')
        }
        this.commentContent = ''
        this.commentInputFocus = false
        this.postDetail.commentCount = (this.postDetail.commentCount || 0) + 1
        if (res.data.data) {
          this.comments = [res.data.data, ...this.comments]
        } else {
          await this.loadComments()
        }
        uni.showToast({ title: '评论成功', icon: 'success' })
      } catch (error) {
        uni.showToast({ title: error.message || '评论失败', icon: 'none' })
      } finally {
        this.submittingComment = false
      }
    },

    goToPackageDetail() {
      if (!this.postDetail.packageId) return
      uni.navigateTo({ url: `/pages/package/detail/detail?id=${this.postDetail.packageId}` })
    },

    goToPublisherPosts() {
      const uid = this.postDetail.userId
      if (!uid) {
        uni.showToast({ title: '缺少发布者ID', icon: 'none' })
        return
      }
      uni.navigateTo({ url: `/pages/post/publisher/list?userId=${uid}` })
    },

    async startOnlineChat() {
      const targetUserId = this.postDetail.userId
      if (!targetUserId) {
        uni.showToast({ title: '缺少发布者ID，无法沟通', icon: 'none' })
        return
      }
      try {
        const res = await request({
          url: '/client/conversation/create',
          method: 'POST',
          data: {
            targetUserId
          }
        })
        if (res?.data?.code !== 200 || !res?.data?.data) {
          throw new Error(res?.data?.message || '创建会话失败')
        }
        const convId = res.data.data
        const name = this.postDetail.userWxNickname || '会话对象'
        const avatar = this.postDetail.userWxAvatar || '/static/logo.png'
        uni.navigateTo({
          url: `/pages/conversation/chat?convId=${encodeURIComponent(convId)}&targetUserId=${encodeURIComponent(targetUserId)}&targetName=${encodeURIComponent(name)}&targetAvatar=${encodeURIComponent(avatar)}`
        })
      } catch (error) {
        console.error('创建会话失败:', error)
        uni.showToast({ title: error.message || '创建会话失败', icon: 'none' })
      }
    },

    formatTime(value) {
      if (!value) return ''
      return String(value).replace('T', ' ').slice(0, 16)
    }
  }
}
</script>

<style>
.container {
  padding: 10px;
  background: #f5f5f5;
  min-height: 100vh;
}

.card,
.author-info,
.package-link-area,
.chat-link-area {
  background: #fff;
  border-radius: 10px;
  padding: 12px;
  margin-bottom: 12px;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.06);
}

.image-swiper {
  width: 100%;
  height: 300px;
  margin-bottom: 12px;
  border-radius: 10px;
  overflow: hidden;
}

.post-image {
  width: 100%;
  height: 100%;
  background: #fff;
}

.author-info {
  display: flex;
  align-items: center;
}

.author-avatar,
.comment-avatar {
  border-radius: 50%;
  background: #e2e8f0;
}

.author-avatar {
  width: 40px;
  height: 40px;
  margin-right: 10px;
}

.author-nickname,
.post-title,
.comments-title,
.editor-title,
.comment-username {
  color: #0f172a;
}

.author-nickname {
  font-size: 16px;
  font-weight: 600;
}

.post-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
}

.post-description,
.comment-content,
.location-text,
.tag-text,
.comment-time {
  color: #475569;
}

.post-description {
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 10px;
}

.post-tags,
.post-location {
  margin-bottom: 10px;
}

.tag-text {
  font-size: 12px;
  padding: 4px 8px;
  background: #eff6ff;
  border-radius: 999px;
}

.post-actions {
  display: flex;
}

.action-box {
  flex: 1;
  padding: 10px 0;
  text-align: center;
  border-radius: 8px;
  background: #f8fafc;
}

.action-box + .action-box {
  margin-left: 10px;
}

.action-title {
  display: block;
  font-size: 13px;
  color: #0f172a;
  margin-bottom: 4px;
}

.action-value {
  font-size: 16px;
  color: #2563eb;
  font-weight: 700;
}

.package-link-area,
.chat-link-area {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid #dbeafe;
}

.package-link-text,
.chat-link-text,
.package-link-arrow,
.chat-link-arrow {
  color: #2563eb;
  font-size: 14px;
}

.comment-editor {
  margin-bottom: 12px;
}

.editor-title,
.comments-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 10px;
}

.comment-input {
  width: 100%;
  min-height: 92px;
  background: #f8fafc;
  border-radius: 8px;
  padding: 10px;
  font-size: 14px;
  box-sizing: border-box;
}

.editor-actions {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.editor-count {
  font-size: 12px;
  color: #94a3b8;
}

.submit-btn {
  margin: 0;
  height: 36px;
  line-height: 36px;
  padding: 0 16px;
  background: #2563eb;
  color: #fff;
  border: none;
  border-radius: 18px;
  font-size: 13px;
}

.comment-item {
  padding: 10px 0;
  border-bottom: 1px solid #eef2f7;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  margin-right: 8px;
}

.comment-user-info {
  display: flex;
  flex-direction: column;
}

.comment-username {
  font-size: 13px;
  font-weight: 600;
}

.comment-time {
  font-size: 11px;
  margin-top: 2px;
}

.comment-content {
  font-size: 14px;
  line-height: 1.5;
}

.no-comments {
  padding: 18px 0;
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
}
</style>
