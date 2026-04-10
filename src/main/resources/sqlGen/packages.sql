create table packages
(
    id              bigint auto_increment comment '套餐ID'
        primary key,
    photographer_id bigint                             not null comment '所属摄影师ID',
    title           varchar(255)                       not null comment '套餐标题',
    description     text                               not null comment '套餐详情描述（包含服务项，如HTML格式）',
    price           decimal(10, 2)                     not null comment '套餐价格',
    original_price  decimal(10, 2)                     null comment '原价（用于显示折扣）',
    status          tinyint  default 0                 not null comment '状态：0=草稿，1=上架，2=下架',
    sort_order      int      default 0                 not null comment '排序权重（越大越靠前）',
    valid_days      int                                null comment '有效期（天，NULL表示永久有效）',
    min_people      int      default 1                 not null comment '最低人数',
    max_people      int                                null comment '最高人数（NULL表示无限制）',
    tags            varchar(255)                       null comment '标签（逗号分隔，如"婚纱,外景"）',
    create_time     datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    online_time     datetime                           null comment '上架时间',
    offline_time    datetime                           null comment '下架时间',
    constraint fk_package_photographer
        foreign key (photographer_id) references photographer (id)
)
    comment '摄影师套餐主表（含图片ID列表，单表实现）' charset = utf8mb4;

create index idx_photographer_id
    on packages (photographer_id);

create index idx_price
    on packages (price);

create index idx_status
    on packages (status);

