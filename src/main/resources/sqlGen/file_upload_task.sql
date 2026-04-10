create table file_upload_task
(
    id            bigint auto_increment
        primary key,
    local_path    varchar(500)                                                    not null comment '本地落盘文件路径',
    object_name   varchar(255)                                                    not null comment 'OSS 上的最终文件名或路径',
    original_name varchar(255)                                                    not null comment '原始文件名',
    status        enum ('PENDING', 'SUCCESS', 'FAILED') default 'PENDING'         not null comment '上传状态',
    retry_count   int                                   default 0                 not null comment '重试次数',
    error_message varchar(1000)                                                   null comment '上传失败时的异常信息',
    create_time   datetime                              default CURRENT_TIMESTAMP not null comment '任务创建时间',
    update_time   datetime                              default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '任务更新时间'
)
    comment '异步文件上传任务表' charset = utf8mb4;

