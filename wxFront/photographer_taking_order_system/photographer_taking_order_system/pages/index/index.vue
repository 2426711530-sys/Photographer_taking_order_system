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

                            // 先保存用户ID，昵称头像后续以后端资料为准
                            const cachedUserInfo = uni.getStorageSync('userInfo') ? JSON.parse(uni.getStorageSync('userInfo')) : {};
                            if (uid) cachedUserInfo.id = uid;
                            uni.setStorageSync('userInfo', JSON.stringify(cachedUserInfo));
                            console.log('用户基础信息已更新并保存');

							console.log('Token已保存');
                            // 登录成功后，立即建立 WebSocket 长连接
                            console.log('登录成功，准备建立 WebSocket 长连接');
                            try {
                                wsManager.connect(accessToken);
                            } catch (e) {
                                console.warn('WebSocket 连接初始化失败（忽略，不影响登录流程）:', e);
                            }

                            // 9. 登录后以后端资料为准，只在后端资料缺失时回填微信资料，避免覆盖手动编辑内容
                            if (infoRes.userInfo) {
                                try {
                                    const profileRes = await request({
                                        url: '/client/user/profile',
                                        method: 'GET'
                                    });
                                    const profile = profileRes?.data?.data || {};
                                    const backendNickName = profile.wxNickName || '';
                                    const backendAvatar = profile.wxAvatar || '';
                                    const wechatNickName = infoRes.userInfo.nickName || '';
                                    const wechatAvatar = infoRes.userInfo.avatarUrl || '';

                                    const finalNickName = backendNickName || wechatNickName || wxNickname || '';
                                    const finalAvatar = backendAvatar || wechatAvatar || wxAvatar || '';

                                    if ((!backendNickName || !backendAvatar) && finalNickName) {
                                        console.log('检测到后端资料缺失，正在回填空字段...');
                                        await request({
                                            url: '/client/user/profile',
                                            method: 'POST',
                                            data: {
                                                wxNickName: finalNickName,
                                                wxAvatar: finalAvatar
                                            }
                                        });
                                    }

                                    const mergedUserInfo = uni.getStorageSync('userInfo') ? JSON.parse(uni.getStorageSync('userInfo')) : {};
                                    if (uid) mergedUserInfo.id = uid;
                                    if (finalNickName) {
                                        mergedUserInfo.nickName = finalNickName;
                                        mergedUserInfo.wxNickName = finalNickName;
                                        mergedUserInfo.wxNickname = finalNickName;
                                    }
                                    if (finalAvatar) {
                                        mergedUserInfo.avatarUrl = finalAvatar;
                                        mergedUserInfo.wxAvatar = finalAvatar;
                                    }
                                    uni.setStorageSync('userInfo', JSON.stringify(mergedUserInfo));
                                    console.log('登录后资料已按后端优先策略同步完成');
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
