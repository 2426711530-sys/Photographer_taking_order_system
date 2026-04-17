create table operation_location
(
    id            bigint auto_increment comment '运营位置ID'
        primary key,
    name          varchar(50)                        not null comment '位置名称',
    code          varchar(50)                        not null comment '位置编码',
    city          varchar(50)                        null comment '城市',
    address       varchar(255)                       null comment '地址描述',
    latitude      decimal(10, 7)                     not null comment '中心纬度',
    longitude     decimal(10, 7)                     not null comment '中心经度',
    radius_meters int      default 1500              not null comment '覆盖半径(米)',
    sort          int      default 0                 not null comment '排序',
    status        tinyint  default 1                 not null comment '状态:0停用,1启用',
    description   varchar(255)                       null comment '运营文案',
    cover_image   varchar(255)                       null comment '封面图',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_operation_location_code
        unique (code)
)
    comment '固定试运营位置表' charset = utf8mb4;

create index idx_operation_location_status_sort
    on operation_location (status, sort);

alter table posts
    add column operation_location_id bigint null comment '运营位置ID' after location;

create index idx_posts_status_location_publish
    on posts (status, operation_location_id, publish_time);

insert into operation_location(name, code, city, address, latitude, longitude, radius_meters, sort, status, description)
values ('观音桥', 'guanyinqiao', '重庆', '重庆市江北区观音桥商圈', 29.5824250, 106.5318120, 2000, 10, 1, '适合城市街拍和轻写真'),
       ('磁器口', 'ciqikou', '重庆', '重庆市沙坪坝区磁器口古镇', 29.5842870, 106.4485170, 1800, 20, 1, '适合古镇人文和情侣约拍'),
       ('洪崖洞', 'hongyadong', '重庆', '重庆市渝中区洪崖洞景区', 29.5633580, 106.5804220, 1800, 30, 1, '适合夜景和旅拍内容');
