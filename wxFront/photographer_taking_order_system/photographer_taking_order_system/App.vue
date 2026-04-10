<script>
    import wsManager from './utils/ws.js';
    export default {
        onLaunch() {
            console.log('App Launch');
        },
        onShow() {
            console.log('App Show');
            // 全局订阅用户私有消息，确保在任意页面也可弹提示
            wsManager.subscribeUserMessages((msg) => {
                const content = msg?.content || '您有新的消息';
                try { uni.showToast({ title: content, icon: 'none', duration: 2000 }); } catch (_) {}
                // 可选：更新 tabBar 红点（如果消息页是 Tab）
                try { uni.showTabBarRedDot({ index: 1 }); } catch (_) {}
            });
        },
        onHide() {
            console.log('App Hide');
        }
        // 移除了wxLogin方法，确保登录只在用户主动点击按钮时触发
    }
</script>

<style lang="scss">
@import "uview-plus/index.scss";
</style>