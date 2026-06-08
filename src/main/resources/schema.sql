create table if not exists store (
    id bigint auto_increment primary key,
    brand_id varchar(64) not null,
    name varchar(120) not null,
    address varchar(255) not null,
    phone varchar(32),
    status varchar(32) not null,
    created_at datetime not null,
    updated_at datetime not null
);
