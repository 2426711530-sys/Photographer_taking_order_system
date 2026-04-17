create table post_comment
(
    id                bigint auto_increment primary key comment '评论ID',
    post_id           bigint                             not null comment '帖子ID',
    user_id           bigint                             not null comment '评论用户ID',
    parent_comment_id bigint                             null comment '父评论ID',
    reply_to_user_id  bigint                             null comment '回复目标用户ID',
    content           varchar(1000)                      not null comment '评论内容',
    like_count        int      default 0                 not null comment '点赞数',
    reply_count       int      default 0                 not null comment '回复数',
    status            tinyint  default 1                 not null comment '状态：0=删除/屏蔽，1=正常',
    create_time       datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time       datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    key idx_post_parent (post_id, parent_comment_id),
    key idx_user_id (user_id),
    key idx_parent_comment_id (parent_comment_id)
) comment '帖子评论表' charset = utf8mb4;
