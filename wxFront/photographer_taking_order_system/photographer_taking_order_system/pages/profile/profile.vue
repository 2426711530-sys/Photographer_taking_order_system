<template>
	<view class="container">
		<view class="header">
			<view class="user-info">
				<!-- 替换原有的 avatar view 为 button -->
				<button 
					class="avatar-wrapper" 
					open-type="chooseAvatar" 
					@chooseavatar="onChooseAvatar"
				>
					<image :src="userData.wxAvatar || '/static/logo.png'" mode="aspectFill" class="avatar-img"></image>
					<view class="edit-hint">
						<text class="iconfont icon-camera"></text>
					</view>
				</button>
				
				<view class="user-details">
					<view class="name-row" @click="showNicknameEdit = true">
						<text class="username">{{ userData.wxNickname || '点击设置昵称' }}</text>
						<text class="edit-icon">✎</text>
					</view>
					<text class="user-id" v-if="userId">ID: {{ userId }}</text>
				</view>
			</view>
		</view>
		
		<!-- 昵称修改弹窗 -->
		<view class="modal-mask" v-if="showNicknameEdit" @click="showNicknameEdit = false">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text>修改昵称</text>
				</view>
				<view class="modal-body">
					<input 
						type="nickname" 
						class="nickname-input" 
						placeholder="请输入昵称" 
						v-model="tempNickname"
						@change="onNicknameChange"
					/>
				</view>
				<view class="modal-footer">
					<button class="modal-btn cancel" @click="showNicknameEdit = false">取消</button>
					<button class="modal-btn confirm" @click="confirmNickname">保存</button>
				</view>
			</view>
		</view>
		
		<view class="grid-container">
			<view class="grid-item" v-for="(item, index) in menuItems" :key="index" @click="handleMenuClick(item)">
				<view class="icon-box" :style="{ backgroundColor: item.color }">
					<!-- 这里可以使用图标图片，暂时用文字或颜色代替 -->
					<text class="icon-text">{{ item.iconText }}</text>
				</view>
				<text class="grid-text">{{ item.text }}</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { request } from '@/utils/request.js'
	import { getCurrentEnvConfig } from '@/utils/env.js';
	import { pollImageAvailability } from '@/utils/image-tools.js';

	export default {
		data() {
			return {
				userData: {
					wxAvatar: '',
					wxNickname: ''
				},
				userId: '',
				showNicknameEdit: false,
				tempNickname: '',
				menuItems: [
					{ text: '我的订单', path: '/pages/order/list', color: '#ff9800', iconText: '单' },
					{ text: '我的帖子', path: '/pages/post/my_posts', color: '#2196f3', iconText: '帖' },
					{ text: '我的接单', path: '/pages/order/photographer_orders', color: '#4caf50', iconText: '接' },
					{ text: '套餐管理', path: '/pages/package/list', color: '#9c27b0', iconText: '管' },
					{ text: '我的收藏', path: '', color: '#f44336', iconText: '藏' },
					{ text: '设置', path: '', color: '#607d8b', iconText: '设' },
					{ text: '帮助与反馈', path: '', color: '#795548', iconText: '帮' }
				]
			}
		},
		onShow() {
			this.fetchUserProfile()
			// 尝试从本地存储获取ID用于显示
			try {
				const userInfoStr = uni.getStorageSync('userInfo')
				if (userInfoStr) {
                    const userInfo = JSON.parse(userInfoStr)
					if (userInfo.id) {
						this.userId = userInfo.id
					}
                    // 优先显示本地缓存的头像和昵称，等待接口更新
                    if (userInfo.avatarUrl) {
                        this.userData.wxAvatar = userInfo.avatarUrl
                    }
                    if (userInfo.nickName) {
                        this.userData.wxNickname = userInfo.nickName
						this.tempNickname = userInfo.nickName
                    }
				}
			} catch (e) {}
		},
		methods: {
			// 处理头像选择
			onChooseAvatar(e) {
				const { avatarUrl } = e.detail
				// 立即回显
				this.userData.wxAvatar = avatarUrl;
				
				// 压缩并上传
				this.compressAndUploadAvatar(avatarUrl);
			},
			
			// 压缩并上传头像
			compressAndUploadAvatar(filePath) {
				uni.showLoading({ title: '处理中...' });
				
				uni.compressImage({
					src: filePath,
					quality: 80,
					success: (res) => {
						console.log('压缩成功', res.tempFilePath);
						this.uploadAvatar(res.tempFilePath);
					},
					fail: (err) => {
						console.error('压缩失败，使用原图', err);
						this.uploadAvatar(filePath);
					}
				});
			},
			
			// 上传头像
			uploadAvatar(filePath) {
				// uni.showLoading({ title: '更新头像...' }) // compressAndUploadAvatar 已显示 loading
				const config = getCurrentEnvConfig()
				
				uni.uploadFile({
					url: config.baseUrl + '/upload/',
					filePath: filePath,
					name: 'fill',
					formData: {
						folder: 'avatars'
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200) {
								const newAvatarUrl = data.data.url
								// 先保存到后端
								this.updateUserProfile({ wxAvatar: newAvatarUrl })
								
								// 轮询检测图片可用性
								pollImageAvailability(newAvatarUrl).then(() => {
									// 图片可用后，更新本地显示为远程地址
									this.userData.wxAvatar = newAvatarUrl
								}).catch(e => {
									console.warn('头像轮询失败，保留本地预览', e)
								})
							} else {
								uni.showToast({ title: '上传失败', icon: 'none' })
							}
						} catch (e) {
							console.error('解析响应失败', e)
							uni.showToast({ title: '上传异常', icon: 'none' })
						}
					},
					fail: (err) => {
						console.error('上传出错', err)
						uni.showToast({ title: '网络错误', icon: 'none' })
					},
					complete: () => {
						uni.hideLoading()
					}
				})
			},
			
			// 监听昵称输入（为了兼容 type="nickname" 的键盘选择）
			onNicknameChange(e) {
				this.tempNickname = e.detail.value
			},
			
			// 确认修改昵称
			confirmNickname() {
				if (!this.tempNickname.trim()) {
					uni.showToast({ title: '昵称不能为空', icon: 'none' })
					return
				}
				this.userData.wxNickname = this.tempNickname
				this.updateUserProfile({ wxNickname: this.tempNickname })
				this.showNicknameEdit = false
			},
			
			// 调用后端接口更新用户信息
			async updateUserProfile(updateData) {
				try {
					// 构造完整的DTO，因为接口是全量更新还是增量更新不确定，
					// 建议传当前完整数据，或者后端支持部分更新。
					// 根据 updateData 合并当前数据
					const payload = {
						wxAvatar: this.userData.wxAvatar,
						wxNickname: this.userData.wxNickname,
						phone: null, // 暂不支持手机号
						...updateData
					}
					
					await request({
						url: '/client/user/profile',
						method: 'POST',
						data: payload
					})
					
					// 更新本地缓存
					try {
						const userInfoStr = uni.getStorageSync('userInfo')
						let userInfo = userInfoStr ? JSON.parse(userInfoStr) : {}
						if (updateData.wxAvatar) userInfo.avatarUrl = updateData.wxAvatar
						if (updateData.wxNickname) userInfo.nickName = updateData.wxNickname
						uni.setStorageSync('userInfo', JSON.stringify(userInfo))
					} catch(e) {}
					
					uni.showToast({ title: '更新成功', icon: 'success' })
				} catch (e) {
					console.error('更新用户信息失败', e)
					uni.showToast({ title: '保存失败', icon: 'none' })
				}
			},

			async fetchUserProfile() {
				try {
					const res = await request({
						url: '/client/user/profile',
						method: 'GET'
					})
					if (res.statusCode === 200 && res.data && res.data.code === 200) {
						const data = res.data.data
						// 只有当数据有效时才覆盖
						if (data.wxAvatar) this.userData.wxAvatar = data.wxAvatar
						if (data.wxNickname) {
							this.userData.wxNickname = data.wxNickname
							this.tempNickname = data.wxNickname
						}
                        
                        // 更新本地缓存
                        try {
                            const userInfoStr = uni.getStorageSync('userInfo')
                            let userInfo = userInfoStr ? JSON.parse(userInfoStr) : {}
                            userInfo.avatarUrl = data.wxAvatar
                            userInfo.nickName = data.wxNickname
                            uni.setStorageSync('userInfo', JSON.stringify(userInfo))
                        } catch(e) {}
					}
				} catch (e) {
					console.error('获取用户信息失败', e)
				}
			},
			handleMenuClick(item) {
				if (item.path) {
					uni.navigateTo({
						url: item.path
					})
				} else {
					uni.showToast({
						title: '功能开发中',
						icon: 'none'
					})
				}
			}
		}
	}
