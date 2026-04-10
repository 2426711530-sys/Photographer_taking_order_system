create table photographer
(
    id                   bigint auto_increment comment '自增主键'
        primary key,
    real_name            varchar(64)                        not null comment '真实姓名（用于资质认证）',
    id_card              varchar(32)                        not null comment '身份证号（需加密存储）',
    gender               tinyint                            null comment '性别：0-女，1-男，2-保密',
    working_years        tinyint                            null comment '从业时间（年）',
    certification_status tinyint  default 0                 not null comment '审核状态：0-未提交，1-审核中，2-已通过，3-已拒绝',
    specialty            varchar(255)                       null comment '擅长领域（如“婚礼摄影”“商业写真”，多个用逗号分隔）',
    location             varchar(128)                       null comment '常驻地点（如“北京市朝阳区”）',
    description          text                               null comment '个人简述（摄影师自我介绍）',
    create_time          datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time          datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    user_id              bigint                             null comment '关联用户表的ID',
    phone                varchar(11)                        not null comment '电话',
    constraint uk_id_card
        unique (id_card) comment '身份证号唯一约束',
    constraint fk_photographer_user
        foreign key (user_id) references user (id)
            on delete cascade
)
    comment '摄影师信息表' charset = utf8mb4;

create index idx_certification_status
    on photographer (certification_status)
    comment '按审核状态筛选';

create index idx_location
    on photographer (location)
    comment '按常驻地点筛选';

create index idx_working_years
    on photographer (working_years)
    comment '按从业时间筛选';

