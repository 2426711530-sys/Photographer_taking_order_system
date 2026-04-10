<template>
	<view class="container">
		<!-- 页面标题 -->
		<view class="page-header">
			<text class="page-title">添加套餐</text>
		</view>

		<!-- 表单内容 -->
		<view class="form-container">
			<!-- 套餐标题 -->
			<view class="form-item">
				<text class="form-label">套餐标题 *</text>
				<input 
					class="form-input" 
					v-model="packageForm.title" 
					placeholder="请输入套餐标题"
					maxlength="255"
				/>
			</view>

			<!-- 套餐价格 -->
			<view class="form-item price-item">
				<view class="price-group">
					<text class="form-label">套餐价格 *</text>
					<input 
						class="form-input price-input" 
						v-model="packageForm.price" 
						type="number"
						placeholder="请输入价格"
						step="0.01"
					/>
				</view>
				<view class="price-group">
					<text class="form-label">原价（选填）</text>
					<input 
						class="form-input price-input" 
						v-model="packageForm.originalPrice" 
						type="number"
						placeholder="请输入原价"
						step="0.01"
					/>
				</view>
			</view>

			<!-- 人数设置 -->
			<view class="form-item people-item">
				<view class="people-group">
					<text class="form-label">最低人数 *</text>
					<input 
						class="form-input people-input" 
						v-model="packageForm.minPeople" 
						type="number"
						placeholder="最低1人"
						min="1"
					/>
				</view>
				<view class="people-group">
					<text class="form-label">最高人数（选填）</text>
					<input 
						class="form-input people-input" 
						v-model="packageForm.maxPeople" 
						type="number"
						placeholder="不填表示无限制"
						min="1"
					/>
				</view>
			</view>

			<!-- 有效期 -->
			<view class="form-item">
				<text class="form-label">有效期（天，选填）</text>
				<input 
					class="form-input" 
					v-model="packageForm.validDays" 
					type="number"
					placeholder="不填表示永久有效"
					min="1"
				/>
			</view>

			<!-- 标签 -->
			<view class="form-item">
				<text class="form-label">标签（选填）</text>
				<input 
					class="form-input" 
					v-model="packageForm.tags" 
					placeholder="请输入标签，用逗号分隔"
				/>
			</view>

			<!-- 封面图片 -->
			<view class="form-item">
				<text class="form-label">封面图片 *</text>
				<view class="cover-image-upload" @click="chooseCoverImage">
					<image 
						v-if="coverImage.url" 
						:src="coverImage.url" 
						class="cover-image"
						mode="aspectFill"
					/>
					<view v-else class="upload-placeholder">
						<text class="upload-text">+ 选择封面图片</text>
					</view>
				</view>
			</view>

			<!-- 客片图片 -->
			<view class="form-item">
				<text class="form-label">客片图片（选填）</text>
				<view class="images-upload">
					<view class="image-list">
						<view 
							class="image-item" 
							v-for="(image, index) in imageList" 
							:key="index"
						>
							<image 
								:src="image.url" 
								class="uploaded-image"
								mode="aspectFill"
							/>
							<view class="delete-btn" @click="deleteImage(index)">×</view>
						</view>
						<view class="add-image-btn" @click="chooseImages" v-if="imageList.length < 9">
							<text class="add-text">+</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 套餐详情描述 -->
			<view class="form-item">
				<text class="form-label">套餐详情描述 *</text>
				<textarea 
					class="form-textarea" 
					v-model="packageForm.description" 
					placeholder="请输入套餐的详细描述，包含服务内容、拍摄流程等"
					maxlength="2000"
				/>
			</view>

			<!-- 状态设置 -->
			<view class="form-item">
				<text class="form-label">套餐状态</text>
				<view class="status-group">
					<view 
						class="status-item" 
						:class="{ active: packageForm.status === 0 }"
						@click="packageForm.status = 0"
					>
						<text>草稿</text>
					</view>
					<view 
						class="status-item" 
						:class="{ active: packageForm.status === 1 }"
						@click="packageForm.status = 1"
					>
						<text>上架</text>
					</view>
					<view 
						class="status-item" 
						:class="{ active: packageForm.status === 2 }"
						@click="packageForm.status = 2"
					>
						<text>下架</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 提交按钮 -->
		<view class="submit-btn" @click="submitPackage">
			<text class="submit-text">{{ isEdit ? '保存修改' : '发布套餐' }}</text>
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
			isEdit: false,
			packageId: null,
			packageForm: {
				title: '',
				price: '',
				originalPrice: '',
				minPeople: 1,
				maxPeople: '',
				validDays: '',
				tags: '',
				description: '',
				status: 0,
				sortOrder: 0
			},
			coverImage: {
				url: '',
				originalFilename: '',
				storagePath: '',
				fileSize: 0,
				width: 0,
				height: 0,
				format: '',
				hash: '',
				orderNum: 0
			},
			imageList: []
		};
	},
	
	onLoad(options) {
		if (options.id) {
			this.isEdit = true;
			this.packageId = options.id;
			uni.setNavigationBarTitle({
				title: '编辑套餐'
			});
			this.fetchPackageDetails(options.id);
		} else {
			uni.setNavigationBarTitle({
				title: '添加套餐'
			});
		}
	},

	methods: {
		// 获取套餐详情
		async fetchPackageDetails(id) {
			uni.showLoading({ title: '加载中...' });
			try {
				const res = await request({
					url: `/client/packages/${id}`,
					method: 'GET'
				});
				
				if (res.data.code === 200) {
					const data = res.data.data;
					this.packageForm = {
						title: data.title,
						price: data.price,
						originalPrice: data.originalPrice,
						minPeople: data.minPeople,
						maxPeople: data.maxPeople,
						validDays: data.validDays,
						tags: data.tags,
						description: data.description,
						status: data.status,
						sortOrder: data.sortOrder || 0
					};
					
					if (data.coverImage) {
						this.coverImage = data.coverImage;
					}
					
					if (data.imageList) {
						this.imageList = data.imageList;
					}
				} else {
					uni.showToast({
						title: res.data.message || '获取详情失败',
						icon: 'none'
					});
				}
			} catch (e) {
				console.error('获取详情出错', e);
				uni.showToast({
					title: '网络错误',
					icon: 'none'
				});
			} finally {
				uni.hideLoading();
			}
		},

		// 选择封面图片
		chooseCoverImage() {
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					const filePath = res.tempFilePaths[0];
					// 立即回显
					this.coverImage.url = filePath;
					
					this.compressAndUpload(filePath, 'package/covers', (data) => {
                        const localUrl = this.coverImage.url;
                        const serverUrl = data.url;
						this.coverImage = data;
                        this.coverImage._remoteUrl = serverUrl;
                        this.coverImage.url = localUrl;

						uni.showToast({ title: '上传成功', icon: 'success' });

                        pollImageAvailability(serverUrl).then(() => {
                            this.coverImage.url = serverUrl;
                        }).catch(() => {});
					}, (err) => {
						uni.showToast({ title: '上传失败: ' + err, icon: 'none' });
					});
				}
			});
		},
		
		// 选择客片图片
		chooseImages() {
			const remainingCount = 9 - this.imageList.length;
			uni.chooseImage({
				count: remainingCount,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					res.tempFilePaths.forEach(filePath => {
						// 立即回显：创建一个临时对象
						const tempItem = { url: filePath, _loading: true };
						this.imageList.push(tempItem);
						
						this.compressAndUpload(filePath, 'package/images', (data) => {
							// 找到临时对象并替换
							const index = this.imageList.indexOf(tempItem);
							if (index !== -1) {
                                const serverUrl = data.url;
                                const newItem = { ...data, _remoteUrl: serverUrl, url: filePath }; // 保持本地路径
								this.imageList.splice(index, 1, newItem);

                                pollImageAvailability(serverUrl).then(() => {
                                    // 找到当前项（可能索引变了，最好用对象引用或再次查找）
                                    // 但 splice 替换后，对象引用变了。
                                    // 我们可以直接修改 newItem，因为它是响应式的（在 splice 后）
                                    // 或者重新查找
                                    const currentIdx = this.imageList.indexOf(newItem);
                                    if (currentIdx !== -1) {
                                        this.imageList[currentIdx].url = serverUrl;
                                    }
                                }).catch(() => {});
							}
						}, (err) => {
							// 失败则移除
							const index = this.imageList.indexOf(tempItem);
							if (index !== -1) {
								this.imageList.splice(index, 1);
							}
							uni.showToast({ title: '部分图片上传失败', icon: 'none' });
						});
					});
				}
			});
		},
		
		// 压缩并上传通用方法
		compressAndUpload(filePath, folder, successCallback, failCallback) {
			uni.showLoading({ title: '处理中...' });
			
			const upload = (path) => {
				const config = getCurrentEnvConfig();
				uni.uploadFile({
					url: config.baseUrl + '/upload/',
					filePath: path,
					name: 'fill',
					formData: { folder: folder },
					success: (res) => {
						try {
							const data = JSON.parse(res.data);
							if (data.code === 200) {
								successCallback(data.data);
							} else {
								if (failCallback) failCallback(data.message || '服务端错误');
							}
						} catch (e) {
							if (failCallback) failCallback('解析失败');
						}
					},
					fail: (err) => {
						if (failCallback) failCallback(err.errMsg || '网络错误');
					},
					complete: () => {
						uni.hideLoading();
					}
				});
			};

			// 调用压缩接口
			uni.compressImage({
				src: filePath,
				quality: 80,
				success: (res) => {
					console.log('压缩成功', res.tempFilePath);
					upload(res.tempFilePath);
				},
				fail: (err) => {
					console.error('压缩失败，使用原图', err);
					upload(filePath);
				}
			});
		},
		
		// 删除图片
		deleteImage(index) {
			this.imageList.splice(index, 1);
		},
		
		// 提交套餐
		async submitPackage() {
			// 表单验证
			if (!this.packageForm.title.trim()) {
				uni.showToast({
					title: '请输入套餐标题',
					icon: 'none'
				});
				return;
			}
			
			if (!this.packageForm.price || this.packageForm.price < 0) {
				uni.showToast({
					title: '请输入有效的套餐价格',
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
			
			if (!this.packageForm.description.trim()) {
				uni.showToast({
					title: '请输入套餐详情描述',
					icon: 'none'
				});
				return;
			}
			
			// 构建提交数据
            const coverImageSubmit = { ...this.coverImage };
            if (coverImageSubmit._remoteUrl) {
                coverImageSubmit.url = coverImageSubmit._remoteUrl;
            }

            const imageListSubmit = this.imageList.map(img => {
                if (img._remoteUrl) {
                    return { ...img, url: img._remoteUrl };
                }
                return img;
            });

			const submitData = {
				...this.packageForm,
				price: parseFloat(this.packageForm.price),
				originalPrice: this.packageForm.originalPrice ? parseFloat(this.packageForm.originalPrice) : null,
				minPeople: parseInt(this.packageForm.minPeople),
				maxPeople: this.packageForm.maxPeople ? parseInt(this.packageForm.maxPeople) : null,
				validDays: this.packageForm.validDays ? parseInt(this.packageForm.validDays) : null,
				coverImage: coverImageSubmit,
				imageList: imageListSubmit
			};
			
			if (this.isEdit) {
				submitData.id = this.packageId;
			}
			
			uni.showLoading({
				title: this.isEdit ? '保存中...' : '发布中...'
			});
			
			try {
				const url = this.isEdit ? '/client/packages/' : '/client/packages/';
				const method = this.isEdit ? 'PUT' : 'POST';
				
				const res = await request({
					url: url,
					method: method,
					data: submitData
				});
				
				if (res.data.code === 200) {
					uni.showToast({
						title: this.isEdit ? '保存成功' : '套餐发布成功',
						icon: 'success',
						duration: 2000
					});
					
					setTimeout(() => {
						uni.navigateBack();
					}, 2000);
				} else {
					uni.showToast({
						title: res.data.message || (this.isEdit ? '保存失败' : '发布失败'),
						icon: 'none'
					});
				}
			} catch (error) {
				console.error(this.isEdit ? '套餐保存失败:' : '套餐发布失败:', error);
				uni.showToast({
					title: '网络请求失败',
					icon: 'none'
				});
			} finally {
				uni.hideLoading();
			}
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

.page-header {
	background-color: white;
	padding: 20px 15px;
	border-bottom: 1px solid #eee;
}

.page-title {
	font-size: 20px;
	font-weight: bold;
	color: #333;
}

.form-container {
	background-color: white;
	margin: 10px;
	border-radius: 8px;
	padding: 15px;
}

.form-item {
	margin-bottom: 20px;
}

.form-label {
	display: block;
	font-size: 14px;
	color: #333;
	margin-bottom: 8px;
	font-weight: 500;
}

.form-input {
	width: 100%;
	padding: 12px;
	border: 1px solid #ddd;
	border-radius: 6px;
	font-size: 14px;
	background-color: #fff;
}

.form-textarea {
	width: 100%;
	min-height: 120px;
	padding: 12px;
	border: 1px solid #ddd;
	border-radius: 6px;
	font-size: 14px;
	background-color: #fff;
	resize: vertical;
}

.status-group {
	display: flex;
	gap: 15px;
}

.status-item {
	flex: 1;
	height: 40px;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 1px solid #ddd;
	border-radius: 6px;
	font-size: 14px;
	color: #666;
	background-color: #fff;
	transition: all 0.3s;
}

.status-item.active {
	background-color: #e6f2ff;
	border-color: #007AFF;
	color: #007AFF;
	font-weight: 500;
}

.price-item, .people-item {
	display: flex;
	gap: 15px;
}

.price-group, .people-group {
	flex: 1;
}

.price-input, .people-input {
	width: 100%;
	padding: 12px;
	border: 1px solid #ddd;
	border-radius: 6px;
	font-size: 14px;
	background-color: #fff;
}

.cover-image-upload {
	width: 120px;
	height: 120px;
	border: 2px dashed #ddd;
	border-radius: 8px;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #fafafa;
}

.cover-image {
	width: 100%;
	height: 100%;
	border-radius: 8px;
}

.upload-placeholder {
	text-align: center;
}

.upload-text {
	color: #999;
	font-size: 14px;
}

.images-upload {
	margin-top: 10px;
}

.image-list {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
}

.image-item {
	position: relative;
	width: 80px;
	height: 80px;
}

.uploaded-image {
	width: 100%;
	height: 100%;
	border-radius: 6px;
}

.delete-btn {
	position: absolute;
	top: -8px;
	right: -8px;
	width: 20px;
	height: 20px;
	background-color: #ff4444;
	color: white;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 16px;
	font-weight: bold;
}

.add-image-btn {
	width: 80px;
	height: 80px;
	border: 2px dashed #ddd;
	border-radius: 6px;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #fafafa;
}

.add-text {
	color: #999;
	font-size: 24px;
}

.submit-btn {
	margin: 20px 15px;
	background-color: #007AFF;
	padding: 15px;
	border-radius: 8px;
	text-align: center;
}

.submit-text {
	color: white;
	font-size: 16px;
	font-weight: 500;
}
</style>