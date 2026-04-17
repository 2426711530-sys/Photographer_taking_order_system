CREATE TABLE IF NOT EXISTS `order_delivery` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` BIGINT NOT NULL COMMENT '关联订单ID',
  `delivery_type` TINYINT NOT NULL COMMENT '交付类型：1=网盘链接，2=在线图片',
  `file_url` VARCHAR(512) NOT NULL COMMENT '网盘链接或OSS资源地址',
  `access_code` VARCHAR(64) DEFAULT NULL COMMENT '提取码，可为空',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '摄影师留言',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交付时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单交付信息表';
