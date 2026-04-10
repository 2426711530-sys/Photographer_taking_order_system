<template>
	<view class="container">
		<!-- 加号按钮 -->
		<view class="add-post-button" @click="goToPostPage">
			<text class="add-icon">+</text>
		</view>
		
		<!-- 刷新按钮 -->
		<view class="refresh-button" @click="refreshPostList">
			<text class="refresh-icon">🔄</text>
		</view>
		
		<!-- 区域a: 搜索区域 -->
		<view class="search-area">
			<view class="search-box">
				<input 
					class="search-input" 
					placeholder="请输入搜索内容" 
					v-model="searchKeyword"
					@confirm="handleSearch"
				/>
				<button class="search-button" @click="handleSearch">搜索</button>
			</view>
		</view>
		
		<!-- 区域b: 地区选择器区域 -->
		<view class="location-area">
			<text class="location-title">请选择您所在的区域</text>
			<view class="location-selector">
				<picker mode="region" @change="bindRegionChange" :value="regionIndex">
					<view class="location-picker">
						<text v-if="selectedLocation === ''">请选择地区</text>
						<text v-else>{{ selectedLocation }}</text>
						<text class="arrow">﹀</text>
					</view>
				</picker>
				<button class="location-button" @click="getLocation">定位</button>
			</view>
		</view>
		
		<!-- 帖子展示区域 -->
		<view class="posts-area">
			<scroll-view class="posts-scroll" scroll-y="true" @scrolltolower="onScrollToLower">
				<view class="posts-container">
					<view class="post-item" v-for="(post, index) in postList" :key="post.id" @click="goToPostDetail(post.id)">
						<view class="post-header">
							<view class="post-user">
								<image class="user-avatar" :src="post.userAvatar" mode="aspectFill"></image>
								<text class="user-name">{{ post.username }}</text>
							</view>
							<text class="post-time">{{ post.time }}</text>
						</view>
						<view class="post-content">

							<image class="post-image" v-if="post.coverImage" :src="post.coverImage" mode="widthFix"></image>
														<text class="post-text">{{ post.content }}</text>
						</view>
						<view class="post-footer">
							<view class="post-action" @click.stop="likePost(index)">
								<text class="action-icon">👍</text>
								<text class="action-text">{{ post.likeCount }}</text>
							</view>
							<view class="post-action" @click.stop="commentPost(index)">
								<text class="action-icon">💬</text>
								<text class="action-text">{{ post.commentCount }}</text>
							</view>
						</view>
					</view>
				</view>
				<view class="loading-more">
					<text v-if="loading">{{ loadingText }}</text>
				</view>
			</scroll-view>
		</view>
	</view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
	data() {
		return {
			searchKeyword: '',
			selectedLocation: '',
			regionIndex: [0, 0, 0],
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
		filteredPosts() {
			if (!this.searchKeyword) {
				return this.postList
			}
			return this.postList.filter(post => 
				post.content.includes(this.searchKeyword) || 
				post.username.includes(this.searchKeyword)
			)
		}
	},
	mounted() {
		this.loadPostList();
	},
	methods: {
		async loadPostList(reset = false) {
			if (this.loading || (this.noMoreData && !reset)) return;
			
			this.loading = true;
			if (reset) {
				this.pageNum = 1;
				this.noMoreData = false;
				this.postList = [];
			}
			
			try {
				const res = await request({
					url: '/client/post/list',
					method: 'GET',
					data: {
						pageNum: this.pageNum,
						pageSize: this.pageSize
					}
				});
				
				if (res.data.code === 200) {
					const result = res.data.data;
					this.totalPages = result.totalPages;
					
					// 处理帖子数据，添加前端需要的字段
					const posts = result.list.map(post => {
						return {
							id: post.id,
							userAvatar: post.userAvatar,
							coverImage: post.coverImage,
							likeCount: post.likeCount,
							commentCount: post.commentCount,
							username:  post.wxNickName, // 临时用户名，实际应从后端获取
							time: post.createTime, // 临时时间，实际应从后端获取
							content: post.title // 临时内容，实际应从后端获取
						};
					});
					
					if (reset) {
						this.postList = posts;
					} else {
						this.postList = this.postList.concat(posts);
					}

					// ✅ 统一按时间倒序，保证顺序稳定
					this.postList.sort((a, b) => {
						const ta = a.time ? new Date(a.time).getTime() : 0;
						const tb = b.time ? new Date(b.time).getTime() : 0;
						if (tb !== ta) return tb - ta;
						// 作为兜底，用id倒序
						return (b.id || 0) - (a.id || 0);
					});
					
					// 判断是否还有更多数据
					if (this.pageNum >= this.totalPages) {
						this.noMoreData = true;
						this.loadingText = '没有更多数据了';
					} else {
						this.pageNum++;
						this.loadingText = '加载中...';
					}
				} else {
					uni.showToast({
						title: '获取帖子列表失败',
						icon: 'none'
					});
				}
			} catch (error) {
				console.error('获取帖子列表失败:', error);
				uni.showToast({
					title: '网络请求失败',
					icon: 'none'
				});
			} finally {
				this.loading = false;
			}
		},
		
		// 刷新帖子列表
		refreshPostList() {
			uni.showLoading({
				title: '刷新中...'
			});
			
			// 重置并重新加载帖子列表
			this.loadPostList(true).then(() => {
				uni.hideLoading();
				uni.showToast({
					title: '刷新成功',
					icon: 'success'
				});
			}).catch(() => {
				uni.hideLoading();
				uni.showToast({
					title: '刷新失败',
					icon: 'none'
				});
			});
		},
		
		onScrollToLower() {
			// 滚动到底部时加载更多
			if (!this.noMoreData) {
				this.loadPostList();
			}
		},
		
		handleSearch() {
			console.log('搜索关键词：', this.searchKeyword)
		},
		bindRegionChange(e) {
			this.regionIndex = e.detail.value
			console.log('选择的地区：', e.detail.value)
		},
		getLocation() {
			console.log('获取当前位置');
			uni.showLoading({
				title: '定位中...'
			});
			
			// 使用微信API获取定位信息
			uni.getLocation({
				type: 'wgs84', // GPS坐标
				success: (res) => {
					console.log('定位成功', res);
					const latitude = res.latitude;
					const longitude = res.longitude;
					
					// 获取详细地址信息
					uni.request({
						url: `https://apis.map.qq.com/ws/geocoder/v1/?location=${latitude},${longitude}&key=YOUR_API_KEY&get_poi=1`,
						success: (addressRes) => {
							console.log('地址解析成功', addressRes);
							let locationDesc = '未知位置';
							if (addressRes.data && addressRes.data.result) {
								const result = addressRes.data.result;
								// 优先使用详细地址，如果没有则使用地点名称
								locationDesc = result.address || result.formatted_addresses?.recommend || '未知位置';
							}
							
							// 准备上传到后端的数据（不包含userId，由后端获取）
							const locationData = {
								latitude: latitude,
								longitude: longitude,
								location: locationDesc
							};
							
							// 上传位置信息到后端
							this.uploadLocation(locationData);
						},
						fail: (err) => {
							console.error('地址解析失败', err);
							// 即使地址解析失败，也上传基本的经纬度信息
							const locationData = {
								latitude: res.latitude,
								longitude: res.longitude,
								location: `经纬度: ${res.latitude}, ${res.longitude}`
							};
							
							this.uploadLocation(locationData);
						}
					});
				},
				fail: (err) => {
					console.error('定位失败', err);
					uni.hideLoading();
					uni.showModal({
						title: '定位失败',
						content: '获取位置信息失败，请检查定位权限设置',
						showCancel: false
					});
				}
			});
		},
		
		// 上传位置信息到后端
		uploadLocation(locationData) {
			console.log('准备上传位置信息到后端', locationData);
			
			// 发送请求到后端接口
			request({
				url: '/client/location/save', // 修改接口地址
				method: 'POST',
				data: locationData
			}).then((res) => {
				uni.hideLoading();
				console.log('位置信息上传成功', res);
				if (res.data.code === 200) {
					// 上传成功后，调用获取位置接口
					this.fetchUserLocation();
				} else {
					uni.showModal({
						title: '上传失败',
						content: res.data.message || '位置信息上传失败',
						showCancel: false
					});
				}
			}).catch((err) => {
				uni.hideLoading();
				console.error('位置信息上传失败', err);
				uni.showModal({
					title: '网络错误',
					content: '位置信息上传失败，请检查网络连接',
					showCancel: false
				});
			});
		},
		
		// 新增方法：获取用户位置信息
		fetchUserLocation() {
			request({
				url: '/client/location/get_location',
				method: 'GET'
			}).then((res) => {
				console.log('获取用户位置信息成功', res);
				if (res.data.code === 200) {
					// 将获取到的位置信息赋值给 selectedLocation
					this.selectedLocation = res.data.data;
				} else {
					uni.showToast({
						title: '获取位置失败',
						icon: 'none'
					});
				}
			}).catch((err) => {
				console.error('获取用户位置信息失败', err);
				uni.showToast({
					title: '网络错误',
					icon: 'none'
				});
			});
		},
		likePost(index) {
			this.filteredPosts[index].likeCount++
			uni.showToast({
				title: '点赞成功',
				icon: 'success',
				duration: 1000
			})
		},
		commentPost(index) {
			console.log('评论帖子：', index)
			uni.showToast({
				title: '评论功能开发中',
				icon: 'none'
			})
		},
		
		// 跳转到发布帖子页面
		goToPostPage() {
			uni.navigateTo({
				url: '/pages/post/create'
			})
		},
		
		// 跳转到帖子详情页面
		goToPostDetail(postId) {
			uni.navigateTo({
				url: `/pages/post/detail/detail?id=${postId}`
			})
		}
	}
}
</script>

