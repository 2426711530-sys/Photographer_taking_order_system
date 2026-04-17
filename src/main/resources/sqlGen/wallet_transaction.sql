CREATE TABLE IF NOT EXISTS `wallet_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `transaction_type` VARCHAR(32) NOT NULL COMMENT '流水类型',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
  `before_balance` DECIMAL(10,2) NOT NULL COMMENT '变更前余额',
  `after_balance` DECIMAL(10,2) NOT NULL COMMENT '变更后余额',
  `related_order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
  `biz_no` VARCHAR(64) NOT NULL COMMENT '业务流水号',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_wallet_transaction_user_time` (`user_id`, `create_time`),
  KEY `idx_wallet_transaction_order` (`related_order_id`),
  CONSTRAINT `fk_wallet_transaction_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包流水表';
