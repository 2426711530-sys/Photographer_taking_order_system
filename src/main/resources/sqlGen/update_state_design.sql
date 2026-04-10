-- 1. 订单表 (orders) 状态设计改造
-- 拆分主状态与退款状态，增加接单、交付等核心业务环节
ALTER TABLE orders 
MODIFY COLUMN status tinyint default 0 not null comment '订单主状态：0=待支付，1=待接单(已支付)，2=待拍摄(已接单)，3=拍摄中，4=待交付(修图中)，5=已完成，6=已取消，7=已关闭';

-- 增加独立的退款状态字段（放在status后面）
ALTER TABLE orders
ADD COLUMN refund_status tinyint default 0 not null comment '退款状态：0=无退款，1=退款申请中，2=退款审核通过(退款中)，3=已退款，4=退款拒绝' AFTER status;

-- 2. 摄影师表 (photographer) 增加营业/接单状态
-- 摄影师除了审核状态外，需要一个随时可以控制自己是否接单的开关
ALTER TABLE photographer
ADD COLUMN work_status tinyint default 1 not null comment '营业状态：0=休息中(暂停接单)，1=营业中(正常接单)' AFTER certification_status;

-- 3. 套餐表 (packages) 状态改造
-- 增加平台审核环节，防止违规内容上架
ALTER TABLE packages
MODIFY COLUMN status tinyint default 0 not null comment '状态：0=草稿，1=待审核，2=已上架(审核通过)，3=审核驳回，4=已下架';

-- 4. 摄影师档期表 (photographer_schedule) 状态改造与非空约束修复
-- 增加锁定状态，防止高并发下超卖（如用户下单未支付或未接单时先锁定档期）
ALTER TABLE photographer_schedule
MODIFY COLUMN status tinyint default 0 not null comment '状态：0=可预约，1=已锁定(下单待接单/待支付)，2=已预订(已接单)，3=休息/不可用，4=已过期';

-- 修复 order_no 必须为 null 的逻辑问题（可预约或休息时是没有订单号的）
ALTER TABLE photographer_schedule
MODIFY COLUMN order_no varchar(64) null comment '关联订单编号（若被锁定或预订，则记录订单编号）';