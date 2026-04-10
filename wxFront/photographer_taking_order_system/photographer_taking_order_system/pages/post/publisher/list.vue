<template>
  <view class="container">
    <view class="header">
      <text>发布者历史帖子</text>
    </view>

    <view v-if="posts.length === 0 && !loading" class="empty">
      <text>暂无历史帖子</text>
    </view>

    <view v-for="item in posts" :key="item.id" class="post-card" @click="goPostDetail(item.id)">
      <image class="cover" :src="item.coverImage" mode="aspectFill"></image>
      <view class="content">
        <text class="title">{{ item.title }}</text>
        <view class="meta">
          <image class="avatar" :src="item.userAvatar" mode="aspectFill"></image>
          <text class="nickname">{{ item.wxNickName }}</text>
          <text class="time">{{ formatDate(item.createTime) }}</text>
        </view>
        <view class="stats">
          <text>赞 {{ item.likeCount || 0 }}</text>
          <text>评 {{ item.commentCount || 0 }}</text>
        </view>
      </view>
    </view>

    <view v-if="loading" class="loading">加载中...</view>
    <view v-else-if="!hasMore && posts.length > 0" class="footer">没有更多了</view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js'

export default {
  data() {
    return {
      userId: null,
      posts: [],
      pageNum: 1,
      pageSize: 10,
      hasMore: true,
      loading: false
    }
  },
  onLoad(options) {
    this.userId = options.userId
    if (!this.userId) {
      uni.showToast({ title: '缺少发布者ID', icon: 'none' })
      return
    }
    this.fetchPosts(true)
  },
  onReachBottom() {
    if (this.hasMore && !this.loading) {
      this.pageNum += 1
      this.fetchPosts()
    }
  },
  onPullDownRefresh() {
    this.fetchPosts(true).finally(() => {
      uni.stopPullDownRefresh()
    })
  },
  methods: {
    async fetchPosts(reset = false) {
      if (reset) {
        this.pageNum = 1
        this.hasMore = true
        this.posts = []
      }
      if (!this.hasMore) return
      this.loading = true
      try {
        const res = await request({
          url: `/client/post/publisher/${this.userId}/posts`,
          method: 'GET',
          data: { pageNum: this.pageNum, pageSize: this.pageSize }
        })
        if (res.statusCode === 200 && res.data) {
          const dataLayer = res.data.data || res.data
          const list = dataLayer.records || dataLayer.list || dataLayer.items || []
          const total = dataLayer.total || 0
          this.posts = [...this.posts, ...list]
          // 简单判断更多：如果当前累计条数 < 总数 或者返回条数等于 pageSize
          const accumulated = this.posts.length
          const hasMoreByTotal = total ? accumulated < total : true
          const hasMoreByPageSize = Array.isArray(list) && list.length === this.pageSize
          this.hasMore = hasMoreByTotal && hasMoreByPageSize
        } else {
          uni.showToast({ title: '获取历史帖子失败', icon: 'none' })
        }
      } catch (e) {
        console.error('获取发布者帖子失败:', e)
        uni.showToast({ title: '网络错误', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    goPostDetail(id) {
      if (!id) return
      uni.navigateTo({ url: `/pages/post/detail/detail?id=${id}` })
    },
    formatDate(val) {
      if (!val) return ''
      try {
        const d = typeof val === 'string' ? new Date(val) : val
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        return `${y}-${m}-${day}`
      } catch (e) {
        return ''
      }
    }
  }
}
</script>

<style>
.container {
  padding: 10px;
  background-color: #f5f5f5;
  min-height: 100vh;
}
.header {
  padding: 10px;
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
  font-weight: bold;
  text-align: center;
}
.empty {
  padding: 20px;
  text-align: center;
  color: #999;
}
.post-card {
  display: flex;
  padding: 10px;
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
}
.cover {
  width: 110px;
  height: 80px;
  border-radius: 6px;
  margin-right: 10px;
  background-color: #eee;
}
.content {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}
.meta {
  margin-top: 6px;
  display: flex;
  align-items: center;
}
.avatar {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  margin-right: 6px;
}
.nickname {
  font-size: 12px;
  color: #666;
  margin-right: 8px;
}
.time {
  font-size: 12px;
  color: #999;
}
.stats {
  margin-top: 8px;
  font-size: 12px;
  color: #666;
  display: flex;
  gap: 10px;
}
.loading, .footer {
  padding: 12px;
  text-align: center;
  color: #999;
}
</style>