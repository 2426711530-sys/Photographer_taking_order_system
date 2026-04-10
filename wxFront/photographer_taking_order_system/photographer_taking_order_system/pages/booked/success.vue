<template>
  <view class="success-container">
    <view class="banner">
      <view class="circle"></view>
      <text class="banner-title">预约成功</text>
      <text class="banner-sub" v-if="bookingTimeTip">{{ bookingTimeTip }}</text>
    </view>

    <view class="card">
      <view class="row">
        <text class="label">预约时间</text>
        <text class="value">{{ data.bookingTime || '-' }}</text>
      </view>
      <view class="row">
        <text class="label">预约摄影师</text>
        <text class="value">{{ data.photographerName || '-' }}</text>
      </view>
      <view class="row">
        <text class="label">预约项目</text>
        <text class="value">{{ data.packageTitle || '-' }}</text>
      </view>
      <view class="row">
        <text class="label">人数</text>
        <text class="value">{{ data.numberOfPeople || 1 }}</text>
      </view>
      <view class="row">
        <text class="label">摄影师电话</text>
        <text class="value">{{ data.photographerPhone || '-' }}</text>
      </view>
      <view class="row">
        <text class="label">备注</text>
        <text class="value">{{ data.remarks || '-' }}</text>
      </view>
    </view>

    <view class="notice">
      <text class="notice-title">预约须知</text>
      <text class="notice-text">可随时改约或取消预约；若超时未到店，需重新预约。</text>
    </view>

    <view class="actions">
      <button class="primary" @click="goHome">返回首页</button>
    </view>
  </view>
  
</template>

<script>
export default {
  data() {
    return {
      data: {},
      bookingTimeTip: ''
    };
  },
  onLoad(options) {
    try {
      const payload = options && options.data ? JSON.parse(decodeURIComponent(options.data)) : {};
      this.data = payload || {};
      this.bookingTimeTip = this.buildTip(this.data.bookingTime);
    } catch (e) {
      console.error('解析预约成功数据失败', e);
    }
  },
  methods: {
    buildTip(bookingTime) {
      if (!bookingTime) return '';
      // 期望格式：yyyy-MM-dd HH:mm -> 今日 HH:mm 准时到店
      const dt = new Date(bookingTime.replace(/-/g,'/'));
      if (isNaN(dt.getTime())) return '';
      const now = new Date();
      const isToday = dt.toDateString() === now.toDateString();
      const hh = String(dt.getHours()).padStart(2, '0');
      const mm = String(dt.getMinutes()).padStart(2, '0');
      return isToday ? `请今日 ${hh}:${mm} 准时到店` : `请 ${bookingTime} 准时到店`;
    },
    goHome() {
      uni.switchTab({ url: '/pages/home/home' });
    }
  }
};
</script>

<style>
.success-container { padding: 12px; }
.banner { background: #fff; border-radius: 8px; padding: 16px; display: flex; align-items: center; }
.circle { width: 24px; height: 24px; border-radius: 12px; background: #4CD964; margin-right: 8px; }
.banner-title { font-size: 16px; font-weight: bold; color: #333; margin-right: 8px; }
.banner-sub { font-size: 12px; color: #999; }

.card { background: #fff; border-radius: 8px; margin-top: 12px; padding: 12px; }
.row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.row:last-child { border-bottom: none; }
.label { color: #666; font-size: 13px; }
.value { color: #333; font-size: 14px; }

.notice { background: #fff; border-radius: 8px; margin-top: 12px; padding: 12px; }
.notice-title { font-size: 15px; font-weight: bold; color: #333; }
.notice-text { font-size: 12px; color: #999; margin-top: 6px; display: block; }

.actions { margin-top: 20px; padding: 0 16px; }
.primary { width: 100%; height: 44px; background: #007AFF; color: #fff; border: none; border-radius: 22px; font-size: 16px; font-weight: bold; }
</style>