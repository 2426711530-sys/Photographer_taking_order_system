<template>
    <view class="container">
        <view class="content">
            <view class="message-list">
                <view class="message-item" v-for="(item, index) in messages" :key="index" @click="openChat(item)">
                    <view class="message-avatar">
                        <image :src="item.avatar" mode="aspectFill"></image>
                    </view>
                    <view class="message-content">
                        <view class="message-header">
                            <text class="message-user">{{ item.user }}</text>
                            <text class="message-time">{{ item.time }}</text>
                        </view>
                        <text class="message-text">{{ item.content }}</text>
                    </view>
                </view>
                <view v-if="messages.length === 0 && !loading" class="empty">
                    <text>暂无会话</text>
                </view>
                <view v-if="loading" class="loading">加载中...</view>
            </view>
        </view>
    </view>
</template>

<script>
    import wsManager from '../../utils/ws.js';
    import { request } from '@/utils/request.js';
    export default {
        data() {
            return {
                messages: [],
                loading: false
            }
        },
        onShow() {
            // 每次进入消息页都从后端拉取会话列表
            this.loadConversations();
            // 订阅用户私有消息 /user/topic/messages
            wsManager.subscribeUserMessages((msg, frame) => {
                // 调试日志：确认回调触发
                try { console.log('[WS MESSAGE IN]', msg, frame?.headers?.destination); } catch (_) {}

                // 解析并构造新列表项
                const timeStr = msg && msg.timestamp ? new Date(msg.timestamp).toLocaleString() : new Date().toLocaleString();
                const fromUser = msg && msg.senderType === 'PHOTOGRAPHER' ? '摄影师' : ((msg && msg.senderType) || '系统');
                const content = (msg && msg.content) || '收到一条新消息';
                const conversationId = msg && (msg.conversationId || msg.cid);

                // UI 提示
                try { uni.showToast({ title: content, icon: 'none', duration: 2000 }); } catch (_) {}

                // 合并到会话列表：若匹配到同一会话则更新置顶，否则插入新项
                const newItem = {
                    avatar: '/static/logo.png',
                    user: fromUser,
                    time: timeStr,
                    content: content,
                    conversationId: conversationId
                };
                let updated = false;
                if (conversationId) {
                    const idx = this.messages.findIndex(m => m.conversationId === conversationId);
                    if (idx !== -1) {
                        const merged = { ...this.messages[idx], ...newItem };
                        const arr = [...this.messages];
                        arr.splice(idx, 1);
                        this.messages = [merged, ...arr];
                        updated = true;
                    }
                }
                if (!updated) {
                    this.messages = [newItem, ...this.messages];
                }
            });
        },
        methods: {
            async loadConversations() {
                this.loading = true;
                try {
                    console.log('正在拉取会话列表...');
                    const res = await request({ url: '/client/conversation/list', method: 'GET' });
                    console.log('会话列表响应:', res);
                    
                    // 兼容各种返回结构
                    const raw = (res.data && res.data.data) ? res.data.data : res.data;
                    const list = Array.isArray(raw) ? raw : [];
                    
                    const mapped = list.map(c => {
                        // 针对后端直接返回字符串列表（微信昵称）的情况进行特殊处理
                        if (typeof c === 'string') {
                            return {
                                avatar: '/static/logo.png', // 默认头像
                                user: c, // 昵称
                                content: '点击查看消息(需后端升级)', // 提示用户
                                time: '',
                                conversationId: '', // 缺少会话ID
                                partnerUserId: ''   // 缺少用户ID
                            };
                        }
                        
                        const avatar = c.avatar || c.userAvatar || c.partnerAvatar || '/static/logo.png';
                        const name = c.nickName || c.username || c.name || c.partnerName || '会话';
                        const lastMsg = c.lastMessage || c.content || c.preview || '';
                        const ts = c.lastTime || c.updateTime || c.updatedAt || c.timestamp;
                        const timeStr = ts ? new Date(ts).toLocaleString() : '';
                        const partnerUserId = c.partnerUserId || c.partnerId || c.targetUserId || c.otherUserId || c.userIdOther || c.userId2;
                        
                        return {
                            avatar,
                            user: name,
                            content: lastMsg,
                            time: timeStr,
                            conversationId: c.conversationId || c.id || c.cid,
                            partnerUserId
                        };
                    });
                    this.messages = mapped;
                } catch (e) {
                    console.error('拉取会话列表失败:', e);
                    try { uni.showToast({ title: '获取会话失败', icon: 'none' }); } catch (_) {}
                } finally {
                    this.loading = false;
                }
            },
            async openChat(item) {
                console.log('点击会话项:', item);
                let convId = item.conversationId;
                let targetUserId = item.partnerUserId;
                
                // 如果只有 targetUserId 没有 convId，尝试调用创建接口获取 convId
                if (!convId && targetUserId) {
                    uni.showLoading({ title: '进入会话...' });
                    try {
                        const res = await request({
                            url: '/client/conversation/create',
                            method: 'POST',
                            data: { targetUserId: targetUserId }
                        });
                        // 兼容返回 Long 或者 Result<Long>
                        convId = (res.data && res.data.data) ? res.data.data : res.data;
                        uni.hideLoading();
                    } catch (e) {
                        console.error('获取会话ID失败', e);
                        uni.hideLoading();
                        uni.showToast({ title: '进入会话失败', icon: 'none' });
                        return;
                    }
                }

                // 如果有会话ID，直接跳转
                if (convId) {
                    const name = item.user || '会话'
                    const avatar = item.avatar || '/static/logo.png'
                    uni.navigateTo({
                        url: `/pages/conversation/chat?convId=${encodeURIComponent(convId)}&targetName=${encodeURIComponent(name)}&targetAvatar=${encodeURIComponent(avatar)}${targetUserId ? `&targetUserId=${encodeURIComponent(targetUserId)}` : ''}`
                    })
                    return;
                }
                
                uni.showModal({
                    title: '无法进入会话',
                    content: '后端接口仅返回了昵称，缺少 conversationId 或 partnerUserId。请更新后端 /client/conversation/list 接口以返回完整对象。',
                    showCancel: false
                });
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

	.content {
		flex: 1;
		padding: 10px;
	}

	.message-list {
		display: flex;
		flex-direction: column;
	}

	.message-item {
		display: flex;
		background-color: white;
		border-radius: 8px;
		padding: 15px;
		margin-bottom: 10px;
		box-shadow: 0 1px 5px rgba(0, 0, 0, 0.1);
	}

	.message-avatar {
		width: 50px;
		height: 50px;
		border-radius: 50%;
		overflow: hidden;
		margin-right: 15px;
	}

	.message-avatar image {
		width: 100%;
		height: 100%;
	}

	.message-content {
		flex: 1;
	}

	.message-header {
		display: flex;
		justify-content: space-between;
		margin-bottom: 5px;
	}

	.message-user {
		font-weight: bold;
		color: #333;
	}

	.message-time {
		font-size: 12px;
		color: #999;
	}

    .message-text {
        color: #666;
        font-size: 14px;
    }
    .empty, .loading {
        padding: 20px;
        text-align: center;
        color: #999;
    }
</style>