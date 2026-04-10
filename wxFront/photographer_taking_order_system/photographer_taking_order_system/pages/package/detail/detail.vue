<template>
	<view class="container">
		<!-- 套餐详情内容 -->
		<view class="package-detail" v-if="packageData">
			<!-- 套餐标题区域 -->
			<view class="package-header">
				<image class="package-cover" :src="packageData.coverImage" mode="aspectFill"></image>
				<view class="package-title-area">
					<text class="package-title">{{ packageData.title }}</text>
					<view class="package-price-area">
						<text class="package-price">¥{{ formatPrice(packageData.price) }}</text>
						<text class="package-original-price" v-if="packageData.originalPrice">¥{{ formatPrice(packageData.originalPrice) }}</text>
					</view>
				</view>
			</view>
			
			<!-- 套餐基本信息 -->
			<view class="package-info">
				<view class="info-item" v-if="packageData.photographer">
					<text class="info-label">摄影师：</text>
					<text class="info-value">{{ packageData.photographer }}</text>
				</view>
				<view class="info-item" v-if="packageData.minPeople">
					<text class="info-label">人数：</text>
					<text class="info-value">{{ packageData.minPeople }}{{ packageData.maxPeople ? '-' + packageData.maxPeople : '' }}人</text>
				</view>
				<view class="info-item" v-if="packageData.validDays">
					<text class="info-label">有效期：</text>
					<text class="info-value">{{ packageData.validDays }}天</text>
				</view>
				<view class="info-item" v-if="packageData.tags">
					<text class="info-label">标签：</text>
					<view class="tags-container">
						<text class="tag-item" v-for="(tag, index) in packageData.tags.split(',')" :key="index">{{ tag }}</text>
					</view>
				</view>
			</view>
			
			<!-- 套餐详情描述 -->
			<view class="package-description" v-if="packageData.description">
				<text class="description-title">套餐详情</text>
				<rich-text class="description-content" :nodes="packageData.description"></rich-text>
			</view>
			
			<!-- 套餐图片展示 -->
			<view class="package-images" v-if="packageData.packageImages && packageData.packageImages.length > 0">
				<text class="images-title">套餐图片</text>
				<view class="images-grid">
					<image 
						class="package-image" 
						v-for="(image, index) in packageData.packageImages" 
						:key="index"
						:src="image.url" 
						mode="aspectFill"
						@click="previewImage(index)">
					</image>
				</view>
			</view>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-container" v-if="loading">
			<text class="loading-text">加载中...</text>
		</view>
		
		<!-- 错误状态 -->
		<view class="error-container" v-if="error">
			<text class="error-text">{{ error }}</text>
			<button class="retry-button" @click="loadPackageDetail">重新加载</button>
		</view>
		
		<!-- 右下角预约按钮 -->
		<view class="appointment-button" @click="goToAppointment">
			<text class="appointment-text">预约</text>
		</view>
	</view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
	data() {
		return {
			packageId: null,
			packageData: null,
			loading: true,
			error: null
		};
	},
	onLoad(options) {
		this.packageId = options.id;
		if (this.packageId) {
			this.loadPackageDetail();
		} else {
			this.error = '套餐ID不存在';
			this.loading = false;
		}
	},
	methods: {
		async loadPackageDetail() {
			this.loading = true;
			this.error = null;
			
			try {
				const res = await request({
					url: `/client/packages/${this.packageId}`,
					method: 'GET'
				});
				
				console.log('套餐详情API响应:', res);
				
				if (res.data.code === 200) {
					this.packageData = res.data.data;
				} else {
					this.error = res.data.message || '获取套餐详情失败';
				}
			} catch (error) {
				console.error('获取套餐详情失败:', error);
				this.error = '网络请求失败，请检查网络连接';
			} finally {
				this.loading = false;
			}
		},
		
		// 预览图片
		previewImage(currentIndex) {
			const imageUrls = this.packageData.packageImages.map(image => image.url);
			uni.previewImage({
				urls: imageUrls,
				current: currentIndex
			});
		},
		
		// 跳转到预约页面（待实现）
		goToAppointment() {
			if (!this.packageId) {
				uni.showToast({
					title: '套餐ID不存在',
					icon: 'none'
				});
				return;
			}
			// 跳转并携带套餐ID
			uni.navigateTo({
				url: `/pages/booked/appointment?packageId=${this.packageId}`
			});
		},
		
		// 格式化价格
		formatPrice(price) {
			if (!price) return '0';
			return parseFloat(price).toFixed(2);
		}
	}
};
</script>

<style lang="scss" scoped>
.container {
	padding: 20px;
	padding-bottom: 100px;
	min-height: 100vh;
	background-color: #f8f9fa;
}

.package-detail {
	background-color: #ffffff;
	border-radius: 12px;
	overflow: hidden;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.package-header {
	position: relative;
}

.package-cover {
	width: 100%;
	height: 200px;
}

.package-title-area {
	padding: 15px;
	background-color: #ffffff;
}

.package-title {
	font-size: 18px;
	font-weight: bold;
	color: #333;
	margin-bottom: 10px;
	display: block;
}

.package-price-area {
	display: flex;
	align-items: center;
	gap: 10px;
}

.package-price {
	font-size: 20px;
	color: #ff6b35;
	font-weight: bold;
}

.package-original-price {
	font-size: 14px;
	color: #999;
	text-decoration: line-through;
}

.package-info {
	padding: 15px;
	border-top: 1px solid #f0f0f0;
}

.info-item {
	display: flex;
	align-items: flex-start;
	margin-bottom: 12px;
}

.info-item:last-child {
	margin-bottom: 0;
}

.info-label {
	color: #666;
	font-size: 14px;
	min-width: 60px;
}

.info-value {
	color: #333;
	font-size: 14px;
	flex: 1;
}

.tags-container {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.tag-item {
	background-color: #e3f2fd;
	color: #1976d2;
	padding: 4px 8px;
	border-radius: 12px;
	font-size: 12px;
}

.package-description {
	padding: 15px;
	border-top: 1px solid #f0f0f0;
}

.description-title {
	font-size: 16px;
	font-weight: bold;
	color: #333;
	margin-bottom: 10px;
	display: block;
}

.description-content {
	color: #666;
	font-size: 14px;
	line-height: 1.6;
}

.package-images {
	padding: 15px;
	border-top: 1px solid #f0f0f0;
}

.images-title {
	font-size: 16px;
	font-weight: bold;
	color: #333;
	margin-bottom: 10px;
	display: block;
}

.images-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 10px;
}

.package-image {
	width: 100%;
	height: 120px;
	border-radius: 8px;
}

.loading-container {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 50px;
}

.loading-text {
	color: #666;
	font-size: 14px;
}

.error-container {
	text-align: center;
	padding: 50px;
}

.error-text {
	color: #ff6b35;
	font-size: 14px;
	margin-bottom: 20px;
}

.retry-button {
	background-color: #007AFF;
	color: #ffffff;
	padding: 10px 20px;
	border-radius: 20px;
	font-size: 14px;
}

.appointment-button {
	position: fixed;
	bottom: 30px;
	right: 30px;
	width: 60px;
	height: 60px;
	background-color: #007AFF;
	border-radius: 50%;
	display: flex;
	justify-content: center;
	align-items: center;
	box-shadow: 0 4px 12px rgba(0, 122, 255, 0.3);
	z-index: 1000;
}

.appointment-text {
	color: #ffffff;
	font-size: 12px;
	font-weight: bold;
}
</style>