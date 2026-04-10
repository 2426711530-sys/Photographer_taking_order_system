create table posts
(
    id            bigint auto_increment comment '帖子ID'
        primary key,
    user_id       bigint                             not null comment '发布用户ID',
    title         varchar(255)                       not null comment '帖子标题',
    package_id    bigint                             null comment '套餐id',
    description   text                               null comment '帖子描述',
    post_type     tinyint  default 1                 not null comment '帖子类型：1=客户晒照/攻略，2=摄影师客片/套餐',
    status        tinyint  default 0                 not null comment '帖子状态：0=草稿，1=待审核，2=已发布，3=已下架',
    category_id   int                                null comment '分类ID',
    tags          varchar(255)                       null comment '标签，逗号分隔',
    location      varchar(100)                       null comment '拍摄地点',
    view_count    int      default 0                 not null comment '浏览量',
    like_count    int      default 0                 not null comment '点赞数',
    comment_count int      default 0                 not null comment '评论数',
    share_count   int      default 0                 not null comment '分享数',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    publish_time  datetime                           null comment '发布时间'
)
    comment '用户帖子表' charset = utf8mb4;

create index idx_create_time
    on posts (create_time);

create index idx_post_type
    on posts (post_type);

create index idx_status
    on posts (status);

create index idx_user_id
    on posts (user_id);

