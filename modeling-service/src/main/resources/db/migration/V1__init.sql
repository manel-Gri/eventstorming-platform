create table app_user (
    id            uuid primary key,
    name          varchar(120) not null,
    email         varchar(254) not null unique,
    password_hash varchar(100) not null,
    created_at    timestamptz  not null
);

create table workshop (
    id          uuid primary key,
    name        varchar(120) not null,
    description varchar(500) not null,
    owner_id    uuid         not null references app_user (id),
    created_at  timestamptz  not null
);

create table workshop_member (
    workshop_id uuid not null references workshop (id) on delete cascade,
    user_id     uuid not null references app_user (id),
    primary key (workshop_id, user_id)
);
create index workshop_member_user_idx on workshop_member (user_id);

-- Actor, ExternalSystem et StickyNote partagent la même table ; "kind" les distingue.
create table board_element (
    id          uuid primary key,
    seq         bigint generated always as identity,
    workshop_id uuid             not null references workshop (id) on delete cascade,
    kind        varchar(20)      not null
        check (kind in ('ACTOR', 'SYSTEM', 'EVENT', 'COMMAND', 'AGGREGATE', 'POLICY', 'READ_MODEL')),
    label       varchar(120)     not null,
    x           double precision not null,
    y           double precision not null
);
create index board_element_workshop_idx on board_element (workshop_id);

create table link (
    id          uuid primary key,
    seq         bigint generated always as identity,
    workshop_id uuid not null references workshop (id) on delete cascade,
    source_id   uuid not null references board_element (id) on delete cascade,
    target_id   uuid not null references board_element (id) on delete cascade,
    unique (source_id, target_id)
);
create index link_workshop_idx on link (workshop_id);
create index link_target_idx on link (target_id);

-- Messages en attente de publication vers Kafka ou RabbitMQ.
create table outbox (
    id          bigint generated always as identity primary key,
    channel     varchar(10)  not null,
    destination varchar(100) not null,
    message_key varchar(100) not null,
    payload     text         not null,
    created_at  timestamptz  not null default now()
);
create index outbox_channel_idx on outbox (channel, id);
