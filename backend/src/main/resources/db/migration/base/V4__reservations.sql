-- M2
CREATE TABLE reservations.passenger (  -- Pasazer
    id              uuid PRIMARY KEY,
    account_id      uuid UNIQUE REFERENCES core.account (id),
    first_name      text NOT NULL,
    last_name       text NOT NULL,
    document_number text NOT NULL,
    birth_date      date NOT NULL
);

CREATE TABLE reservations.passenger_contact ( -- Kontakt
    id           uuid PRIMARY KEY,
    passenger_id uuid NOT NULL REFERENCES reservations.passenger (id),
    channel      text NOT NULL,
    value        text NOT NULL
);

CREATE TABLE reservations.reservation ( -- Rezerwacja
    id         uuid PRIMARY KEY,
    buyer_id   uuid NOT NULL REFERENCES reservations.passenger (id),
    flight_id  uuid NOT NULL REFERENCES flights.flight (id),
    pnr        text NOT NULL UNIQUE CHECK (pnr ~ '^[A-Z0-9]{6}$'),
    status     text NOT NULL CHECK (status IN ('PENDING','CONFIRMED','CANCELLED','EXPIRED')),
    amount     numeric(12,2) NOT NULL CHECK (amount >= 0),
    currency   text NOT NULL,
    created_at timestamptz NOT NULL
);
CREATE INDEX ON reservations.reservation (flight_id);
CREATE INDEX ON reservations.reservation (buyer_id);

CREATE TABLE reservations.participant ( -- Uczestnik
    id             uuid PRIMARY KEY,
    reservation_id uuid NOT NULL REFERENCES reservations.reservation (id),
    passenger_id   uuid NOT NULL REFERENCES reservations.passenger (id),
    fare           text NOT NULL,
    travel_class   text NOT NULL CHECK (travel_class IN ('ECONOMY','BUSINESS')),
    UNIQUE (reservation_id, passenger_id)
);

CREATE TABLE reservations.ticket (     -- Bilet
    id             uuid PRIMARY KEY,
    participant_id uuid NOT NULL UNIQUE REFERENCES reservations.participant (id),
    number         text NOT NULL UNIQUE,
    price          numeric(12,2) NOT NULL
);

CREATE TABLE reservations.payment (    -- Platnosc
    id             uuid PRIMARY KEY,
    reservation_id uuid NOT NULL REFERENCES reservations.reservation (id),
    transaction_id text NOT NULL UNIQUE,
    amount         numeric(12,2) NOT NULL,
    currency       text NOT NULL,
    method         text NOT NULL,
    status         text NOT NULL CHECK (status IN ('PENDING','COMPLETED','FAILED','REFUNDED')),
    created_at     timestamptz NOT NULL
);
CREATE INDEX ON reservations.payment (reservation_id);