</script>

<style>
	.container {
		display: flex;
		flex-direction: column;
		min-height: 100vh;
		background-color: #f5f5f5;
	}

	.header {
		background-color: #fff;
		padding: 40px 20px 30px;
		margin-bottom: 10px;
	}

	.user-info {
		display: flex;
		align-items: center;
	}

	.avatar {
		width: 70px;
		height: 70px;
		border-radius: 8px;
		overflow: hidden;
		margin-right: 15px;
		background-color: #eee;
	}

	.avatar image {
		width: 100%;
		height: 100%;
	}

	.user-details {
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.username {
		color: #333;
		font-size: 22px;
		font-weight: bold;
		margin-bottom: 5px;
	}

	.user-id {
		color: #999;
		font-size: 14px;
	}

	.grid-container {
		display: flex;
		flex-wrap: wrap;
		background-color: #fff;
		padding: 20px 10px;
	}

	.grid-item {
		width: 25%; /* 4个一行 */
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 25px;
	}

	.icon-box {
		width: 45px;
		height: 45px;
		border-radius: 12px;
		display: flex;
		justify-content: center;
		align-items: center;
		margin-bottom: 8px;
	}
	
	.icon-text {
		color: #fff;
		font-size: 20px;
		font-weight: bold;
	}

	.grid-text {
		font-size: 13px;
		color: #333;
	}

/* 添加新样式 */
.avatar-wrapper {
	padding: 0;
	margin: 0;
	background: none;
	border: none;
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	position: relative;
	overflow: hidden;
}

.avatar-wrapper::after {
	border: none;
}

.avatar-img {
	width: 100%;
	height: 100%;
	border-radius: 50%;
}

.edit-hint {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	background: rgba(0,0,0,0.3);
	height: 30rpx;
	display: flex;
	justify-content: center;
	align-items: center;
}

.name-row {
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.edit-icon {
	font-size: 28rpx;
	color: #fff;
	opacity: 0.8;
}

/* 弹窗样式 */
.modal-mask {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0,0,0,0.5);
	z-index: 999;
	display: flex;
	align-items: center;
	justify-content: center;
}

.modal-content {
	background: #fff;
	width: 600rpx;
	border-radius: 16rpx;
	overflow: hidden;
}

.modal-header {
	padding: 30rpx;
	text-align: center;
	font-weight: bold;
	border-bottom: 1rpx solid #eee;
}

.modal-body {
	padding: 40rpx 30rpx;
}

.nickname-input {
	border: 1rpx solid #ddd;
	height: 80rpx;
	padding: 0 20rpx;
	border-radius: 8rpx;
	font-size: 28rpx;
}

.modal-footer {
	display: flex;
	border-top: 1rpx solid #eee;
}

.modal-btn {
	flex: 1;
	background: #fff;
	border: none;
	border-radius: 0;
	font-size: 30rpx;
	line-height: 100rpx;
}

.modal-btn::after {
	border: none;
}

.modal-btn.confirm {
	color: #007aff;
	border-left: 1rpx solid #eee;
}

/* 原有样式调整 */
.user-info {
	/* 确保布局适应 */
}
</style>