create table orders
(
    id               bigint auto_increment comment '订单ID'
        primary key,
    order_no         varchar(64)                        not null comment '订单编号（唯一，格式：YYYYMMDD+随机数）',
    customer_id      bigint                             not null comment '客户用户ID（关联user表）',
    photographer_id  bigint                             not null comment '摄影师ID（关联photographer表）',
    package_id       bigint                             not null comment '套餐ID（关联packages表）',
    package_title    varchar(255)                       not null comment '套餐标题（冗余存储，避免关联查询）',
    price            decimal(10, 2)                     null comment '实际支付金额',
    original_price   decimal(10, 2)                     null comment '套餐原价',
    people_count     int      default 1                 not null comment '实际参与人数',
    service_date     date                               null comment '预约服务日期',
    service_time     varchar(50)                        null comment '预约服务时间（如"14:00-16:00"）',
    service_location varchar(255)                       null comment '服务地点',
    status           tinyint  default 0                 not null comment '订单状态：0=待支付，1=已支付，2=服务中，3=已完成，4=已取消，5=退款中，6=已退款，7=已预约',
    payment_type     tinyint                            null comment '支付方式：1=微信，2=支付宝',
    payment_no       varchar(64)                        null comment '第三方支付单号（如微信支付单号）',
    payment_time     datetime                           null comment '支付时间',
    cancel_reason    varchar(512)                       null comment '取消原因',
    cancel_time      datetime                           null comment '取消时间',
    refund_amount    decimal(10, 2)                     null comment '退款金额',
    refund_reason    varchar(512)                       null comment '退款原因',
    refund_no        varchar(64)                        null comment '退款单号',
    refund_time      datetime                           null comment '退款完成时间',
    admin_note       varchar(512)                       null comment '管理员备注（用于异常处理）',
    contact_name     varchar(64)                        null comment '联系人姓名',
    contact_phone    varchar(20)                        null comment '联系人电话',
    create_time      datetime default CURRENT_TIMESTAMP not null comment '订单创建时间',
    update_time      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '订单更新时间',
    constraint uk_order_no
        unique (order_no) comment '订单编号唯一',
    constraint fk_order_customer
        foreign key (customer_id) references user (id),
    constraint fk_order_package
        foreign key (package_id) references packages (id),
    constraint fk_order_photographer
        foreign key (photographer_id) references photographer (id)
)
    comment '摄影套餐订单表' charset = utf8mb4;

create index idx_create_time
    on orders (create_time)
    comment '按创建时间排序';

create index idx_customer_id
    on orders (customer_id)
    comment '按客户查询订单';

create index idx_package_id
    on orders (package_id)
    comment '按套餐查询订单';

create index idx_photographer_id
    on orders (photographer_id)
    comment '按摄影师查询订单';

create index idx_service_date
    on orders (service_date)
    comment '按服务日期筛选';

create index idx_status
    on orders (status)
    comment '按订单状态筛选';

