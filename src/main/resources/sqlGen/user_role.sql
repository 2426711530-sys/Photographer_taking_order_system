create table user_role
(
    id          bigint auto_increment comment '主键ID'
        primary key,
    user_id     bigint                             not null comment '用户ID（关联user表）',
    role_id     tinyint                            not null comment '角色ID（关联role_definition表）',
    status      tinyint  default 1                 not null comment '状态：0-禁用，1-启用',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    create_by   bigint                             null comment '创建人ID',
    constraint uk_user_role
        unique (user_id, role_id) comment '用户角色唯一约束',
    constraint fk_user_role_role
        foreign key (role_id) references role_definition (id)
)
    comment '用户角色关联表' charset = utf8mb4;

create index idx_role_id
    on user_role (role_id);

create index idx_user_id
    on user_role (user_id);

