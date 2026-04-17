<template>
  <view class="page">
    <view class="top-shell">
      <view class="topbar">
        <view class="brand-area">
          <image class="brand-avatar" src="/static/logo.png" mode="aspectFill"></image>
          <view class="brand-copy">
            <text class="brand-title">发现</text>
            <text class="brand-subtitle">{{ displayLocation }}</text>
          </view>
        </view>
        <view class="top-actions">
          <view class="ghost-btn" @click="refreshPostList">刷新</view>
        </view>
      </view>

      <view class="location-panel">
        <view class="location-head">
          <text class="location-title">试运营位置</text>
          <view class="location-cta" @click="getLocation">定位到附近景点</view>
        </view>
        <scroll-view class="location-tabs" scroll-x enable-flex show-scrollbar="false">
          <view
            v-for="location in locationOptions"
            :key="location.id"
            class="location-tab"
            :class="{ active: selectedOperationLocationId === location.id }"
            @click="selectOperationLocation(location.id)"
          >
            {{ location.name }}
          </view>
        </scroll-view>
      </view>

      <view class="search-row">
        <view class="search-box">
          <text class="search-icon">搜</text>
          <input
            class="search-input"
            v-model="searchKeyword"
            placeholder="搜索帖子标题或作者"
            confirm-type="search"
            @confirm="handleSearch"
          />
        </view>
      </view>
    </view>

    <scroll-view class="feed-scroll" scroll-y @scrolltolower="onScrollToLower">
      <view class="feed-grid">
        <view class="feed-column">
          <view
            v-for="post in leftColumnPosts"
            :key="post.id"
            class="feed-card"
            @click="goToPostDetail(post.id)"
          >
            <view class="cover-wrap">
              <image
                v-if="post.coverImage"
                class="cover-image"
                :src="post.coverImage"
                mode="widthFix"
              ></image>
              <view v-else class="cover-placeholder">
                <text>{{ post.content.slice(0, 14) || '摄影灵感' }}</text>
              </view>
            </view>

            <view class="card-body">
              <text class="card-title">{{ post.content }}</text>

              <view class="card-meta">
                <view class="author-row">
                  <image class="author-avatar" :src="post.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
                  <text class="author-name">{{ post.username }}</text>
                </view>

                <view
                  class="like-pill"
                  :class="{ liked: post.likedByCurrentUser }"
                  @click.stop="toggleLike(post)"
                >
                  <text class="like-icon">{{ post.likedByCurrentUser ? '已赞' : '点赞' }}</text>
                  <text class="like-count">{{ post.likeCount || 0 }}</text>
                </view>
              </view>

              <view class="card-foot">
                <text class="foot-time">{{ formatTime(post.time) }}</text>
                <text class="foot-comment">评论 {{ post.commentCount || 0 }}</text>
              </view>
            </view>
          </view>
        </view>

        <view class="feed-column">
          <view
            v-for="post in rightColumnPosts"
            :key="post.id"
            class="feed-card"
            @click="goToPostDetail(post.id)"
          >
            <view class="cover-wrap">
              <image
                v-if="post.coverImage"
                class="cover-image"
                :src="post.coverImage"
                mode="widthFix"
              ></image>
              <view v-else class="cover-placeholder">
                <text>{{ post.content.slice(0, 14) || '摄影灵感' }}</text>
              </view>
            </view>

            <view class="card-body">
              <text class="card-title">{{ post.content }}</text>

              <view class="card-meta">
                <view class="author-row">
                  <image class="author-avatar" :src="post.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
                  <text class="author-name">{{ post.username }}</text>
                </view>

                <view
                  class="like-pill"
                  :class="{ liked: post.likedByCurrentUser }"
                  @click.stop="toggleLike(post)"
                >
                  <text class="like-icon">{{ post.likedByCurrentUser ? '已赞' : '点赞' }}</text>
                  <text class="like-count">{{ post.likeCount || 0 }}</text>
                </view>
              </view>

              <view class="card-foot">
                <text class="foot-time">{{ formatTime(post.time) }}</text>
                <text class="foot-comment">评论 {{ post.commentCount || 0 }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="loading-block">
        <text v-if="loading">{{ loadingText }}</text>
        <text v-else-if="noMoreData">已经到底了</text>
      </view>
    </scroll-view>

    <RedTabBar current="home" />
  </view>
</template>

<script>
import { request } from '@/utils/request.js'
import RedTabBar from '@/components/RedTabBar.vue'

export default {
  components: {
    RedTabBar
  },
  data() {
    return {
      searchKeyword: '',
      locationOptions: [{ id: 0, name: '全部' }],
      selectedOperationLocationId: 0,
      postList: [],
      pageNum: 1,
      pageSize: 10,
      totalPages: 0,
      loading: false,
      loadingText: '加载中...',
      noMoreData: false
    }
  },
  computed: {
    displayLocation() {
      const current = this.locationOptions.find(item => item.id === this.selectedOperationLocationId)
      return current ? current.name : '全部'
    },
    displayedPosts() {
      let list = this.postList
      const keyword = this.searchKeyword.trim()
      if (keyword) {
        list = list.filter(post =>
          (post.content || '').includes(keyword) ||
          (post.username || '').includes(keyword)
        )
      }
      return list
    },
    leftColumnPosts() {
      return this.displayedPosts.filter((_, index) => index % 2 === 0)
    },
    rightColumnPosts() {
      return this.displayedPosts.filter((_, index) => index % 2 === 1)
    }
  },
  async mounted() {
    await this.loadLocationOptions()
    await this.loadPostList(true)
  },
  onShow() {
    try {
      uni.hideTabBar()
    } catch (_) {}
  },
  methods: {
    async loadLocationOptions() {
      try {
        const res = await request({
          url: '/client/location/options',
          method: 'GET'
        })
        if (res.data.code === 200 && Array.isArray(res.data.data)) {
          this.locationOptions = [{ id: 0, name: '全部' }].concat(
            res.data.data.map(item => ({
              id: item.id,
              name: item.name
            }))
          )
        }
      } catch (error) {
        console.error('加载运营位置失败:', error)
      }
    },

    async loadPostList(reset = false) {
      if (this.loading || (this.noMoreData && !reset)) return

      this.loading = true
      if (reset) {
        this.pageNum = 1
        this.totalPages = 0
        this.noMoreData = false
        this.postList = []
      }

      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.selectedOperationLocationId) {
          params.operationLocationId = this.selectedOperationLocationId
        }

        const res = await request({
          url: '/client/post/list',
          method: 'GET',
          data: params
        })

        if (res.data.code !== 200 || !res.data.data) {
          uni.showToast({ title: res.data.message || '获取帖子列表失败', icon: 'none' })
          return
        }

        const result = res.data.data
        this.totalPages = result.totalPages || 0
        const posts = (result.list || []).map(post => ({
          id: post.id,
          userAvatar: post.userAvatar,
          coverImage: post.coverImage,
          likeCount: post.likeCount || 0,
          commentCount: post.commentCount || 0,
          likedByCurrentUser: !!post.likedByCurrentUser,
          username: post.wxNickName || '匿名用户',
          time: post.createTime,
          content: post.title || '未命名帖子'
        }))

        this.postList = reset ? posts : this.postList.concat(posts)
        this.postList.sort((a, b) => new Date(b.time || 0).getTime() - new Date(a.time || 0).getTime())

        if (this.pageNum >= this.totalPages || posts.length === 0) {
          this.noMoreData = true
        } else {
          this.pageNum += 1
        }
      } catch (error) {
        console.error('获取帖子列表失败:', error)
        uni.showToast({ title: '网络请求失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },

    selectOperationLocation(locationId) {
      if (this.selectedOperationLocationId === locationId) return
      this.selectedOperationLocationId = locationId
      this.loadPostList(true)
    },

    async toggleLike(post) {
      const originalLiked = !!post.likedByCurrentUser
      const originalCount = post.likeCount || 0

      post.likedByCurrentUser = !originalLiked
      post.likeCount = originalLiked ? Math.max(0, originalCount - 1) : originalCount + 1

      try {
        const res = await request({
          url: `/client/post/${post.id}/like`,
          method: originalLiked ? 'DELETE' : 'POST'
        })
        if (res.data.code !== 200) {
          throw new Error(res.data.message || '操作失败')
        }
      } catch (error) {
        post.likedByCurrentUser = originalLiked
        post.likeCount = originalCount
        uni.showToast({
          title: error.message || '操作失败',
          icon: 'none'
        })
      }
    },

    refreshPostList() {
      uni.showLoading({ title: '刷新中...' })
      this.loadPostList(true).finally(() => {
        uni.hideLoading()
      })
    },

    onScrollToLower() {
      if (!this.noMoreData) {
        this.loadPostList()
      }
    },

    handleSearch() {},

    async getLocation() {
      uni.showLoading({ title: '定位中...' })
      uni.getLocation({
        type: 'wgs84',
        success: async res => {
          const locationData = {
            latitude: res.latitude,
            longitude: res.longitude,
            location: `${res.latitude.toFixed(4)}, ${res.longitude.toFixed(4)}`
          }
          try {
            await request({
              url: '/client/location/save',
              method: 'POST',
              data: locationData
            })
            const matchRes = await request({
              url: '/client/location/current-match',
              method: 'GET'
            })
            const match = matchRes.data.data
            if (matchRes.data.code === 200 && match && match.matched && match.locationId) {
              this.selectedOperationLocationId = match.locationId
              await this.loadPostList(true)
              uni.showToast({ title: `已切换到${match.locationName}`, icon: 'none' })
            } else {
              this.selectedOperationLocationId = 0
              await this.loadPostList(true)
              uni.showToast({ title: '当前位置未命中试运营景点', icon: 'none' })
            }
          } catch (error) {
            console.error('定位上传失败:', error)
            uni.showToast({ title: '位置更新失败', icon: 'none' })
          } finally {
            uni.hideLoading()
          }
        },
        fail: () => {
          uni.hideLoading()
          uni.showToast({ title: '获取定位失败', icon: 'none' })
        }
      })
    },

    goToPostDetail(id) {
      uni.navigateTo({
        url: `/pages/post/detail/detail?id=${id}`
      })
    },

    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      if (Number.isNaN(date.getTime())) return time
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${month}-${day}`
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f7f9fc 0%, #eef4ff 100%);
}

.top-shell {
  padding: 20px 16px 12px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.brand-area {
  display: flex;
  align-items: center;
}

.brand-avatar {
  width: 42px;
  height: 42px;
  border-radius: 21px;
  margin-right: 10px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
}

.brand-title {
  font-size: 18px;
  font-weight: 700;
  color: #172554;
}

.brand-subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: #64748b;
}

.ghost-btn {
  padding: 8px 14px;
  border-radius: 999px;
  background: #ffffff;
  color: #2563eb;
  font-size: 12px;
  box-shadow: 0 10px 20px rgba(37, 99, 235, 0.08);
}

.location-panel {
  padding: 14px;
  border-radius: 18px;
  background: #ffffff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.06);
  margin-bottom: 14px;
}

.location-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.location-title {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}

.location-cta {
  padding: 6px 10px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 12px;
}

.location-tabs {
  white-space: nowrap;
}

.location-tab {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 14px;
  margin-right: 10px;
  border-radius: 999px;
  background: #f8fafc;
  color: #475569;
  font-size: 13px;
}

.location-tab.active {
  background: #2563eb;
  color: #ffffff;
}

.search-row {
  margin-bottom: 8px;
}

.search-box {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.search-icon {
  margin-right: 8px;
  color: #94a3b8;
  font-size: 13px;
}

.search-input {
  flex: 1;
  font-size: 14px;
}

.feed-scroll {
  height: calc(100vh - 190px);
  padding: 0 16px 100px;
  box-sizing: border-box;
}

.feed-grid {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 14px;
}

.feed-column {
  width: calc(50% - 7px);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feed-card {
  overflow: hidden;
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 18px 36px rgba(15, 23, 42, 0.07);
  box-sizing: border-box;
}

.cover-wrap {
  background: #e2e8f0;
}

.cover-image {
  width: 100%;
  display: block;
}

.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 180px;
  color: #475569;
  font-size: 16px;
}

.card-body {
  padding: 14px;
}

.card-title {
  display: block;
  color: #0f172a;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
}

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
}

.author-row {
  display: flex;
  align-items: center;
  min-width: 0;
}

.author-avatar {
  width: 26px;
  height: 26px;
  border-radius: 13px;
  margin-right: 8px;
  flex-shrink: 0;
}

.author-name {
  color: #334155;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.like-pill {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 12px;
  flex-shrink: 0;
}

.like-pill.liked {
  background: #dbeafe;
}

.card-foot {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  color: #94a3b8;
  font-size: 12px;
}

.loading-block {
  text-align: center;
  padding: 20px 0 30px;
  color: #94a3b8;
  font-size: 12px;
}
</style>
