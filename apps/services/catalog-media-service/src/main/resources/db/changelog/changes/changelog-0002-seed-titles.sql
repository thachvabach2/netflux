-- changelog-0002-seed-titles.sql
--liquibase formatted sql

--changeset bach:0002-seed-titles context:dev,test
INSERT INTO titles (id, kind, parent_id, ordinal, title, synopsis, genres, release_year, runtime_seconds, status)
VALUES ('01a27929-3061-7093-8bb5-ccd1a05fb98a', 'MOVIE', NULL, NULL, 'Inception', 'A thief who steals secrets...', ARRAY['SCI-FI','THRILLER'], 2010, 8880, 'PUBLISHED');

INSERT INTO titles (id, kind, parent_id, ordinal, title, genres, status)
VALUES ('01a27929-85ef-747f-b0b1-bc217ebb5780', 'SERIES', NULL, NULL, 'Breaking Bad', ARRAY['DRAMA','CRIME'], 'PUBLISHED');

INSERT INTO titles (id, kind, parent_id, ordinal, title, genres, status)
VALUES ('01a27929-fcf8-70c8-ad14-759d1a552142', 'SEASON', '01a27929-85ef-747f-b0b1-bc217ebb5780', 1, 'Season 1', ARRAY[]::varchar array, 'PUBLISHED');

INSERT INTO titles (id, kind, parent_id, ordinal, title, genres, runtime_seconds, status)
VALUES ('01a2792a-30db-70db-a1ea-1a4b45417644', 'EPISODE', '01a27929-fcf8-70c8-ad14-759d1a552142', 1, 'Pilot', ARRAY[]::varchar array, 3480, 'PUBLISHED');
--rollback DELETE FROM titles WHERE id IN ('22222222-2222-2222-2222-000000000101','22222222-2222-2222-2222-000000000001','22222222-2222-2222-2222-222222222222','11111111-1111-1111-1111-111111111111');