create table order_review
(
    id              bigint auto_increment primary key comment '订单评价ID',
    order_id        bigint                             not null comment '订单ID',
    customer_id     bigint                             not null comment '评价客户ID',
    photographer_id bigint                             not null comment '被评价摄影师ID',
    score           tinyint                            not null comment '评分，1-5分',
    content         varchar(500)                       not null comment '评价内容',
    status          tinyint  default 1                 not null comment '状态：1=正常',
    create_time     datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    unique key uk_order_review_order_id (order_id),
    key idx_order_review_customer_id (customer_id),
    key idx_order_review_photographer_id (photographer_id)
) comment '订单服务评价表' charset = utf8mb4;
