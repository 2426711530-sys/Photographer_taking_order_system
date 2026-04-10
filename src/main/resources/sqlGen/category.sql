create table category
(
    id            bigint auto_increment comment '分类ID'
        primary key,
    category_name varchar(100)                       not null comment '分类名称（如约拍、婚礼跟拍、旅拍）',
    category_code varchar(50)                        null comment '分类编码（唯一标识，如WEDDING_SHOOT）',
    is_enabled    tinyint  default 1                 not null comment '是否启用（1=启用，0=禁用）',
    cover_image   varchar(255)                       null comment '分类封面图URL',
    description   varchar(255)                       null comment '分类描述',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_category_code
        unique (category_code) comment '分类编码唯一'
)
    comment '摄影内容分类表' charset = utf8mb4;

