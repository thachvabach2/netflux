--liquibase formatted sql

--changeset bach:0001-create-titles
CREATE TABLE titles (
    id              uuid PRIMARY KEY,
    kind            text NOT NULL CHECK (kind IN ('MOVIE','SERIES','SEASON','EPISODE')),
    parent_id       uuid REFERENCES title (id),
    ordinal         integer,
    title           text NOT NULL,
    synopsis        text,
    genres          text[] NOT NULL DEFAULT '{}',
    release_year    integer,
    runtime_seconds integer,
    status          text NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_title_parent ON titles (parent_id);
--rollback DROP TABLE titles;