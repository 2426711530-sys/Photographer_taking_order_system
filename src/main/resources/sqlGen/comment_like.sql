create table comment_like
(
    id          bigint auto_increment primary key comment '评论点赞ID',
    comment_id  bigint                             not null comment '评论ID',
    user_id     bigint                             not null comment '用户ID',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    unique key uk_comment_user (comment_id, user_id),
    key idx_user_id (user_id),
    key idx_comment_id (comment_id)
) comment '评论点赞关系表' charset = utf8mb4;
