--liquibase formatted sql

--changeset bach:0001-create-titles
CREATE TABLE titles (
    id              uuid PRIMARY KEY,
    kind            varchar(20) NOT NULL CHECK (kind IN ('MOVIE','SERIES','SEASON','EPISODE')),
    parent_id       uuid REFERENCES titles (id),
    ordinal         integer,
    title           varchar NOT NULL,
    synopsis        varchar,
    genres          varchar array NOT NULL DEFAULT ARRAY[],
    release_year    integer,
    runtime_seconds integer,
    status          varchar(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    created_at      timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_title_parent ON titles (parent_id);
--rollback DROP TABLE titles;