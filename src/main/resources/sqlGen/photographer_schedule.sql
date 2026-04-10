create table photographer_schedule
(
    id              bigint auto_increment comment '档期ID'
        primary key,
    photographer_id bigint                             not null comment '关联摄影师ID',
    date            date                               not null comment '档期日期（按天维度）',
    start_time      time                               not null comment '开始时间（如 09:00:00）',
    end_time        time                               not null comment '结束时间（如 18:00:00）',
    status          tinyint  default 0                 not null comment '状态：0=可预约，1=已预订，2=休息/不可用，3=已过期',
    order_no        varchar(64)                        not null comment '关联订单ID（若已被预订，则记录订单编号）',
    remark          varchar(255)                       null comment '备注信息（例如：拍摄类型、节假日说明等）',
    create_time     datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint fk_schedule_photographer
        foreign key (photographer_id) references photographer (id)
            on delete cascade
)
    comment '摄影师档期表（用于预约与订单绑定）' charset = utf8mb4;

create index fk_schedule_order
    on photographer_schedule (order_no);

