create table activity_log (
    id          uuid primary key, -- identifiant de l'événement Kafka : garantit l'idempotence
    seq         bigint generated always as identity,
    workshop_id uuid         not null,
    type        varchar(60)  not null,
    user_id     uuid         not null,
    user_name   varchar(120) not null,
    summary     varchar(500) not null,
    occurred_at timestamptz  not null
);
create index activity_log_workshop_idx on activity_log (workshop_id, seq desc);

-- Copie locale du board, alimentée par les événements, utilisée par la validation.
create table board_projection (
    workshop_id uuid primary key,
    board       jsonb not null
);

create table validation_report (
    workshop_id uuid primary key,
    status      varchar(30) not null,
    report      jsonb       not null
);

create table export_document (
    id           uuid primary key,
    workshop_id  uuid        not null,
    requested_by uuid        not null,
    format       varchar(20) not null,
    content      text        not null,
    requested_at timestamptz not null,
    completed_at timestamptz not null
);
create index export_document_workshop_idx on export_document (workshop_id, completed_at desc);

create table notification (
    id            uuid primary key,
    recipient_id  uuid         not null,
    workshop_id   uuid         not null,
    workshop_name varchar(120) not null,
    message       varchar(700) not null,
    created_at    timestamptz  not null,
    is_read       boolean      not null
);
create index notification_recipient_idx on notification (recipient_id, created_at desc);
