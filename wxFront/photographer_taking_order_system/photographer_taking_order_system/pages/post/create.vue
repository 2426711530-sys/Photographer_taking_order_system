<template>
	<view class="container">
		<view class="header">
			<text class="title">发布帖子</text>
		</view>
		
		<view class="form-container">
			<!-- 帖子标题 -->
			<view class="form-item">
				<text class="label">帖子标题</text>
				<input class="input" v-model="postData.title" placeholder="请输入帖子标题" />
			</view>
			
			<!-- 帖子描述 -->
			<view class="form-item">
				<text class="label">帖子描述</text>
				<textarea class="textarea" v-model="postData.description" placeholder="请输入帖子描述" />
			</view>
			
			<!-- 标签 -->
			<view class="form-item">
				<text class="label">标签</text>
				<input class="input" v-model="postData.tags" placeholder="请输入标签，多个标签用逗号分隔" />
			</view>
			
			<!-- 拍摄地点 -->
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
			
			<!-- 封面图片上传 -->
			<view class="form-item">
				<text class="label">封面图片</text>
				<view class="upload-area" @click="uploadCoverImage">
					<view v-if="!coverImage.url" class="upload-placeholder">
						<text class="upload-text">点击上传封面图片</text>
					</view>
					<image v-else :src="coverImage.url" class="uploaded-image" mode="aspectFill" />
				</view>
			</view>
			
			<!-- 内容图片上传 -->
			<view class="form-item">
				<text class="label">内容图片</text>
				<view class="multi-upload-area">
					<view 
						class="upload-item" 
						v-for="(image, index) in contentImages" 
						:key="index"
						@click="uploadContentImage(index)">
						<view v-if="!image.url" class="upload-placeholder small">
							<text class="upload-text small">+</text>
						</view>
						<image v-else :src="image.url" class="uploaded-image small" mode="aspectFill" />
					</view>
					
					<!-- 添加图片按钮 -->
					<view class="upload-item" @click="addContentImageSlot">
						<view class="upload-placeholder small">
							<text class="upload-text small">+</text>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 绑定套餐 -->
			<view class="form-item">
				<text class="label">绑定套餐</text>
				<view class="package-bind-area" @click="showPackageDialog">
					<text class="package-bind-text">{{ selectedPackage ? selectedPackage.title : '点击选择套餐（可选）' }}</text>
					<text class="package-bind-arrow">></text>
				</view>
			</view>
			
			<!-- 发布按钮 -->
			<button class="publish-button" @click="publishPost">发布</button>
		</view>
	</view>
	
	<!-- 套餐选择弹窗 -->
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
						@click="selectPackage(pkg)">
						<view class="package-radio">
							<view class="radio-circle" :class="{ active: selectedPackage && selectedPackage.id === pkg.id }"></view>
						</view>
						<view class="package-info">
							<text class="package-title">{{ pkg.title }}</text>
							<text class="package-price">¥{{ pkg.price }}</text>
						</view>
						<!-- 套餐封面图，显示在右侧 -->
						<image 
							class="package-cover" 
							v-if="pkg.coverImage" 
							:src="pkg.coverImage" 
							mode="aspectFill"/>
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
	data() {
		return {
			postData: {
				title: '',
				description: '',
				tags: '',
				location: ''
			},
			coverImage: {
				url: ''
			},
			contentImages: [
				{ url: '' }
			],
			// 套餐相关数据
			showPackageModal: false,
			packageList: [],
			selectedPackage: null,
			packageLoading: false
		}
	},
	methods: {
		// 获取当前位置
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
					this.postData.location = res.data.data;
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

		// 上传封面图片
		uploadCoverImage() {
			const _this = this;
			uni.chooseImage({
				count: 1,
				success: function (res) {
					// 立即回显本地图片
					const tempFilePaths = res.tempFilePaths;
					_this.coverImage.url = tempFilePaths[0];

					uni.showLoading({
						title: '压缩上传中...'
					});
					
					// 尝试压缩图片
					uni.compressImage({
						src: tempFilePaths[0],
						quality: 80, // 压缩质量
						success: (compressRes) => {
							console.log('压缩成功', compressRes.tempFilePath);
							_this.doUpload(compressRes.tempFilePath, 'covers', (data) => {
                                // 保存服务端数据，但暂时保留本地URL用于显示
                                const localUrl = _this.coverImage.url;
                                const serverUrl = data.url;
								_this.coverImage = data;
                                _this.coverImage._remoteUrl = serverUrl; // 备份远程地址
                                _this.coverImage.url = localUrl; // 保持本地回显

                                // 轮询检测
                                pollImageAvailability(serverUrl).then(() => {
                                    _this.coverImage.url = serverUrl;
                                }).catch(e => {
                                    console.warn('封面图轮询失败', e);
                                });
							});
						},
						fail: (err) => {
							console.error('压缩失败，使用原图上传', err);
							_this.doUpload(tempFilePaths[0], 'covers', (data) => {
								const localUrl = _this.coverImage.url;
                                const serverUrl = data.url;
								_this.coverImage = data;
                                _this.coverImage._remoteUrl = serverUrl;
                                _this.coverImage.url = localUrl;

                                pollImageAvailability(serverUrl).then(() => {
                                    _this.coverImage.url = serverUrl;
                                });
							});
						}
					});
				}
			});
		},
		
		// 上传内容图片
		uploadContentImage(index) {
			const _this = this;
			uni.chooseImage({
				count: 1,
				success: function (res) {
					// 立即回显本地图片
					const tempFilePaths = res.tempFilePaths;
					// 确保对象存在
					if (!_this.contentImages[index]) {
						_this.contentImages[index] = { url: '' };
					}
					_this.contentImages[index].url = tempFilePaths[0];

					uni.showLoading({
						title: '压缩上传中...'
					});
					
					// 尝试压缩图片
					uni.compressImage({
						src: tempFilePaths[0],
						quality: 80,
						success: (compressRes) => {
							console.log('压缩成功', compressRes.tempFilePath);
							_this.doUpload(compressRes.tempFilePath, 'contents', (data) => {
                                const localUrl = _this.contentImages[index].url;
                                const serverUrl = data.url;
                                // 替换数据
                                const newItem = { ...data, _remoteUrl: serverUrl, url: localUrl };
								_this.contentImages.splice(index, 1, newItem);
                                
                                pollImageAvailability(serverUrl).then(() => {
                                    // 更新为远程URL
                                    if (_this.contentImages[index]) {
                                        _this.contentImages[index].url = serverUrl;
                                    }
                                });
							});
						},
						fail: (err) => {
							console.error('压缩失败，使用原图上传', err);
							_this.doUpload(tempFilePaths[0], 'contents', (data) => {
                                const localUrl = _this.contentImages[index].url;
                                const serverUrl = data.url;
                                const newItem = { ...data, _remoteUrl: serverUrl, url: localUrl };
								_this.contentImages.splice(index, 1, newItem);

                                pollImageAvailability(serverUrl).then(() => {
                                    if (_this.contentImages[index]) {
                                        _this.contentImages[index].url = serverUrl;
                                    }
                                });
							});
						}
					});
				}
			});
		},

		// 通用上传方法
		doUpload(filePath, folder, callback) {
			// 获取当前环境配置
			const config = getCurrentEnvConfig();
			const baseUrl = config.baseUrl;
			
			uni.uploadFile({
				url: baseUrl + '/upload/',
				filePath: filePath,
				name: 'fill',
				formData: {
					folder: folder
				},
				success: (uploadFileRes) => {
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
				fail: (err) => {
					console.error('上传失败:', err);
					uni.showToast({
						title: '上传失败: ' + (err.errMsg || '未知错误'),
						icon: 'none'
					});
				},
				complete: () => {
					uni.hideLoading();
				}
			});
		},
		
		// 添加内容图片槽位
		addContentImageSlot() {
			this.contentImages.push({ url: '' });
		},
		
		// 显示套餐选择弹窗
		showPackageDialog() {
			console.log('显示套餐选择弹窗');
			
			// 检查是否已登录
			const token = uni.getStorageSync('token');
			if (!token) {
				console.log('用户未登录，显示提示');
				uni.showToast({
					title: '请先登录',
					icon: 'none',
					duration: 2000
				});
				// 可以跳转到登录页面
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/index/index'
					});
				}, 2000);
				return;
			}
			
			this.showPackageModal = true;
			
			// 先测试基础网络连接
			this.testNetworkConnection();
			
			// 然后加载套餐列表
			this.loadPackages();
		},
		
		// 测试网络连接
		async testNetworkConnection() {
			console.log('测试网络连接...');
			try {
				const config = getCurrentEnvConfig();
				console.log('当前环境配置:', config);
				
				// 测试基础连接
				const testRes = await request({
					url: '/client/post/detail/1',
					method: 'GET'
				});
				
				console.log('网络连接测试响应:', testRes);
				
				if (testRes.data && testRes.data.code === 200) {
					console.log('网络连接正常');
				} else {
					console.log('网络连接异常:', testRes.data?.message);
				}
			} catch (error) {
				console.error('网络连接测试失败:', error);
			}
			
			// 同时测试直接uni.request
			console.log('测试直接uni.request...');
			uni.request({
				url: 'http://localhost:8080/client/packages/my',
				method: 'GET',
				success: (res) => {
					console.log('直接uni.request成功:', res);
				},
				fail: (err) => {
					console.error('直接uni.request失败:', err);
				}
			});
		},
		
		// 关闭套餐选择弹窗
		closePackageDialog() {
			this.showPackageModal = false;
		},
		
		// 加载套餐列表
		async loadPackages() {
			if (this.packageLoading) {
				console.log('套餐加载中，跳过重复请求');
				return;
			}
			
			console.log('开始加载套餐列表...');
			this.packageLoading = true;
			
			try {
				console.log('发送请求到 /client/packages/my');
				
				// 使用request工具，它会自动添加认证头
				const res = await request({
					url: '/client/packages/my',
					method: 'GET'
				});
				
				console.log('套餐列表响应:', res);
				
				if (res.data) {
					if (res.data.code === 200) {
						this.packageList = res.data.data || [];
						console.log('套餐列表加载成功，共', this.packageList.length, '个套餐');
					} else if (res.data.code === 400) {
						// 没有摄影师权限的情况
						this.packageList = [];
						console.log('没有摄影师权限');
						uni.showToast({
							title: res.data.message || '您没有绑定摄影师身份',
							icon: 'none'
						});
					} else {
						console.log('加载套餐失败，错误码:', res.data.code);
						uni.showToast({
							title: res.data.message || '加载套餐失败',
							icon: 'none'
						});
					}
				} else {
					console.log('响应数据为空');
					uni.showToast({
						title: '响应数据为空',
						icon: 'none'
					});
				}
			} catch (error) {
				console.error('加载套餐失败:', error);
				
				// 更详细的错误处理
				if (error.errMsg && error.errMsg.includes('401')) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 2000
					});
					// 2秒后跳转到登录页面
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/index/index'
						});
					}, 2000);
				} else if (error.message && error.message.includes('401')) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 2000
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/index/index'
						});
					}, 2000);
				} else {
					uni.showToast({
						title: '网络错误: ' + (error.message || '未知错误'),
						icon: 'none'
					});
				}
			} finally {
				this.packageLoading = false;
				console.log('套餐列表加载完成');
			}
		},
		
		// 选择套餐
		selectPackage(pkg) {
			this.selectedPackage = pkg;
		},
		
		// 确认套餐选择
		confirmPackageSelection() {
			this.closePackageDialog();
		},
		
		// 发布帖子
		publishPost() {
			if (!this.postData.title) {
				uni.showToast({
					title: '请输入帖子标题',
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
			
			// 过滤掉空的内容图片
			const imageList = this.contentImages.filter(image => image.url).map(img => {
                // 如果存在 _remoteUrl，说明正在显示本地预览但已有服务端数据，提交时应使用服务端URL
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

            // 处理封面图
            const coverImageSubmit = { ...this.coverImage };
            if (coverImageSubmit._remoteUrl) {
                coverImageSubmit.url = coverImageSubmit._remoteUrl;
            }
			
			// 构造请求数据
			const requestData = {
				title: this.postData.title,
				description: this.postData.description,
				tags: this.postData.tags,
				location: this.postData.location,
				coverImage: coverImageSubmit,
				imageList: imageList,
				packageId: this.selectedPackage ? this.selectedPackage.id : null
			};
			
			// 发送请求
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
					
					// 返回上一页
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
					title: '发布失败: ' + (err.message || '未知错误'),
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

.input {
	width: 100%;
	height: 40px;
	border: 1px solid #ddd;
	border-radius: 4px;
	padding: 0 10px;
	font-size: 14px;
	background-color: #fff;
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
	height: 40px;
	padding: 0 15px;
	background-color: #f0f0f0;
	border-radius: 4px;
	font-size: 14px;
	color: #333;
}

.location-icon {
	margin-right: 4px;
}

.textarea {
	width: 100%;
	height: 100px;
	border: 1px solid #ddd;
	border-radius: 5px;
	padding: 10px;
	box-sizing: border-box;
	resize: none;
}

.upload-area {
	width: 100%;
	height: 150px;
	border: 1px dashed #ddd;
	border-radius: 5px;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #fafafa;
}

.upload-placeholder {
	display: flex;
	align-items: center;
	justify-content: center;
}

.upload-text {
	color: #999;
	font-size: 16px;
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
	width: 80px;
	height: 80px;
	border: 1px dashed #ddd;
	border-radius: 5px;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #fafafa;
}

.upload-item.small {
	width: 80px;
	height: 80px;
}

.upload-placeholder.small {
	width: 100%;
	height: 100%;
}

.upload-text.small {
	font-size: 30px;
}

.uploaded-image.small {
	width: 100%;
	height: 100%;
}

/* 绑定套餐样式 */
.package-bind-area {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 15px;
	background-color: #f8f8f8;
	border-radius: 5px;
	border: 1px solid #ddd;
}

.package-bind-text {
	font-size: 14px;
	color: #333;
}

.package-bind-arrow {
	font-size: 16px;
	color: #999;
}

/* 套餐选择弹窗样式 */
.package-dialog {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 1000;
}

.dialog-mask {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
}

.dialog-content {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	width: 80%;
	max-width: 400px;
	background-color: white;
	border-radius: 10px;
	overflow: hidden;
}

.dialog-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 15px 20px;
	border-bottom: 1px solid #eee;
}

.dialog-title {
	font-size: 18px;
	font-weight: bold;
	color: #333;
}

.dialog-close {
	font-size: 24px;
	color: #999;
	cursor: pointer;
}

.dialog-body {
	padding: 20px;
	max-height: 300px;
	overflow-y: auto;
}

.loading-text,
.empty-text {
	text-align: center;
	color: #999;
	font-size: 14px;
	padding: 20px;
}

.package-list {
	display: flex;
	flex-direction: column;
	gap: 10px;
}

.package-item {
	display: flex;
	align-items: center;
	padding: 12px;
	border: 1px solid #eee;
	border-radius: 5px;
	cursor: pointer;
}

.package-item:active {
	background-color: #f5f5f5;
}

.package-radio {
	margin-right: 12px;
}

.radio-circle {
	width: 20px;
	height: 20px;
	border: 2px solid #ddd;
	border-radius: 50%;
	position: relative;
}

.radio-circle.active {
	border-color: #007aff;
}

.radio-circle.active::after {
	content: '';
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	width: 10px;
	height: 10px;
	background-color: #007aff;
	border-radius: 50%;
}

.package-info {
    flex: 1;
}

.package-title {
	display: block;
	font-size: 16px;
	color: #333;
	margin-bottom: 4px;
}

.package-price {
    display: block;
    font-size: 14px;
    color: #ff6b35;
    font-weight: bold;
}

/* 套餐封面图显示在右侧 */
.package-cover {
    width: 60px;
    height: 60px;
    border-radius: 6px;
    margin-left: 12px;
    background-color: #f0f0f0;
}

.package-cover.placeholder {
    display: block;
}

.dialog-footer {
	display: flex;
	border-top: 1px solid #eee;
}

.dialog-button {
	flex: 1;
	padding: 15px;
	border: none;
	background: none;
	font-size: 16px;
	cursor: pointer;
}

.dialog-button.cancel {
	color: #999;
	border-right: 1px solid #eee;
}

.dialog-button.confirm {
	color: #007aff;
	font-weight: bold;
}

.publish-button {
	width: 100%;
	height: 45px;
	background-color: #007AFF;
	color: white;
	border: none;
	border-radius: 5px;
	font-size: 16px;
	font-weight: bold;
}
</style>