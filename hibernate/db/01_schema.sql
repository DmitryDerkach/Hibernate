-- 2026: the tables of the course. In 2022 they were created by hand in a local database (the repository had no SQL);
-- reconstructed from the entities. Column names are what CamelCaseToUnderscoresNamingStrategy makes of the fields
-- (birthDate -> birth_date, company -> company_id). Re-runnable: ./run.sh resets the database with this file.
set client_min_messages to warning;

drop table if exists profile, users, company cascade;

-- Company (lesson 23)
create table company
(
    id   serial primary key,
    name varchar(64) not null unique
);

-- User (lessons 2-29): PersonalInfo is embedded (firstname, lastname, birth_date), info is JSON (lesson 9)
create table users
(
    id         bigserial primary key,
    firstname  varchar(128),
    lastname   varchar(128),
    birth_date date,
    username   varchar(128) unique,
    role       varchar(32),
    info       jsonb,
    company_id int references company (id)
);

-- Profile (lessons 30-34): one profile per user - user_id is unique
create table profile
(
    id       bigserial primary key,
    user_id  bigint unique references users (id),
    street   varchar(128),
    language char(2)
);
