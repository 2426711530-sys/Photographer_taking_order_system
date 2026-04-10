<template>
  <view class="container">
    <!-- 服务项目（选中的套餐） -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">服务项目</text>
      </view>
      <view class="service-card">
        <view class="service-info">
          <text class="service-title">{{ detail.packageTitle || '套餐名称' }}</text>
          <text class="service-sub">已选择的套餐</text>
        </view>
        <image v-if="detail.packageCoverImage" class="service-cover" :src="detail.packageCoverImage" mode="aspectFill" />
        <view v-else class="service-cover placeholder"></view>
      </view>
    </view>

    <!-- 预约时间（仅显示所选日期的时段） -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">预约时间</text>
      </view>

      <!-- 日期选择：横向滑动未来7天 -->
      <scroll-view class="day-tabs" scroll-x="true" show-scrollbar="false">
        <view 
          class="day-tab" 
          v-for="(day, idx) in detail.schedules" 
          :key="idx"
          :class="{ active: selectedDayIndex === idx }"
          @click="selectDay(idx)"
        >
          <text class="day-tab-title">{{ dayTabTitle(day, idx) }}</text>
          <text class="day-tab-date">{{ dayTabDate(day) }}</text>
        </view>
      </scroll-view>

      <!-- 当前选中日期的时间格 -->
      <view class="schedule">
        <view class="day">
          <view class="day-header">
            <text class="day-title">{{ formatDay(currentDay) }}</text>
          </view>
          <view class="segment-note" v-if="getAvailableRanges(currentDay).length">
            <text class="segment-label" v-for="(r, rIdx) in getAvailableRanges(currentDay)" :key="rIdx">{{ rangeLabel(r) }}</text>
          </view>
          <view class="time-grid">
            <view 
              class="time-item" 
              v-for="(slot, sIdx) in getSlots(currentDay)" 
              :key="sIdx"
              :class="{ selected: isSelected(currentDay, slot), disabled: isDisabled(currentDay, slot) }"
              @click="selectTime(currentDay, slot)"
            >
              <text>{{ formatSlot(slot) }}</text>
            </view>
          </view>
          <view class="no-slots" v-if="getSlots(currentDay).length === 0">
            <text class="no-slots-text">暂无可预约时间</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 摄影师信息（头像、姓名、电话） -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">摄影师</text>
      </view>
      <view class="photographer-card">
        <image v-if="detail.photographerAvatar" class="avatar" :src="detail.photographerAvatar" mode="aspectFill" />
        <view v-else class="avatar placeholder"></view>
        <view class="ph-info">
          <text class="ph-name">{{ detail.photographerName || '摄影师' }}</text>
          <text class="ph-phone">{{ detail.photographerPhone || '' }}</text>
        </view>
      </view>
    </view>

    <!-- 预约人信息（保持不变，示意） -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">预约人信息</text>
      </view>
      <view class="form-row">
        <text class="label">人数</text>
        <view class="stepper">
          <button class="step-btn" @click="people = Math.max(1, people - 1)">-</button>
          <text class="step-val">{{ people }}</text>
          <button class="step-btn" @click="people = people + 1">+</button>
        </view>
      </view>
      <view class="form-row">
        <text class="label">备注</text>
        <input class="input" v-model="remark" placeholder="选填，最多20字" maxlength="20"/>
      </view>
    </view>

    <!-- 底部提交按钮 -->
    <view class="footer">
      <button class="submit" @click="submitBooking">立即预约</button>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
  data() {
    return {
      packageId: null,
      detail: {
        photographerName: '',
        photographerPhone: '',
        photographerAvatar: '',
        packageCoverImage: '',
        packageTitle: '',
        schedules: []
      },
      selected: { dayIndex: null, slotIndex: null },
      selectedDayIndex: 0,
      people: 1,
      remark: ''
    };
  },
  onLoad(options) {
    this.packageId = options.packageId;
    if (!this.packageId) {
      uni.showToast({ title: '套餐ID缺失', icon: 'none' });
      return;
    }
    this.loadBookingDetail();
  },
  methods: {
    async loadBookingDetail() {
      try {
        const res = await request({
          url: '/client/booked/detail',
          method: 'POST',
          data: { packageId: this.packageId }
        });
        if (res.data && res.data.code === 200) {
          const data = res.data.data || {};
          // 兼容不同后端字段命名，尽可能映射到统一结构
          const schedules = data.schedules || data.scheduleList || data.sevenDaySchedule || data.days || [];
          this.detail = Object.assign({ schedules: [] }, data);
          // 始终生成默认7天时间格，然后将后端返回的不可预约区间覆盖到对应日期
          let processed = this.generateDefaultSchedules(7);
          if (Array.isArray(schedules) && schedules.length > 0) {
            for (const s of schedules) {
              const mmdd = this.formatToMMDD(s.date || data.serviceDate);
              const idx = processed.findIndex(d => d.date === mmdd);
              if (idx >= 0) {
                const day = processed[idx];
                const start = this.timeHHmm(s.startTime);
                const end = this.timeHHmm(s.endTime);
                if (start && end) {
                  day.unavailableRanges = day.unavailableRanges || [];
                  day.unavailableRanges.push({ start, end });
                }
              }
            }
            // 根据不可预约区间，更新每个时间格的 available 标记
            processed = processed.map(d => this.applyDisabledByRanges(d));
          }
          this.detail.schedules = processed;
          // 默认选中第一天
          this.selectedDayIndex = 0;
          this.selected.dayIndex = 0;
          this.selected.slotIndex = null;
        } else {
          uni.showToast({ title: res.data.message || '加载预约详情失败', icon: 'none' });
        }
      } catch (e) {
        console.error('预约详情请求失败', e);
        uni.showToast({ title: '网络错误', icon: 'none' });
      }
    },

    normalizeDay(day) {
      if (!day) return { normalizedSlots: [] };
      const copy = { ...day };
      // 候选字段：slots / times / timeSlots / availableTimes / timeList
      let raw = copy.slots || copy.times || copy.timeSlots || copy.availableTimes || copy.timeList || [];
      if (!Array.isArray(raw)) raw = [];
      // 将字符串时间转换为对象，并根据不可约信息标记 available
      const normalized = raw.map(t => {
        const label = typeof t === 'string' ? t : (t?.label || t?.time || '');
        const available = !(this.isDisabled(copy, { label }));
        return { label, available };
      });
      copy.normalizedSlots = normalized;
      return copy;
    },

    // 生成默认的7天时间网格（含“白天 10:00-18:45”和“晚上 19:00-20:15”，15分钟间隔）
    generateDefaultSchedules(days = 7) {
      const result = [];
      const now = new Date();
      for (let i = 0; i < days; i++) {
        const d = new Date(now.getFullYear(), now.getMonth(), now.getDate() + i);
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const dateStr = `${mm}-${dd}`;
        const label = i === 0 ? '今天' : (i === 1 ? '明天' : this.weekLabel(d));
        const availableRanges = [
          { type: 'day', start: '10:00', end: '18:45' },
          { type: 'night', start: '19:00', end: '20:15' }
        ];
        const normalizedSlots = this.buildSlotsFromRanges(availableRanges, 15).map(t => ({ label: t, available: true }));
        result.push({ date: dateStr, label, normalizedSlots, availableRanges });
      }
      return result;
    },
    weekLabel(dateObj) {
      const weekMap = ['周日','周一','周二','周三','周四','周五','周六'];
      const w = weekMap[dateObj.getDay()];
      const mm = String(dateObj.getMonth() + 1).padStart(2, '0');
      const dd = String(dateObj.getDate()).padStart(2, '0');
      return `${w} ${mm}-${dd}`;
    },
    buildSlotsFromRanges(ranges, stepMinutes = 15) {
      const out = [];
      for (const r of ranges) {
        let cur = this.toMinutes(r.start);
        const end = this.toMinutes(r.end);
        while (cur <= end) {
          const h = String(Math.floor(cur / 60)).padStart(2, '0');
          const m = String(cur % 60).padStart(2, '0');
          out.push(`${h}:${m}`);
          cur += stepMinutes;
        }
      }
      return out;
    },
    // 将 yyyy-MM-dd 或 MM-dd 转为 MM-dd
    formatToMMDD(dateStr) {
      if (!dateStr) {
        const now = new Date();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        return `${mm}-${dd}`;
      }
      if (/^\d{4}-\d{2}-\d{2}$/.test(dateStr)) {
        const [, mm, dd] = dateStr.split('-');
        return `${mm}-${dd}`;
      }
      return dateStr;
    },
    // 将 HH:mm:ss 转为 HH:mm
    timeHHmm(t) {
      if (!t || typeof t !== 'string') return '';
      const m = t.match(/^(\d{2}:\d{2})/);
      return m ? m[1] : '';
    },
    // 根据 day.unavailableRanges 将 normalizedSlots 的 available 置为 false
    applyDisabledByRanges(day) {
      if (!day || !Array.isArray(day.normalizedSlots)) return day;
      const ranges = day.unavailableRanges || day.bookedRanges || [];
      if (!Array.isArray(ranges) || ranges.length === 0) return day;
      day.normalizedSlots = day.normalizedSlots.map(s => {
        const label = this.getSlotLabel(s);
        const minutes = this.toMinutes(label);
        let disabled = false;
        for (const r of ranges) {
          const start = this.toMinutes(r.start);
          const end = this.toMinutes(r.end);
          if (minutes >= start && minutes <= end) { disabled = true; break; }
        }
        return Object.assign({}, s, { available: !disabled });
      });
      return day;
    },
    getAvailableRanges(day) {
      return day?.availableRanges || [];
    },
    rangeLabel(r) {
      const prefix = r.type === 'night' ? '晚上' : '白天';
      return `${prefix} ${r.start}-${r.end}`;
    },

    // 时间选择与格式化
    getSlots(day) {
      // 优先使用归一化后的 normalizedSlots
      if (day?.normalizedSlots) return day.normalizedSlots;
      // 兼容不同结构：优先 day.slots，其次 day.times，再到其他可能字段
      const raw = day?.slots || day?.times || day?.timeSlots || day?.availableTimes || day?.timeList || [];
      return Array.isArray(raw) ? raw : [];
    },
    formatDay(day) {
      return day?.label || day?.date || '日期';
    },
    formatSlot(slot) {
      return slot?.label || slot?.time || slot || '';
    },
    // 判断某时间点是否不可预约
    isDisabled(day, slot) {
      // 1) 后端直接给出可用性
      if (slot && typeof slot.available !== 'undefined') {
        return slot.available === false;
      }

      const label = this.getSlotLabel(slot);
      if (!day) return false;

      // 2) 支持 day.unavailableTimes / day.bookedTimes 为字符串数组
      const unavailableTimes = day.unavailableTimes || day.bookedTimes || [];
      if (Array.isArray(unavailableTimes) && unavailableTimes.includes(label)) {
        return true;
      }

      // 3) 支持 day.unavailableRanges / day.bookedRanges 为区间数组：{ start: 'HH:mm', end: 'HH:mm' }
      const ranges = day.unavailableRanges || day.bookedRanges || [];
      const minutes = this.toMinutes(label);
      for (const r of ranges) {
        const start = this.toMinutes(r.start);
        const end = this.toMinutes(r.end);
        if (minutes >= start && minutes <= end) return true;
      }
      return false;
    },
    getSlotLabel(slot) {
      return slot?.label || slot?.time || (typeof slot === 'string' ? slot : '');
    },
    toMinutes(hhmm) {
      if (!hhmm || typeof hhmm !== 'string') return -1;
      const [h, m] = hhmm.split(':').map(n => parseInt(n, 10));
      if (Number.isNaN(h) || Number.isNaN(m)) return -1;
      return h * 60 + m;
    },
    isSelected(day, slot) {
      return this.selected.dayIndex === this.detail.schedules.indexOf(day) && this.selected.slotIndex === this.getSlots(day).indexOf(slot);
    },
    selectTime(day, slot) {
      if (this.isDisabled(day, slot)) return;
      this.selected.dayIndex = this.detail.schedules.indexOf(day);
      this.selected.slotIndex = this.getSlots(day).indexOf(slot);
    },

    // 日期标签文案，如：今天 / 明天 / 周X
    dayTabTitle(day, idx) {
      if (day?.label) return day.label.split(' ')[0];
      if (idx === 0) return '今天';
      if (idx === 1) return '明天';
      const dateObj = this.parseDayDate(day);
      const weekMap = ['周日','周一','周二','周三','周四','周五','周六'];
      return weekMap[dateObj.getDay()];
    },
    // 日期文本：MM-dd
    dayTabDate(day) {
      if (day?.date) return day.date;
      const d = this.parseDayDate(day);
      const mm = String(d.getMonth() + 1).padStart(2, '0');
      const dd = String(d.getDate()).padStart(2, '0');
      return `${mm}-${dd}`;
    },
    parseDayDate(day) {
      // day.date 可能是 MM-dd；若无，则根据当前选中日偏移计算
      if (day?.date && /^\d{2}-\d{2}$/.test(day.date)) {
        const now = new Date();
        const [mm, dd] = day.date.split('-').map(s => parseInt(s, 10));
        return new Date(now.getFullYear(), mm - 1, dd);
      }
      if (day?.date && /^\d{4}-\d{2}-\d{2}$/.test(day.date)) {
        const [yyyy, mm, dd] = day.date.split('-').map(n => parseInt(n, 10));
        return new Date(yyyy, mm - 1, dd);
      }
      const now = new Date();
      const idx = this.detail.schedules.indexOf(day);
      return new Date(now.getFullYear(), now.getMonth(), now.getDate() + (idx >= 0 ? idx : 0));
    },
    // 切换选中日期
    selectDay(idx) {
      this.selectedDayIndex = idx;
      this.selected.dayIndex = idx;
      this.selected.slotIndex = null;
    },

    // 组合预约时间，格式：yyyy-MM-dd HH:mm
    composeBookingTime(day, slot) {
      const d = this.parseDayDate(day);
      const yyyy = d.getFullYear();
      const mm = String(d.getMonth() + 1).padStart(2, '0');
      const dd = String(d.getDate()).padStart(2, '0');
      const time = this.getSlotLabel(slot);
      return `${yyyy}-${mm}-${dd} ${time}`;
    },

    submitBooking() {
      if (this.selected.dayIndex === null || this.selected.slotIndex === null) {
        uni.showToast({ title: '请选择预约时间', icon: 'none' });
        return;
      }
      const day = this.detail.schedules[this.selected.dayIndex];
      const slot = this.getSlots(day)[this.selected.slotIndex];
      const bookingTime = this.composeBookingTime(day, slot);

      const dto = {
        packageTitle: this.detail.packageTitle,
        packageId: Number(this.packageId),
        bookingTime,
        photographerName: this.detail.photographerName,
        photographerId: this.detail.photographerId,
        photographerPhone: this.detail.photographerPhone,
        numberOfPeople: this.people,
        remarks: this.remark
      };

      uni.showLoading({ title: '提交中' });
      request({ url: '/client/booked/book', method: 'POST', data: dto })
        .then(res => {
          uni.hideLoading();
          if (res.data && res.data.code === 200) {
            const payload = res.data.data || {};
            const qs = encodeURIComponent(JSON.stringify(payload));
            uni.navigateTo({ url: `/pages/booked/success?data=${qs}` });
          } else {
            uni.showToast({ title: res.data?.message || '预约失败', icon: 'none' });
          }
        })
        .catch(err => {
          uni.hideLoading();
          console.error('预约提交失败', err);
          uni.showToast({ title: '网络错误', icon: 'none' });
        });
    }
  }
  ,
  computed: {
    // 当前选中的日期对象
    currentDay() {
      return (this.detail && this.detail.schedules && this.detail.schedules[this.selectedDayIndex]) || {};
    }
  }
};
</script>

