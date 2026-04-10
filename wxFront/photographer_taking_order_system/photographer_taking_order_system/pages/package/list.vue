<template>
	<view class="container">
		<!-- 列表为空时显示 -->
		<view class="empty-state" v-if="!loading && packageList.length === 0">
			<image src="/static/logo.png" mode="aspectFit" class="empty-image"></image>
			<text class="empty-text">您还没有创建任何套餐</text>
			<button class="add-btn" @click="goToCreate">创建新套餐</button>
		</view>

		<!-- 套餐列表 -->
		<view class="package-list" v-else>
			<view class="package-item" v-for="(item, index) in packageList" :key="item.id">
				<view class="package-content" @click="goToDetail(item.id)">
					<image :src="item.coverImage && item.coverImage.url ? item.coverImage.url : '/static/logo.png'" mode="aspectFill" class="package-cover"></image>
					<view class="package-info">
						<text class="package-title">{{ item.title }}</text>
						<view class="package-price-row">
							<text class="price">¥{{ item.price }}</text>
							<text class="original-price" v-if="item.originalPrice">¥{{ item.originalPrice }}</text>
						</view>
						<view class="package-status">
							<text class="status-tag" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</text>
						</view>
					</view>
				</view>
				<view class="package-actions">
					<view class="action-btn edit" @click.stop="goToEdit(item.id)">
						<text>编辑</text>
					</view>
					<view class="action-btn delete" @click.stop="confirmDelete(item)">
						<text>删除</text>
					</view>
				</view>
			</view>
			
			<!-- 底部占位，防止被悬浮按钮遮挡 -->
			<view class="list-placeholder"></view>
		</view>

		<!-- 悬浮添加按钮 -->
		<view class="fab-btn" @click="goToCreate" v-if="packageList.length > 0">
			<text class="fab-icon">+</text>
		</view>
	</view>
</template>

<script>
	import { request } from '@/utils/request.js';

	export default {
		data() {
			return {
				packageList: [],
				loading: true
			}
		},
		onShow() {
			this.fetchPackages();
		},
		methods: {
			// 获取套餐列表
			async fetchPackages() {
				this.loading = true;
				try {
					const res = await request({
						url: '/client/packages/my',
						method: 'GET'
					});
					
					if (res.data.code === 200) {
						this.packageList = res.data.data || [];
					} else {
						uni.showToast({
							title: res.data.message || '获取列表失败',
							icon: 'none'
						});
					}
				} catch (e) {
					console.error('获取套餐列表出错', e);
					uni.showToast({
						title: '网络错误',
						icon: 'none'
					});
				} finally {
					this.loading = false;
				}
			},
			
			// 跳转到创建页面
			goToCreate() {
				uni.navigateTo({
					url: '/pages/package/create/create'
				});
			},
			
			// 跳转到编辑页面
			goToEdit(id) {
				uni.navigateTo({
					url: `/pages/package/create/create?id=${id}`
				});
			},
			
			// 跳转到详情页
			goToDetail(id) {
				// 暂时跳转到编辑页，因为还没有详情页
				// uni.navigateTo({
				// 	url: `/pages/package/detail/detail?id=${id}`
				// });
                this.goToEdit(id);
			},
			
			// 确认删除
			confirmDelete(item) {
				uni.showModal({
					title: '确认删除',
					content: `确定要删除套餐"${item.title}"吗？`,
					success: (res) => {
						if (res.confirm) {
							this.deletePackage(item.id);
						}
					}
				});
			},
			
			// 删除套餐
			async deletePackage(id) {
				uni.showLoading({ title: '删除中...' });
				try {
					const res = await request({
						url: `/client/packages/${id}`,
						method: 'DELETE'
					});
					
					if (res.data.code === 200) {
						uni.showToast({
							title: '删除成功',
							icon: 'success'
						});
						this.fetchPackages(); // 刷新列表
					} else {
						uni.showToast({
							title: res.data.message || '删除失败',
							icon: 'none'
						});
					}
				} catch (e) {
					console.error('删除套餐出错', e);
					uni.showToast({
						title: '网络错误',
						icon: 'none'
					});
				} finally {
					uni.hideLoading();
				}
			},
			
			// 获取状态文本
			getStatusText(status) {
				const statusMap = {
					0: '草稿',
					1: '已上架',
					2: '已下架'
				};
				return statusMap[status] || '未知';
			},
			
			// 获取状态样式类
			getStatusClass(status) {
				const classMap = {
					0: 'status-draft',
					1: 'status-online',
					2: 'status-offline'
				};
				return classMap[status] || '';
			}
		}
	}
</script>

<style>
	.container {
		min-height: 100vh;
		background-color: #f5f5f5;
		padding-bottom: 20px;
	}
	
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 100px;
	}
	
	.empty-image {
		width: 150px;
		height: 150px;
		margin-bottom: 20px;
		opacity: 0.5;
	}
	
	.empty-text {
		font-size: 16px;
		color: #999;
		margin-bottom: 30px;
	}
	
	.add-btn {
		background-color: #007aff;
		color: #fff;
		padding: 0 40px;
		font-size: 16px;
		border-radius: 25px;
	}
	
	.package-list {
		padding: 15px;
	}
	
	.package-item {
		background-color: #fff;
		border-radius: 10px;
		margin-bottom: 15px;
		overflow: hidden;
		box-shadow: 0 2px 5px rgba(0,0,0,0.05);
	}
	
	.package-content {
		display: flex;
		padding: 15px;
		border-bottom: 1px solid #f0f0f0;
	}
	
	.package-cover {
		width: 80px;
		height: 80px;
		border-radius: 5px;
		background-color: #eee;
		margin-right: 15px;
		flex-shrink: 0;
	}
	
	.package-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}
	
	.package-title {
		font-size: 16px;
		font-weight: bold;
		color: #333;
		margin-bottom: 5px;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
	}
	
	.package-price-row {
		display: flex;
		align-items: baseline;
	}
	
	.price {
		font-size: 18px;
		font-weight: bold;
		color: #ff5722;
		margin-right: 10px;
	}
	
	.original-price {
		font-size: 12px;
		color: #999;
		text-decoration: line-through;
	}
	
	.package-status {
		margin-top: 5px;
	}
	
	.status-tag {
		font-size: 12px;
		padding: 2px 8px;
		border-radius: 4px;
	}
	
	.status-draft {
		background-color: #e0e0e0;
		color: #666;
	}
	
	.status-online {
		background-color: #e8f5e9;
		color: #4caf50;
	}
	
	.status-offline {
		background-color: #ffebee;
		color: #f44336;
	}
	
	.package-actions {
		display: flex;
	}
	
	.action-btn {
		flex: 1;
		height: 40px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
	}
	
	.action-btn:active {
		background-color: #f9f9f9;
	}
	
	.action-btn.edit {
		color: #2196f3;
		border-right: 1px solid #f0f0f0;
	}
	
	.action-btn.delete {
		color: #f44336;
	}
	
	.fab-btn {
		position: fixed;
		right: 20px;
		bottom: 30px;
		width: 50px;
		height: 50px;
		background-color: #007aff;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 4px 10px rgba(0,122,255,0.3);
		z-index: 100;
	}
	
	.fab-icon {
		color: #fff;
		font-size: 30px;
		font-weight: bold;
		margin-top: -4px;
	}
	
	.list-placeholder {
		height: 60px;
	}
</style>