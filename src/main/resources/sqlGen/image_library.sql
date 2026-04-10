create table image_library
(
    id                bigint auto_increment comment '图片ID'
        primary key,
    user_id           bigint                             not null comment '上传用户ID',
    post_id           bigint                             null comment '所属帖子ID（关联帖子，明确图片归属）',
    original_filename varchar(255)                       not null comment '原始文件名',
    storage_path      varchar(255)                       not null comment '存储路径',
    file_size         bigint                             not null comment '文件大小（字节）',
    width             int                                null comment '图片宽度（像素）',
    height            int                                null comment '图片高度（像素）',
    format            varchar(20)                        null comment '图片格式（JPG/PNG等）',
    hash              varchar(64)                        null comment '图片哈希值（用于去重）',
    order_num         int      default 0                 not null comment '图片顺序',
    status            tinyint  default 0                 not null comment '状态：0=待审核，1=已通过，2=已拒绝（由帖子审核结果同步）',
    upload_time       datetime default CURRENT_TIMESTAMP not null comment '上传时间',
    related_id        bigint                             null comment '关联id',
    related_style     int                                null comment '来源类型（1.帖子，2.评论，3.套餐图片，4.审核图片 , 5.套餐封面图片）',
    constraint fk_image_post
        foreign key (post_id) references posts (id)
)
    comment '图片资源库（关联帖子）' charset = utf8mb4;

create index idx_post_id
    on image_library (post_id);

create index idx_status
    on image_library (status);

create index idx_user_id
    on image_library (user_id);

