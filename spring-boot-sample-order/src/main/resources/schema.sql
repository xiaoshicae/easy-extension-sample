create table member (
    user_id varchar(64) primary key,
    level   varchar(16) not null
);

create table orders (
    id           varchar(36) primary key,
    biz_code     varchar(64)              not null,
    user_id      varchar(64)              not null,
    member_level varchar(16)              not null,
    channel      varchar(32)              not null,
    group_id     varchar(64),
    amount       decimal(12, 2)           not null,
    freight      decimal(12, 2)           not null,
    discount     decimal(12, 2)           not null,
    warehouse    varchar(32),
    status       varchar(16)              not null,
    created_at   timestamp with time zone not null
);

-- 团购业务自己的表
create table group_member (
    group_id varchar(64) not null,
    seat     int         not null,
    order_id varchar(36) not null,
    primary key (group_id, seat)
);
