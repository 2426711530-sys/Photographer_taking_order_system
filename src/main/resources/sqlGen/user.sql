create table user
(
    id              bigint auto_increment comment '自增主键（业务唯一标识，用于内部关联）'
        primary key,
    openid          varchar(64)                        null comment '微信用户在当前小程序的唯一标识（微信登录后返回，唯一不重复）',
    unionid         varchar(64)                        null comment '微信用户在同一开放平台下多应用的唯一标识（若接入开放平台则存储）',
    wx_nickname     varchar(128)                       null comment '微信昵称（可从微信登录接口获取）',
    wx_avatar       varchar(255)                       null comment '微信头像URL（可从微信登录接口获取）',
    phone           varchar(20)                        null comment '手机号（可选，通过微信手机号授权获取，用于业务联系）',
    status          tinyint  default 0                 not null comment '账号状态：0-正常，1-禁用（用于后台管理冻结账号）',
    create_time     datetime default CURRENT_TIMESTAMP not null comment '注册时间（首次登录时间）',
    update_time     datetime                           not null comment '更新时间',
    last_login_time datetime                           null comment '最后登录时间（每次登录更新）',
    longitude       decimal(10, 7)                     null comment '用户位置经度',
    latitude        decimal(10, 7)                     null comment '用户位置纬度',
    location        varchar(50)                        null comment '地址信息',
    constraint uk_openid
        unique (openid) comment 'openid唯一，确保同一用户不会重复注册'
)
    comment '用户基础表（关联微信登录身份和角色）' charset = utf8mb4;

