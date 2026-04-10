create table content_audit
(
    id                bigint auto_increment comment '审核记录ID'
        primary key,
    post_id           bigint                             not null comment '帖子ID（整体审核的核心对象）',
    related_image_ids varchar(1000)                      null comment '关联图片ID列表（用逗号分隔，如“1,2,3”）',
    audit_status      tinyint  default 0                 not null comment '审核状态：0=待审核，1=通过，2=拒绝（同步到帖子和所有图片）',
    audit_user_id     bigint                             null comment '审核人ID（关联管理员表）',
    audit_rule        varchar(100)                       null comment '触发的审核规则（如“图片涉黄”“文案敏感词”）',
    reject_reason     varchar(512)                       null comment '拒绝原因（详细说明，可包含图片问题）',
    audit_time        datetime                           null comment '审核完成时间',
    create_time       datetime default CURRENT_TIMESTAMP null comment '审核记录创建时间',
    ext_info          varchar(200)                       null comment '扩展信息（如“违规图片ID：1”“敏感词位置”）',
    constraint uk_post_id
        unique (post_id),
    constraint fk_audit_post
        foreign key (post_id) references posts (id)
)
    comment '帖子整体审核表（含图片）';

create index idx_audit_status
    on content_audit (audit_status);

create index idx_audit_time
    on content_audit (audit_time);

create index idx_audit_user_id
    on content_audit (audit_user_id);

