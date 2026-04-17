<template>
	<view class="container">
		<view class="header">
			<text class="title">发布帖子</text>
		</view>

		<view class="form-container">
			<view class="form-item">
				<text class="label">帖子标题</text>
				<input class="input" v-model="postData.title" placeholder="请输入帖子标题" />
			</view>

			<view class="form-item">
				<text class="label">帖子描述</text>
				<textarea class="textarea" v-model="postData.description" placeholder="请输入帖子描述" />
			</view>

			<view class="form-item">
				<text class="label">标签</text>
				<input class="input" v-model="postData.tags" placeholder="请输入标签，多个标签用逗号分隔" />
			</view>

			<view class="form-item">
				<text class="label">拍摄地点</text>
				<view class="location-box">
					<input class="input location-input" v-model="postData.location" placeholder="请输入拍摄地点" />
					<view class="location-btn" @click="getLocation">
						<text class="location-icon">📍</text>
						<text>定位</text>
					</view>
				</view>
			</view>

			<view class="form-item">
				<text class="label">所属试运营位置</text>
				<picker
					mode="selector"
					range-key="name"
					:range="operationLocationOptions"
					:value="selectedOperationLocationIndex"
					@change="onOperationLocationChange"
				>
					<view class="selector-box">
						<text class="selector-text">{{ selectedOperationLocationText }}</text>
						<text class="selector-arrow">></text>
					</view>
				</picker>
			</view>

			<view class="form-item">
				<text class="label">封面图片</text>
				<view class="upload-area" @click="uploadCoverImage">
					<view v-if="!coverImage.url" class="upload-placeholder">
						<text class="upload-text">点击上传封面图片</text>
					</view>
					<image v-else :src="coverImage.url" class="uploaded-image" mode="aspectFill" />
				</view>
			</view>

			<view class="form-item">
				<text class="label">内容图片</text>
				<view class="multi-upload-area">
					<view
						class="upload-item"
						v-for="(image, index) in contentImages"
						:key="index"
						@click="uploadContentImage(index)"
					>
						<view v-if="!image.url" class="upload-placeholder small">
							<text class="upload-text small">+</text>
						</view>
						<image v-else :src="image.url" class="uploaded-image small" mode="aspectFill" />
					</view>
					<view class="upload-item" @click="addContentImageSlot">
						<view class="upload-placeholder small">
							<text class="upload-text small">+</text>
						</view>
					</view>
				</view>
			</view>

			<view class="form-item">
				<text class="label">绑定套餐</text>
				<view class="selector-box" @click="showPackageDialog">
					<text class="selector-text">{{ selectedPackage ? selectedPackage.title : '点击选择套餐（可选）' }}</text>
					<text class="selector-arrow">></text>
				</view>
			</view>

			<button class="publish-button" @click="publishPost">发布</button>
		</view>
	</view>

	<view class="package-dialog" v-if="showPackageModal">
		<view class="dialog-mask" @click="closePackageDialog"></view>
		<view class="dialog-content">
			<view class="dialog-header">
				<text class="dialog-title">选择套餐</text>
				<text class="dialog-close" @click="closePackageDialog">×</text>
			</view>
			<view class="dialog-body">
				<view v-if="packageLoading" class="loading-text">加载中...</view>
				<view v-else-if="packageList.length === 0" class="empty-text">暂无套餐</view>
				<view v-else class="package-list">
					<view
						class="package-item"
						v-for="pkg in packageList"
						:key="pkg.id"
						@click="selectPackage(pkg)"
					>
						<view class="package-radio">
							<view class="radio-circle" :class="{ active: selectedPackage && selectedPackage.id === pkg.id }"></view>
						</view>
						<view class="package-info">
							<text class="package-title">{{ pkg.title }}</text>
							<text class="package-price">¥{{ pkg.price }}</text>
						</view>
						<image
							class="package-cover"
							v-if="pkg.coverImage"
							:src="pkg.coverImage"
							mode="aspectFill"
						/>
						<view v-else class="package-cover placeholder"></view>
					</view>
				</view>
			</view>
			<view class="dialog-footer">
				<button class="dialog-button cancel" @click="closePackageDialog">取消</button>
				<button class="dialog-button confirm" @click="confirmPackageSelection">确定</button>
			</view>
		</view>
	</view>
