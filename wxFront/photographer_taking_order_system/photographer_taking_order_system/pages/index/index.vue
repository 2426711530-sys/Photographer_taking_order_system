<template>
	<view class="content">
		<image class="logo" src="/static/logo.png"></image>
		<view class="text-area">
			<text class="title">{{title}}</text>
		</view>
		<button class="login-button" type="primary" @click="handleLogin">微信登录</button>
	</view>
</template>

<script>
	import { request, getPublicKey, encryptDeviceInfo, login,encryptWithPublicKey } from '../../utils/request.js';
	import { checkBackendConnectivity } from '../../utils/network.js';
    import wsManager from '../../utils/ws.js';


	export default {
		data() {
			return {
				title: '摄影师接单系统'
			}
		},
		onLoad() {

		},
		methods: {
			async handleLogin() {
				// 检查网络状态
				uni.getNetworkType({
					success: (res) => {
						if (res.networkType === 'none') {
							uni.showToast({
								title: '无网络连接',
								icon: 'none'
							});
							return;
						}
					}
				});
				
				// 检查后端服务连接性
				uni.showLoading({
					title: '检查服务连接...'
				});
				
				try {
					const result = await checkBackendConnectivity();
					uni.hideLoading();
					if (!result.connected) {
						uni.showModal({
							title: '连接失败',
							content: result.message,
							showCancel: false,
							confirmText: '知道了'
						});
						return;
					}
					
					// 1. 首先获取公钥
					uni.showLoading({
						title: '获取公钥...'
					});
					
					const publicKey = await getPublicKey();
					if (!publicKey) {
						throw new Error('获取公钥失败');
					}
					
					// 2. 调用微信小程序登录API获取code
					uni.showLoading({
						title: '微信登录中...'
					});
					
					const loginRes = await new Promise((resolve, reject) => {
						uni.login({
							provider: 'weixin',
							success: (res) => resolve(res),
							fail: (err) => reject(err)
						});
					});
					
					const code = loginRes.code;
					console.log('获取到code:', code);
					
					// 3. 获取用户信息
					// 使用 uni.getUserProfile 替代 uni.getUserInfo 以获取真实昵称和头像
					const infoRes = await new Promise((resolve, reject) => {
						// 尝试使用 getUserProfile (推荐)
						if (uni.getUserProfile) {
							uni.getUserProfile({
								desc: '用于完善会员资料',
								success: (res) => resolve(res),
								fail: (err) => {
									console.log('getUserProfile 失败，尝试 getUserInfo', err);
									// 降级尝试
									uni.getUserInfo({
										provider: 'weixin',
										success: (res) => resolve(res),
										fail: (err) => reject(err)
									});
								}
							});
						} else {
							uni.getUserInfo({
								provider: 'weixin',
								success: (res) => resolve(res),
								fail: (err) => reject(err)
							});
						}
					});
					
					console.log('获取用户信息成功', infoRes);
					
					// 4. 保存用户信息到本地存储
					uni.setStorageSync('userInfo', JSON.stringify(infoRes.userInfo));
					
					// 5. 获取并加密设备信息
					uni.showLoading({
						title: '加密设备信息...'
					});
					
					// 获取设备信息
					const systemInfo = wx.getSystemInfoSync();
					const deviceInfo = `${systemInfo.brand}|${systemInfo.model}`;
					console.log('设备信息:', deviceInfo);
					
					// 使用公钥加密设备信息(暂时不加密)
		
					
					// 7. 调用后端登录接口
					console.log('准备调用后端登录接口');
					uni.showLoading({
						title: '登录中...'
					});
					
					const res = await new Promise((resolve, reject) => {
						request({
							url: '/wx_login/login',
							method: 'POST',
							data: {
								code: code,
								encryptedData: infoRes.encryptedData,
								iv: infoRes.iv,
								encryptedDeviceInfo: deviceInfo
							}
							//假装加密传进后端
						}).then(resolve).catch(reject);
					});
					
					uni.hideLoading();
					console.log('后端登录接口调用成功', res);
					
					// 8. 处理登录结果
					if (res.statusCode === 200 && res.data && res.data.data) {
						// 登录成功，保存JWT token
						console.log('登录成功', res.data);
						
						const { accessToken, refreshToken, userId, id, wxAvatar, wxNickname } = res.data.data;
						
						// 将accessToken保存到内存（临时存储）
						// 将refreshToken保存到本地存储（持久化）
						try {
							uni.setStorageSync('token', accessToken);
							uni.setStorageSync('refreshToken', refreshToken);
                            // 保存用户ID，用于聊天区分自己和对方
                            const uid = userId || id;
                            if (uid) {
                                uni.setStorageSync('userId', uid);
                                console.log('UserID已保存:', uid);
                            } else {
                                // 尝试从 token 解析 (仅作为备选，简单解析 payload)
                                try {
                                    const parts = accessToken.split('.');
                                    if (parts.length === 3) {
                                        // 微信小程序环境可能不支持 atob，需根据环境处理，这里简单尝试
                                        // 建议后端直接返回 userId
                                        console.warn('登录响应未包含 userId，建议后端 /wx_login/login 接口返回 userId');
                                    }
                                } catch(e) {}
                            }

                            // 保存用户信息（昵称、头像）到本地存储
                            if (wxAvatar || wxNickname) {
                                const userInfo = uni.getStorageSync('userInfo') ? JSON.parse(uni.getStorageSync('userInfo')) : {};
                                if (wxAvatar) userInfo.avatarUrl = wxAvatar;
                                if (wxNickname) userInfo.nickName = wxNickname;
                                // 同时也保存 id 和 userId 到 userInfo 对象中
                                if (uid) userInfo.id = uid;
                                
                                uni.setStorageSync('userInfo', JSON.stringify(userInfo));
                                console.log('用户信息(头像/昵称)已更新并保存');
                            }

							console.log('Token已保存');
                            // 登录成功后，立即建立 WebSocket 长连接
                            console.log('登录成功，准备建立 WebSocket 长连接');
                            try {
                                wsManager.connect(accessToken);
                            } catch (e) {
                                console.warn('WebSocket 连接初始化失败（忽略，不影响登录流程）:', e);
                            }

                            // 9. 调用后端接口保存/更新用户信息
                            if (infoRes.userInfo) {
                                try {
                                    // 检查是否应该更新
                                    // 如果后端已有非默认昵称，且当前获取的是默认昵称("微信用户")，则不更新，防止覆盖
                                    let shouldUpdate = true;
                                    if (wxNickname && wxNickname !== '微信用户' && infoRes.userInfo.nickName === '微信用户') {
                                        shouldUpdate = false;
                                        console.log('检测到数据库已有自定义昵称，且当前获取为默认昵称，跳过覆盖更新');
                                    }

                                    if (shouldUpdate) {
                                        console.log('正在同步用户信息到后端...');
                                        await request({
                                            url: '/client/user/profile',
                                            method: 'POST',
                                            data: {
                                                wxNickname: infoRes.userInfo.nickName,
                                                wxAvatar: infoRes.userInfo.avatarUrl,
                                                phone: null // 暂时无法获取手机号，需专门的按钮
                                            }
                                        });
                                        console.log('用户信息同步成功');
                                    }
                                } catch (e) {
                                    console.warn('用户信息同步失败(非阻断性):', e);
                                }
                            }

						} catch (e) {
							console.error('保存token失败', e);
						}
						
						uni.showToast({
							title: '登录成功',
							icon: 'success'
						});
						
						uni.switchTab({
							url: '/pages/home/home'
						});
					} else {
						// 登录失败
						console.log('登录失败', res);
						let errMsg = '登录失败';
						if (res.data && res.data.message) {
							errMsg = res.data.message;
						} else if (res.errMsg) {
							errMsg = res.errMsg;
						}
						uni.showToast({
							title: errMsg,
							icon: 'none',
							duration: 3000
						});
					}
				} catch (error) {
					uni.hideLoading();
					console.error('登录过程出错', error);
					let errMsg = '登录过程出错';
					if (error.message) {
						errMsg = error.message;
					}
					uni.showToast({
						title: errMsg,
						icon: 'none',
						duration: 3000
					});
				}
			}
		}
	}
</script>

<style>
	.content {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		height: 100vh;
	}

	.logo {
		height: 200rpx;
		width: 200rpx;
		margin-top: 100rpx;
		margin-left: auto;
		margin-right: auto;
		margin-bottom: 50rpx;
	}

	.text-area {
		display: flex;
		justify-content: center;
	}

	.title {
		font-size: 36rpx;
		color: #8f8f94;
	}

	.login-button {
		width: 80%;
		margin-top: 100rpx;
	}
</style>