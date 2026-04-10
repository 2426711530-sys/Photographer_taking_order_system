create table role_definition
(
    id          tinyint auto_increment comment '角色ID'
        primary key,
    role_name   varchar(64)                        not null comment '角色名称',
    description varchar(255)                       null comment '角色描述',
    status      tinyint  default 1                 not null comment '状态：0-禁用，1-启用',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '角色定义表' charset = utf8mb4;

