<template>
	<view class="container">
		<!-- 帖子图片内容展示区域 -->
		<swiper 
			class="image-swiper" 
			:indicator-dots="true" 
			:autoplay="false" 
			:circular="true"
			@change="onSwiperChange">
			<swiper-item v-for="image in sortedImages" :key="image.id">
				<image 
					class="post-image" 
					:src="image.storagePath" 
					mode="aspectFit" 
					@load="onImageLoad"
					@error="onImageError">
				</image>
			</swiper-item>
		</swiper>
		
        <!-- 作者信息展示区域 -->
        <view class="author-info" @click="goToPublisherPosts">
            <image class="author-avatar" :src="postDetail.userWxAvatar" mode="aspectFill"></image>
            <text class="author-nickname">{{ postDetail.userWxNickname }}</text>
        </view>
		
		<!-- 帖子标题 -->
		<view class="post-title">
			<text>{{ postDetail.title }}</text>
		</view>
		
		<!-- 帖子描述 -->
		<view class="post-description">
			<text>{{ postDetail.description }}</text>
		</view>
		
		<!-- 标签 -->
		<view class="post-tags" v-if="postDetail.tags">
			<text class="tag-text">{{ postDetail.tags }}</text>
		</view>
		
		<!-- 拍摄地点 -->
		<view class="post-location" v-if="postDetail.location">
			<text class="location-text">📍 {{ postDetail.location }}</text>
		</view>
		
		<!-- 点赞数和评论数 -->
		<view class="post-stats">
			<view class="stat-item">
				<text class="stat-label">点赞:</text>
				<text class="stat-value">{{ postDetail.likeCount }}</text>
			</view>
			<view class="stat-item">
				<text class="stat-label">评论:</text>
				<text class="stat-value">{{ postDetail.commentCount }}</text>
			</view>
		</view>
		
        <!-- 查看套餐链接 -->
        <view class="package-link-area" v-if="postDetail.packageId && postDetail.packageId !== 0" @click="goToPackageDetail">
            <text class="package-link-text">查看套餐 (ID: {{ postDetail.packageId }})</text>
            <text class="package-link-arrow">></text>
        </view>

        <!-- 线上沟通按钮 -->
        <view class="chat-link-area" @click="startOnlineChat">
            <text class="chat-link-text">线上沟通</text>
            <text class="chat-link-arrow">></text>
        </view>
		
		
		<!-- 评论列表 -->
		<view class="comments-section" v-if="comments && comments.length > 0">
			<view class="comments-title">
				<text>评论 ({{ comments.length }})</text>
			</view>
			<view class="comment-item" v-for="(comment, index) in comments" :key="index">
				<view class="comment-header">
					<image class="comment-avatar" :src="comment.userAvatar" mode="aspectFill"></image>
					<view class="comment-user-info">
						<text class="comment-username">{{ comment.username }}</text>
						<text class="comment-time">{{ comment.time }}</text>
					</view>
				</view>
				<view class="comment-content">
					<text>{{ comment.content }}</text>
				</view>
			</view>
		</view>
		
		<!-- 暂无评论 -->
		<view class="no-comments" v-else>
			<text>暂无评论</text>
		</view>
	</view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
	data() {
		return {
			postId: null,
			postDetail: {
				title: '',
				userWxNickname: '',
				userWxAvatar: '',
				description: '',
				tags: '',
				location: '',
				likeCount: 0,
				commentCount: 0,
				imageInfoList: [],
				packageId: null // 套餐ID，用于跳转到套餐详情
			},
			comments: [], // 临时评论数据，实际应从后端获取
			currentImageIndex: 0
		}
	},
	
	computed: {
		// 根据orderNum排序图片
		sortedImages() {
			if (!this.postDetail.imageInfoList || this.postDetail.imageInfoList.length === 0) {
				return [];
			}
			
			// 按orderNum从小到大排序
			return [...this.postDetail.imageInfoList].sort((a, b) => a.orderNum - b.orderNum);
		}
	},
	
	onLoad(options) {
		// 获取传递的帖子ID
		this.postId = options.id;
		if (this.postId) {
			this.loadPostDetail();
		}
	},
	
  methods: {
		// 加载帖子详情
		async loadPostDetail() {
			uni.showLoading({
				title: '加载中...'
			});
			
			try {
				const res = await request({
					url: `/client/post/detail/${this.postId}`,
					method: 'GET'
				});
				
				if (res.data.code === 200) {
					this.postDetail = res.data.data;
					
					// 临时模拟评论数据
					this.comments = [
						{
							userAvatar: 'https://via.placeholder.com/40x40',
							username: '用户A',
							time: '2小时前',
							content: '这张照片拍得真好！'
						},
						{
							userAvatar: 'https://via.placeholder.com/40x40',
							username: '用户B',
							time: '1小时前',
							content: '构图很棒，学习了！'
						}
					];
				} else {
					uni.showToast({
						title: '获取帖子详情失败',
						icon: 'none'
					});
				}
			} catch (error) {
				console.error('获取帖子详情失败:', error);
				uni.showToast({
					title: '网络请求失败',
					icon: 'none'
				});
			} finally {
				uni.hideLoading();
			}
		},
		
		// 图片加载完成
		onImageLoad(e) {
			console.log('图片加载完成', e);
		},
		
		// 图片加载失败
		onImageError(e) {
			console.error('图片加载失败', e);
		},
		
		// swiper切换事件
		onSwiperChange(e) {
			this.currentImageIndex = e.detail.current;
		},
		
		// 跳转到套餐详情页
		goToPackageDetail() {
			if (this.postDetail.packageId) {
				uni.navigateTo({
					url: `/pages/package/detail/detail?id=${this.postDetail.packageId}`
				});
			}
		},
		
      // 跳转到添加套餐页面
      goToAddPackage() {
          uni.navigateTo({
              url: `/pages/package/create/create`
          });
      },

      // 跳转到发布者历史帖子列表
      goToPublisherPosts() {
        const uid = this.postDetail.publisherId || this.postDetail.userId
        if (!uid) {
          uni.showToast({ title: '缺少发布者ID', icon: 'none' })
          return
        }
        uni.navigateTo({ url: `/pages/post/publisher/list?userId=${uid}` })
      },

      // 创建或获取双人会话后进入聊天界面
      async startOnlineChat() {
        const targetUserId = this.postDetail.publisherId || this.postDetail.userId;
        if (!targetUserId) {
          uni.showToast({ title: '缺少发布者ID，无法沟通', icon: 'none' });
          return;
        }
        try {
          const res = await this.$uRequestCreateConversation(targetUserId);
          const convId = (res && res.convId) || res; // 兼容后端返回纯字符串或对象
          if (!convId) {
            uni.showToast({ title: '会话创建失败', icon: 'none' });
            return;
          }
          const name = this.postDetail.userWxNickname || '会话对象';
          const avatar = this.postDetail.userWxAvatar || '/static/logo.png';
          uni.navigateTo({ url: `/pages/conversation/chat?convId=${encodeURIComponent(convId)}&targetUserId=${targetUserId}&targetName=${encodeURIComponent(name)}&targetAvatar=${encodeURIComponent(avatar)}` });
        } catch (e) {
          console.error('创建会话失败:', e);
          uni.showToast({ title: '创建会话失败', icon: 'none' });
        }},
        // 封装：创建或获取双人会话
        async $uRequestCreateConversation(targetUserId) {
          try {
            const res = await request({
              url: '/client/conversation/create',
              method: 'POST',
              header: { 'Content-Type': 'application/x-www-form-urlencoded' },
              data: { targetUserId }
            });
            if (res.statusCode === 200 && res.data) {
              // 兼容 { data: '<convId>' } 或直接返回字符串
              return (res.data.data !== undefined ? res.data.data : res.data);
            }
            throw new Error('HTTP ' + res.statusCode);
          } catch (e) {
            throw e;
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

/* 图片展示区域 */
.image-swiper {
	width: 100%;
	height: 300px;
	margin-bottom: 15px;
}

.post-image {
	width: 100%;
	height: 100%;
}

/* 作者信息区域 */
.author-info {
	display: flex;
	align-items: center;
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 15px;
}

.author-avatar {
	width: 40px;
	height: 40px;
	border-radius: 50%;
	margin-right: 10px;
}

.author-nickname {
	font-size: 16px;
	font-weight: bold;
	color: #333;
}

/* 帖子标题 */
.post-title {
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 10px;
}

.post-title text {
	font-size: 18px;
	font-weight: bold;
	color: #333;
}

/* 帖子描述 */
.post-description {
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 10px;
}

.post-description text {
	font-size: 14px;
	color: #666;
	line-height: 1.5;
}

/* 标签 */
.post-tags {
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 10px;
}

.tag-text {
	font-size: 14px;
	color: #007AFF;
}

/* 拍摄地点 */
.post-location {
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 10px;
}

.location-text {
	font-size: 14px;
	color: #666;
}

/* 点赞数和评论数 */
.post-stats {
	display: flex;
	padding: 10px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 15px;
}

.stat-item {
	margin-right: 20px;
}

.stat-label {
	font-size: 14px;
	color: #999;
	margin-right: 5px;
}

.stat-value {
	font-size: 14px;
	color: #333;
}

/* 查看套餐链接 */
.package-link-area {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 15px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 15px;
	border: 1px solid #007AFF;
}

.package-link-text {
	color: #007AFF;
	font-size: 14px;
	font-weight: 500;
}

.package-link-arrow {
	color: #007AFF;
	font-size: 16px;
	font-weight: bold;
}

/* 线上沟通按钮样式（仿查看套餐） */
.chat-link-area {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 15px;
    background-color: white;
    border-radius: 8px;
    margin-bottom: 15px;
    border: 1px solid #007AFF;
}
.chat-link-text {
    color: #007AFF;
    font-size: 14px;
    font-weight: 500;
}
.chat-link-arrow {
    color: #007AFF;
    font-size: 16px;
    font-weight: bold;
}

/* 添加套餐链接 */
.add-package-link-area {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 15px;
	background-color: white;
	border-radius: 8px;
	margin-bottom: 15px;
	border: 1px solid #28a745;
}

.add-package-link-text {
	color: #28a745;
	font-size: 14px;
	font-weight: 500;
}

.add-package-link-arrow {
	color: #28a745;
	font-size: 16px;
	font-weight: bold;
}

/* 评论区域 */
.comments-section {
	background-color: white;
	border-radius: 8px;
	padding: 10px;
}

.comments-title {
	font-size: 16px;
	font-weight: bold;
	color: #333;
	margin-bottom: 10px;
	padding-bottom: 10px;
	border-bottom: 1px solid #eee;
}

.comment-item {
	padding: 10px 0;
	border-bottom: 1px solid #eee;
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
	width: 30px;
	height: 30px;
	border-radius: 50%;
	margin-right: 8px;
}

.comment-user-info {
	display: flex;
	flex-direction: column;
}

.comment-username {
	font-size: 12px;
	font-weight: bold;
	color: #333;
	margin-bottom: 2px;
}

.comment-time {
	font-size: 10px;
	color: #999;
}

.comment-content {
	font-size: 14px;
	color: #666;
	line-height: 1.4;
}

/* 暂无评论 */
.no-comments {
	padding: 20px;
	text-align: center;
	background-color: white;
	border-radius: 8px;
	font-size: 14px;
	color: #999;
}
</style>