</template>

<script>
import { request } from '@/utils/request.js';
import { getCurrentEnvConfig } from '@/utils/env.js';
import { pollImageAvailability } from '@/utils/image-tools.js';

export default {
	computed: {
		selectedOperationLocationText() {
			if (this.selectedOperationLocationIndex < 0 || !this.operationLocationOptions.length) {
				return '点击选择试运营位置';
			}
			return this.operationLocationOptions[this.selectedOperationLocationIndex].name;
		}
	},
	data() {
		return {
			postData: {
				title: '',
				description: '',
				tags: '',
				location: '',
				operationLocationId: null
			},
			coverImage: {
				url: ''
			},
			contentImages: [
				{ url: '' }
			],
			operationLocationOptions: [],
			selectedOperationLocationIndex: -1,
			showPackageModal: false,
			packageList: [],
			selectedPackage: null,
			packageLoading: false
		};
	},
	onLoad() {
		this.loadOperationLocations();
	},
	methods: {
		async loadOperationLocations() {
			try {
				const res = await request({
					url: '/client/location/options',
					method: 'GET'
				});
				if (res.data.code === 200 && Array.isArray(res.data.data)) {
					this.operationLocationOptions = res.data.data || [];
				}
			} catch (error) {
				console.error('加载试运营位置失败:', error);
			}
		},

		onOperationLocationChange(event) {
			const index = Number(event.detail.value);
			const current = this.operationLocationOptions[index];
			this.selectedOperationLocationIndex = index;
			this.postData.operationLocationId = current ? current.id : null;
		},

		async getLocation() {
			uni.showLoading({
				title: '定位中...'
			});

			try {
				const res = await request({
					url: '/client/location/get_location',
					method: 'GET'
				});

				if (res.data.code === 200) {
					this.postData.location = res.data.data || '';
					uni.showToast({
						title: '定位成功',
						icon: 'success'
					});
				} else {
					uni.showToast({
						title: res.data.message || '获取位置失败',
						icon: 'none'
					});
				}
			} catch (e) {
				console.error('获取位置出错', e);
				uni.showToast({
					title: '网络错误',
					icon: 'none'
				});
			} finally {
				uni.hideLoading();
			}
		},

		uploadCoverImage() {
			this.chooseAndUploadImage(0, true);
		},

		uploadContentImage(index) {
			this.chooseAndUploadImage(index, false);
		},

		chooseAndUploadImage(index, isCover) {
			uni.chooseImage({
				count: 1,
				success: res => {
					const tempFilePath = res.tempFilePaths[0];
					if (isCover) {
						this.coverImage.url = tempFilePath;
					} else {
						if (!this.contentImages[index]) {
							this.contentImages[index] = { url: '' };
						}
						this.contentImages[index].url = tempFilePath;
					}

					uni.showLoading({
						title: '压缩上传中...'
					});

					uni.compressImage({
						src: tempFilePath,
						quality: 80,
						success: compressRes => {
							this.doUpload(compressRes.tempFilePath, isCover ? 'covers' : 'contents', data => {
								this.applyUploadResult(index, isCover, data);
							});
						},
						fail: () => {
							this.doUpload(tempFilePath, isCover ? 'covers' : 'contents', data => {
								this.applyUploadResult(index, isCover, data);
							});
						}
					});
				}
			});
		},

		applyUploadResult(index, isCover, data) {
			const serverUrl = data.url;
			if (isCover) {
				const localUrl = this.coverImage.url;
				this.coverImage = { ...data, _remoteUrl: serverUrl, url: localUrl };
				pollImageAvailability(serverUrl).then(() => {
					this.coverImage.url = serverUrl;
				}).catch(() => {});
				return;
			}

			const localUrl = this.contentImages[index].url;
			const newItem = { ...data, _remoteUrl: serverUrl, url: localUrl };
			this.contentImages.splice(index, 1, newItem);
			pollImageAvailability(serverUrl).then(() => {
				if (this.contentImages[index]) {
					this.contentImages[index].url = serverUrl;
				}
			}).catch(() => {});
		},

		doUpload(filePath, folder, callback) {
			const config = getCurrentEnvConfig();
			const baseUrl = config.baseUrl;

			uni.uploadFile({
				url: baseUrl + '/upload/',
				filePath,
				name: 'fill',
				formData: {
					folder
				},
				success: uploadFileRes => {
					try {
						const data = JSON.parse(uploadFileRes.data);
						if (data.code === 200) {
							if (callback) callback(data.data);
							uni.showToast({
								title: '上传成功',
								icon: 'success'
							});
						} else {
							uni.showToast({
								title: '上传失败',
								icon: 'none'
							});
						}
					} catch (e) {
						uni.showToast({
							title: '解析失败',
							icon: 'none'
						});
					}
				},
				fail: err => {
					console.error('上传失败:', err);
					uni.showToast({
						title: '上传失败',
						icon: 'none'
					});
				},
				complete: () => {
					uni.hideLoading();
				}
			});
		},

		addContentImageSlot() {
			this.contentImages.push({ url: '' });
		},

		showPackageDialog() {
			this.showPackageModal = true;
			this.loadPackages();
		},

		closePackageDialog() {
			this.showPackageModal = false;
		},

		async loadPackages() {
			if (this.packageLoading) return;
			this.packageLoading = true;
			try {
				const res = await request({
					url: '/client/packages/my',
					method: 'GET'
				});
				if (res.data.code === 200) {
					this.packageList = res.data.data || [];
				} else {
					this.packageList = [];
					uni.showToast({
						title: res.data.message || '加载套餐失败',
						icon: 'none'
					});
				}
			} catch (error) {
				console.error('加载套餐失败:', error);
				uni.showToast({
					title: '网络错误',
					icon: 'none'
				});
			} finally {
				this.packageLoading = false;
			}
		},

		selectPackage(pkg) {
			this.selectedPackage = pkg;
		},

		confirmPackageSelection() {
			this.closePackageDialog();
		},

		publishPost() {
			if (!this.postData.title) {
				uni.showToast({
					title: '请输入帖子标题',
					icon: 'none'
				});
				return;
			}

			if (!this.postData.operationLocationId) {
				uni.showToast({
					title: '请选择所属试运营位置',
					icon: 'none'
				});
				return;
			}

			if (!this.coverImage.url) {
				uni.showToast({
					title: '请上传封面图片',
					icon: 'none'
				});
				return;
			}

			const imageList = this.contentImages.filter(image => image.url).map(img => {
				if (img._remoteUrl) {
					return { ...img, url: img._remoteUrl };
				}
				return img;
			});

			if (imageList.length === 0) {
				uni.showToast({
					title: '请至少上传一张内容图片',
					icon: 'none'
				});
				return;
			}

			const coverImageSubmit = { ...this.coverImage };
			if (coverImageSubmit._remoteUrl) {
				coverImageSubmit.url = coverImageSubmit._remoteUrl;
			}

			const requestData = {
				title: this.postData.title,
				description: this.postData.description,
				tags: this.postData.tags,
				location: this.postData.location,
				operationLocationId: this.postData.operationLocationId,
				coverImage: coverImageSubmit,
				imageList,
				packageId: this.selectedPackage ? this.selectedPackage.id : null
			};

			uni.showLoading({
				title: '发布中...'
			});

			request({
				url: '/client/post/upload',
				method: 'POST',
				data: requestData
			}).then(res => {
				if (res.data.code === 200) {
					uni.showToast({
						title: '发布成功',
						icon: 'success'
					});
					setTimeout(() => {
						uni.navigateBack();
					}, 1000);
				} else {
					uni.showToast({
						title: res.data.message || '发布失败',
						icon: 'none'
					});
				}
			}).catch(err => {
				console.error('发布失败:', err);
				uni.showToast({
					title: '发布失败',
					icon: 'none'
				});
			}).finally(() => {
				uni.hideLoading();
			});
		}
	}
}
</script>

