create table conversation
(
    id              bigint unsigned auto_increment comment '主键'
        primary key,
    conversation_id varchar(64) not null comment '房间号/会话ID（唯一）',
    user1           varchar(64) not null comment '用户ID（小值，保证user1<user2）',
    user2           varchar(64) not null comment '用户ID（大值）',
    create_time     bigint      not null comment '会话创建时间',
    constraint uk_conversation_id
        unique (conversation_id)
)
    comment '会话表' charset = utf8mb4;

create index idx_user1
    on conversation (user1);

create index idx_user1_user2
    on conversation (user1, user2);

create index idx_user2
    on conversation (user2);

