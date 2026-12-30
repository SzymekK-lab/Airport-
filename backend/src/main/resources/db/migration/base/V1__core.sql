-- Model z Laboratorium 3. Pliki z katalogu base są zamknięte: nie edytujemy ich po scaleniu.
-- Zmianę swojej tabeli dopisz nową migracją w katalogu swojego modułu.
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE SCHEMA core;
CREATE SCHEMA flights;
CREATE SCHEMA staff;
CREATE SCHEMA reservations;
CREATE SCHEMA checkin;
CREATE SCHEMA baggage;
CREATE SCHEMA security;

CREATE TABLE core.account (            -- Konto
    id            uuid PRIMARY KEY,
    email         text NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash text NOT NULL,
    active        boolean NOT NULL DEFAULT true,
    first_name    text NOT NULL,
    last_name     text NOT NULL
);

CREATE TABLE core.role (               -- Rola
    id          uuid PRIMARY KEY,
    name        text NOT NULL UNIQUE,
    permissions jsonb NOT NULL DEFAULT '[]'
);

CREATE TABLE core.account_role (       -- RolaKonta
    id         uuid PRIMARY KEY,
    account_id uuid NOT NULL REFERENCES core.account (id),
    role_id    uuid NOT NULL REFERENCES core.role (id),
    UNIQUE (account_id, role_id)
);

CREATE TABLE core.session (            -- Sesja
    id         uuid PRIMARY KEY,
    account_id uuid NOT NULL REFERENCES core.account (id),
    token_hash text NOT NULL UNIQUE,
    expires_at timestamptz NOT NULL,
    revoked    boolean NOT NULL DEFAULT false
);
CREATE INDEX ON core.session (account_id);

CREATE TABLE core.setting (            -- Konfiguracja
    id         uuid PRIMARY KEY,
    key        text NOT NULL UNIQUE,
    value      text NOT NULL,
    author_id  uuid NOT NULL REFERENCES core.account (id),
    changed_at timestamptz NOT NULL
);

CREATE TABLE core.audit_event (        -- Zdarzenie
    id             uuid PRIMARY KEY,
    account_id     uuid REFERENCES core.account (id),
    process        text,
    occurred_at    timestamptz NOT NULL,
    kind           text NOT NULL,
    level          text NOT NULL,
    object_id      uuid,
    component      text NOT NULL,
    correlation_id uuid,
    description    text NOT NULL
);
CREATE INDEX ON core.audit_event (occurred_at);

CREATE TABLE core.notification (       -- Powiadomienie
    id              uuid PRIMARY KEY,
    recipient_id    uuid NOT NULL REFERENCES core.account (id),
    event_key       text NOT NULL,
    content         text NOT NULL,
    status          text NOT NULL,
    created_at      timestamptz NOT NULL,
    read_at         timestamptz,
    attempts        integer NOT NULL DEFAULT 0,
    next_attempt_at timestamptz,
    error           text
);

CREATE TABLE core.report (             -- Raport
    id         uuid PRIMARY KEY,
    author_id  uuid NOT NULL REFERENCES core.account (id),
    type       text NOT NULL,
    date_from  date NOT NULL,
    date_to    date NOT NULL,
    created_at timestamptz NOT NULL,
    filters    jsonb NOT NULL DEFAULT '{}'
);
