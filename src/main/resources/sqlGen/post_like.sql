create table post_like
(
    id          bigint auto_increment primary key comment '帖子点赞ID',
    post_id     bigint                             not null comment '帖子ID',
    user_id     bigint                             not null comment '用户ID',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    unique key uk_post_user (post_id, user_id),
    key idx_user_id (user_id),
    key idx_post_id (post_id)
) comment '帖子点赞关系表' charset = utf8mb4;
