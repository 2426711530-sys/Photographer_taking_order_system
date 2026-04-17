---
alwaysApply: false
---
# UI/UX 审美进化规则 (Design Intelligence)

## 1. 核心视觉准则 (Avoid AI Slop)
- **拒绝“程序员审美”**：严禁使用高饱和度纯色、#ccc 边框、默认按钮样式。
- **层次感 (Hierarchy)**：通过字体大小和颜色深度（#1A1A1A, #666, #999）而非线条来区分内容块。
- **间距 (Spacing)**：遵循 8px/4rpx 栅格系统。增加至少 20% 的默认 Padding，让页面“呼吸”。
- **圆角 (Corner Radius)**：统一使用大圆角（Large: 24rpx, Medium: 16rpx）。

## 2. 现代布局模式 (Modern Layouts)
- **Bento Grid (文氏图)**：在展示统计、分类或订单时，优先采用错落有致的卡片布局。
- **Soft Shadows (柔和阴影)**：严禁使用硬边阴影。使用多层扩散阴影：`box-shadow: 0 4px 24px rgba(0,0,0,0.06);`
- **Glassmorphism (玻璃拟态)**：悬浮元素使用 `backdrop-filter: blur(10px);` 配上透明度 0.8 的背景。

## 3. 微信小程序/uni-app 专项
- **点击态 (Active State)**：所有可点击元素必须有明显的缩放（scale(0.98)）或透明度变化反馈。
- **图片处理**：摄影项目图片必须带 `border-radius: 12rpx`，且 `mode` 必须为 `aspectFill`。
- **色彩库**：优先使用高级中性色调（如：Slate-900, Gray-50）。

## 4. 交付自检清单 (Pre-delivery Checklist)
- [ ] 页面是否太挤？（是则增加 Margin/Padding）
- [ ] 重点是否突出？（主操作是否用了主色调？）
- [ ] 是否有空状态（Empty State）设计？