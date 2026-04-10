create table chat_message
(
    id              bigint unsigned auto_increment comment '主键'
        primary key,
    conversation_id varchar(64) not null comment '关联的房间号/会话ID',
    sender_id       varchar(64) not null comment '发送者ID',
    receiver_id     varchar(64) not null comment '接收者ID（单聊可填对方，群聊填房间号）',
    message_type    varchar(32) not null comment '消息类型：文本/图片/语音等',
    content         text        not null comment '消息内容',
    timestamp       bigint      not null comment '消息发送时间戳'
)
    comment '聊天消息表' charset = utf8mb4;

create index idx_conversation_id
    on chat_message (conversation_id);

create index idx_conversation_time
    on chat_message (conversation_id, timestamp);

