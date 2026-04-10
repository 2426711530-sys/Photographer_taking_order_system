<template>
  <view class="container">
    <view class="header">
      <text>我的帖子</text>
    </view>

    <view v-if="posts.length === 0 && !loading" class="empty">
      <text>暂无发布帖子</text>
    </view>

    <view v-for="item in posts" :key="item.id" class="post-card" @click="goPostDetail(item.id)">
      <image class="cover" :src="item.coverImage" mode="aspectFill"></image>
      <view class="content">
        <text class="title">{{ item.title }}</text>
        <view class="status-tag" :class="getStatusClass(item.status)">
          {{ getStatusText(item.status) }}
        </view>
        <view class="meta">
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
      posts: [],
      pageNum: 1,
      pageSize: 10,
      hasMore: true,
      loading: false
    }
  },
  onLoad() {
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
          url: '/client/user/my-posts',
          method: 'GET',
          data: { pageNum: this.pageNum, pageSize: this.pageSize }
        })
        if (res.statusCode === 200 && res.data) {
          const dataLayer = res.data.data || res.data
          const list = dataLayer.records || dataLayer.list || dataLayer.items || []
          const total = dataLayer.total || 0
          
          if (reset) {
            this.posts = list
          } else {
            this.posts = [...this.posts, ...list]
          }
          
          // 判断是否还有更多
          const accumulated = this.posts.length
          const hasMoreByTotal = total ? accumulated < total : true
          const hasMoreByPageSize = Array.isArray(list) && list.length === this.pageSize
          this.hasMore = hasMoreByTotal && hasMoreByPageSize
        } else {
          uni.showToast({ title: '获取帖子失败', icon: 'none' })
        }
      } catch (e) {
        console.error('获取帖子失败:', e)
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
    },
    // 假设 status: 0-草稿/未提交, 1-审核中, 2-已发布, 3-审核失败
    getStatusText(status) {
      const map = {
        0: '草稿',
        1: '待审核',
        2: '审核通过',
        3: '审核失败'
      }
      return map[status] || '未知状态'
    },
    getStatusClass(status) {
      const map = {
        0: 'status-draft',
        1: 'status-pending',
        2: 'status-published',
        3: 'status-rejected'
      }
      return map[status] || ''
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
  position: relative;
}
.title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}
.status-tag {
  display: inline-block;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  align-self: flex-start;
  margin-bottom: 5px;
}
.status-draft {
  background-color: #e0e0e0;
  color: #666;
}
.status-pending {
  background-color: #fff7cc;
  color: #b8860b;
}
.status-published {
  background-color: #e6fffa;
  color: #38a169;
}
.status-rejected {
  background-color: #ffe6e6;
  color: #e53e3e;
}

.meta {
  margin-top: auto;
  display: flex;
  align-items: center;
}
.time {
  font-size: 12px;
  color: #999;
}
.stats {
  margin-top: 4px;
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

