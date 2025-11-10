create table users
(
    id         bigserial primary key,
    email      varchar(255) not null unique,
    password   varchar(255) not null,
    full_name  varchar(255),
    role       varchar(32)  not null,
    created_at timestamptz default now(),
    updated_at timestamptz default now()
);
create table categories
(
    id   bigserial primary key,
    name varchar(100) not null unique
);
create table products
(
    id          bigserial primary key,
    name        varchar(255) not null,
    description text,
    price_cents int          not null,
    currency    varchar(3)   not null default 'USD',
    sku         varchar(64) unique,
    inventory   int          not null default 0,
    active      boolean      not null default true,
    category_id bigint references categories (id),
    image_url   text,
    created_at  timestamptz           default now(),
    updated_at  timestamptz           default now()
);
create table orders
(
    id                bigserial primary key,
    email             varchar(255) not null,
    total_cents       int          not null,
    currency          varchar(3)   not null default 'USD',
    status            varchar(32)  not null default 'NEW',
    stripe_session_id varchar(255),
    created_at        timestamptz           default now(),
    updated_at        timestamptz           default now()
);
create table order_items
(
    id               bigserial primary key,
    order_id         bigint references orders (id) on delete cascade,
    product_id       bigint references products (id),
    quantity         int not null,
    unit_price_cents int not null
);
create table audit_log
(
    id         bigserial primary key,
    user_id    bigint references users (id),
    action     varchar(128) not null,
    entity     varchar(64),
    entity_id  varchar(64),
    payload    jsonb,
    created_at timestamptz default now()
);

INSERT INTO users (email, password, role)
VALUES ('admin@ecom.com', '$2a$12$UrI42LvsmOc62HYh2F6H3u7PcgSYVNjRTJCw07TRVxFmZ7iR43u.q', 'ADMIN');