create table if not exists store (
    id bigint auto_increment primary key,
    brand_id varchar(64) not null,
    code varchar(64) not null,
    name varchar(120) not null,
    address varchar(255) not null,
    phone varchar(32),
    business_hours varchar(64) not null,
    capacity int not null,
    status varchar(32) not null,
    created_at datetime not null,
    updated_at datetime not null,
    unique key uk_store_code (code)
);

create table if not exists member (
    id bigint auto_increment primary key,
    store_id bigint not null,
    name varchar(64) not null,
    phone varchar(32) not null,
    gender varchar(16) not null,
    birthday date,
    source varchar(64),
    tags varchar(255),
    status varchar(32) not null,
    created_at datetime not null,
    updated_at datetime not null,
    unique key uk_member_phone (phone),
    key idx_member_store_id (store_id)
);

create table if not exists card_product (
    id bigint auto_increment primary key,
    name varchar(120) not null,
    type varchar(32) not null,
    price decimal(10, 2) not null,
    valid_days int not null,
    benefits varchar(500),
    cross_store tinyint(1) not null,
    review_required tinyint(1) not null,
    status varchar(32) not null,
    created_at datetime not null,
    updated_at datetime not null
);

create table if not exists card_product_store (
    id bigint auto_increment primary key,
    product_id bigint not null,
    store_id bigint not null,
    key idx_product_store_product_id (product_id),
    key idx_product_store_store_id (store_id)
);

create table if not exists order_info (
    id bigint auto_increment primary key,
    order_no varchar(64) not null,
    member_id bigint not null,
    store_id bigint not null,
    business_type varchar(32) not null,
    total_amount decimal(10, 2) not null,
    payment_channel varchar(32) not null,
    payment_status varchar(32) not null,
    refund_status varchar(32) not null,
    status varchar(32) not null,
    invoice_required tinyint(1) not null,
    remark varchar(255),
    paid_at datetime,
    created_at datetime not null,
    updated_at datetime not null,
    unique key uk_order_info_order_no (order_no),
    key idx_order_info_member_id (member_id),
    key idx_order_info_store_id (store_id),
    key idx_order_info_status (status),
    key idx_order_info_payment_status (payment_status)
);

create table if not exists order_item (
    id bigint auto_increment primary key,
    order_id bigint not null,
    product_id bigint not null,
    product_name varchar(120) not null,
    quantity int not null,
    unit_price decimal(10, 2) not null,
    line_amount decimal(10, 2) not null,
    key idx_order_item_order_id (order_id),
    key idx_order_item_product_id (product_id)
);