<style>
.container { padding: 12px; }
.section { background: #fff; border-radius: 8px; margin-bottom: 12px; }
.section-header { padding: 12px 12px 0; }
.section-title { font-size: 14px; color: #333; }

.service-card { display: flex; justify-content: space-between; align-items: center; padding: 12px; }
.service-info { flex: 1; }
.service-title { font-size: 16px; font-weight: bold; color: #333; }
.service-sub { font-size: 12px; color: #999; margin-top: 4px; display: block; }
.service-cover { width: 60px; height: 60px; border-radius: 6px; margin-left: 12px; background-color: #f0f0f0; }
.service-cover.placeholder { display: block; }

.schedule { padding: 0 12px 12px; }
.day-tabs { display: flex; padding: 12px; gap: 8px; white-space: nowrap; }
.day-tab { display: inline-flex; flex-direction: column; align-items: center; justify-content: center; padding: 8px 10px; border: 1px solid #eee; border-radius: 16px; min-width: 68px; background: #fff; }
.day-tab.active { border-color: #007AFF; color: #007AFF; }
.day-tab-title { font-size: 12px; }
.day-tab-date { font-size: 10px; color: #666; }
.day { margin-top: 10px; }
.day-header { margin-bottom: 6px; }
.day-title { font-size: 12px; color: #666; }
.time-grid { display: grid; grid-template-columns: repeat(4, 1fr); grid-gap: 8px; }
.time-item { border: 1px solid #eee; border-radius: 6px; padding: 8px 6px; text-align: center; font-size: 12px; color: #333; }
.time-item.selected { border-color: #007AFF; color: #007AFF; }
.time-item.disabled { color: #bbb; background: #f7f7f7; }
.no-slots { padding: 8px 0; }
.no-slots-text { font-size: 12px; color: #999; }

.photographer-card { display: flex; align-items: center; padding: 12px; }
.avatar { width: 40px; height: 40px; border-radius: 50%; background: #eee; margin-right: 10px; }
.avatar.placeholder { display: block; }
.ph-info { display: flex; flex-direction: column; }
.ph-name { font-size: 14px; color: #333; }
.ph-phone { font-size: 12px; color: #666; }

.form-row { display: flex; justify-content: space-between; align-items: center; padding: 12px; border-top: 1px solid #f5f5f5; }
.label { font-size: 14px; color: #333; }
.stepper { display: flex; align-items: center; }
.step-btn { width: 28px; height: 28px; border-radius: 14px; background-color: #f0f0f0; border: none; }
.step-val { margin: 0 10px; font-size: 14px; }
.input { flex: 1; margin-left: 12px; height: 32px; border: 1px solid #eee; border-radius: 6px; padding: 0 8px; }

.footer { position: static; padding: 0 16px; margin-top: 12px; }
.submit { width: 100%; height: 44px; background: #007AFF; color: #fff; border: none; border-radius: 22px; font-size: 16px; font-weight: bold; }
</style>