<style>
.container {
	padding: 20px;
	background-color: #f5f5f5;
	min-height: 100vh;
}

.header {
	text-align: center;
	margin-bottom: 20px;
}

.title {
	font-size: 24px;
	font-weight: bold;
	color: #333;
}

.form-container {
	background-color: white;
	border-radius: 10px;
	padding: 20px;
}

.form-item {
	margin-bottom: 20px;
}

.label {
	display: block;
	font-size: 16px;
	color: #333;
	margin-bottom: 10px;
	font-weight: bold;
}

.input,
.textarea {
	width: 100%;
	border: 1px solid #ddd;
	border-radius: 4px;
	padding: 10px;
	font-size: 14px;
	background-color: #fff;
	box-sizing: border-box;
}

.input {
	height: 40px;
}

.textarea {
	min-height: 100px;
}

.location-box {
	display: flex;
	align-items: center;
	gap: 10px;
}

.location-input {
	flex: 1;
}

.location-btn {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 4px;
	padding: 0 14px;
	height: 40px;
	border-radius: 4px;
	background: #2563eb;
	color: #fff;
	font-size: 14px;
}

.selector-box {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 15px;
	border: 1px solid #ddd;
	border-radius: 4px;
	background: #fff;
}

.selector-text {
	color: #333;
	font-size: 14px;
}

