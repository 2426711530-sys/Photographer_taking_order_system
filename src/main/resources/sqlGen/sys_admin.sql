create table sys_admin
(
    id                   bigint auto_increment comment '管理员ID（自增主键）'
        primary key,
    username             varchar(50)                        not null comment '登录用户名（唯一，如“admin”“editor”）',
    password             varchar(100)                       not null comment '加密后的密码（建议用BCrypt算法，不可逆加密）',
    nickname             varchar(50)                        null comment '管理员昵称（显示用，如“张管理员”）',
    role_type            tinyint  default 1                 not null comment '角色类型：1=超级管理员，2=普通管理员，3=内容审核员（直接存储角色类型，简化权限控制）',
    permissions          varchar(255)                       null comment '权限列表（JSON格式存储，如["user:manage","order:view"]，替代独立权限表）',
    phone                varchar(20)                        null comment '联系电话（用于找回密码或紧急通知）',
    last_login_time      datetime                           null comment '最后登录时间（用于审计）',
    last_login_ip        varchar(50)                        null comment '最后登录IP（用于安全审计）',
    password_update_time datetime                           null comment '密码最后更新时间（强制定期改密时使用）',
    is_enabled           tinyint  default 1                 not null comment '账号启用状态：1=启用，0=禁用（禁用后无法登录）',
    create_time          datetime default CURRENT_TIMESTAMP not null comment '账号创建时间',
    create_by            bigint                             null comment '创建人ID（关联sys_admin.id，记录谁创建了此账号）',
    constraint uk_username
        unique (username) comment '用户名唯一，避免重复注册'
)
    comment '后台管理员表（简化版，不依赖独立权限表）' charset = utf8mb4;

create index idx_is_enabled
    on sys_admin (is_enabled)
    comment '快速筛选启用/禁用的管理员';

create index idx_role_type
    on sys_admin (role_type)
    comment '按角色类型快速筛选管理员';