<style>
	.container {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #f5f5f5;
	}
	
	/* 区域a: 搜索区域 */
	.search-area {
		padding: 8px;
		background-color: white;
		border-bottom: 1px solid #eee;
	}
	
	.search-box {
		display: flex;
		align-items: center;
		height: 30px;
		border-radius: 15px;
		background-color: #f0f0f0;
		padding: 0 6px;
	}
	
	.search-input {
		flex: 1;
		height: 100%;
		background-color: transparent;
		border: none;
		outline: none;
		font-size: 10px;
		padding: 0 6px;
	}
	
	.search-button {
		height: 24px;
		line-height: 24px;
		background-color: #007AFF;
		color: white;
		border: none;
		border-radius: 12px;
		padding: 0 10px;
		font-size: 10px;
	}
	
	/* 区域b: 地区选择器区域 */
	.location-area {
		padding: 10px 8px;
		background-color: white;
		border-bottom: 1px solid #eee;
		text-align: center;
	}
	
	.location-title {
		font-size: 12px;
		color: #333;
		margin-bottom: 8px;
	}
	
	.location-selector {
		display: flex;
		justify-content: center;
		align-items: center;
	}
	
	.location-picker {
		width: 160px;
		height: 30px;
		border: 1px solid #ddd;
		border-radius: 15px;
		padding: 0 10px;
		margin-right: 6px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		background-color: #f9f9f9;
	}
	
	.location-picker text {
		font-size: 11px;
		color: #666;
	}
	
	.arrow {
		color: #999;
	}
	
	.location-button {
		height: 30px;
		line-height: 30px;
		padding: 0 16px;
		background-color: #007AFF;
		color: white;
		border: none;
		border-radius: 15px;
		font-size: 11px;
	}
	
    /* 帖子展示区域 */
    .posts-area {
        flex: 1;
        padding: 8px;
    }

    .posts-scroll {
        height: 100%;
    }

    /* ✅ 改为瀑布流（类似小红书） */
    .posts-container {
        column-count: 2;            /* 两列 */
        column-gap: 12px;           /* 列间距 */
    }

    .post-item {
        background-color: white;
        border-radius: 8px;
        padding: 12px;
        box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        break-inside: avoid;        /* 防止卡片被拆分到不同列 */
        margin-bottom: 12px;        /* 卡片之间的间距 */
    }
	
	.post-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 8px;
	}
	
	.post-user {
		display: flex;
		align-items: center;
		flex: 1;
	}
	
	.user-avatar {
		width: 25px;
		height: 25px;
		border-radius: 50%;
		margin-right: 8px;
		background-color: #eee;
	}
	
	.user-name {
		font-size: 11px;
		font-weight: bold;
		color: #333;
		flex: 1;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}
	
	.post-time {
		font-size: 9px;
		color: #999;
		margin-left: 4px;
	}
	
	.post-content {
		margin-bottom: 8px;
	}
	
	.post-text {
		font-size: 12px;
		color: #666;
		line-height: 1.4;
		margin-bottom: 8px;
	}
	
    .post-image {
        width: 100%;
        margin-top: 6px;
        border-radius: 5px;
        background-color: #f0f0f0;
        display: block;             /* 避免图片下方出现间隙 */
    }
	
	.post-footer {
		display: flex;
		border-top: 1px solid #eee;
		padding-top: 8px;
		justify-content: flex-start;
	}
	
	.post-action {
		display: flex;
		align-items: center;
		margin-right: 16px;
		cursor: pointer;
	}
	
	.action-icon {
		font-size: 14px;
		margin-right: 4px;
	}
	
	.action-text {
		font-size: 11px;
		color: #666;
	}
	
	.loading-more {
		text-align: center;
		padding: 15px 0;
	}
	
	.loading-more text {
		font-size: 12px;
		color: #999;
	}
	
	/* 加号按钮样式 */
	.add-post-button {
		position: fixed;
		top: calc(100% - 115px);
		right: 20px;
		width: 50px;
		height: 50px;
		border-radius: 50%;
		background-color: #007AFF;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
		box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
	}
	
	.add-icon {
		font-size: 30px;
		color: white;
		font-weight: bold;
	}
	
	/* 刷新按钮样式 */
	.refresh-button {
		position: fixed;
		top: calc(100% - 180px);
		right: 20px;
		width: 50px;
		height: 50px;
		border-radius: 50%;
		background-color: #34C759;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
		box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
	}
	
	.refresh-icon {
		font-size: 20px;
		color: #666;
	}
</style>