.selector-arrow {
	color: #999;
	font-size: 14px;
}

.upload-area {
	width: 100%;
	height: 180px;
	border: 1px dashed #ccc;
	border-radius: 6px;
	overflow: hidden;
}

.upload-placeholder {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 100%;
	height: 100%;
	background: #fafafa;
}

.upload-text {
	color: #999;
	font-size: 14px;
}

.uploaded-image {
	width: 100%;
	height: 100%;
}

.multi-upload-area {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
}

.upload-item {
	width: 100px;
	height: 100px;
	border: 1px dashed #ccc;
	border-radius: 6px;
	overflow: hidden;
}

.upload-placeholder.small,
.uploaded-image.small {
	width: 100%;
	height: 100%;
}

.upload-text.small {
	font-size: 28px;
}

.publish-button {
	background-color: #2563eb;
	color: white;
	font-size: 16px;
	border-radius: 6px;
}

.package-dialog {
	position: fixed;
	inset: 0;
	z-index: 999;
}

.dialog-mask {
	position: absolute;
	inset: 0;
	background: rgba(0, 0, 0, 0.45);
}

.dialog-content {
	position: absolute;
	left: 20px;
	right: 20px;
	top: 10%;
	background: #fff;
	border-radius: 12px;
	overflow: hidden;
}

.dialog-header,
.dialog-footer {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 16px;
}

.dialog-title {
	font-size: 16px;
	font-weight: bold;
}

.dialog-close {
	font-size: 22px;
	color: #999;
}

.dialog-body {
	max-height: 420px;
	padding: 0 16px 16px;
	overflow: auto;
}

.loading-text,
.empty-text {
	text-align: center;
	color: #999;
	padding: 24px 0;
}

.package-list {
	display: flex;
	flex-direction: column;
	gap: 12px;
}

.package-item {
	display: flex;
	align-items: center;
	padding: 12px;
	border: 1px solid #eee;
	border-radius: 8px;
}

.package-radio {
	margin-right: 10px;
}

.radio-circle {
	width: 18px;
	height: 18px;
	border-radius: 9px;
	border: 2px solid #d1d5db;
}

.radio-circle.active {
	border-color: #2563eb;
	background: #2563eb;
}

.package-info {
	flex: 1;
	display: flex;
	flex-direction: column;
}

.package-title {
	font-size: 15px;
	color: #111827;
}

.package-price {
	margin-top: 4px;
	font-size: 13px;
	color: #2563eb;
}

.package-cover {
	width: 54px;
	height: 54px;
	border-radius: 8px;
	background: #f3f4f6;
}

.package-cover.placeholder {
	background: #f3f4f6;
}

.dialog-button {
	flex: 1;
	margin: 0 6px;
}

.dialog-button.cancel {
	background: #e5e7eb;
	color: #111827;
}

.dialog-button.confirm {
	background: #2563eb;
	color: #fff;
}
</style>
