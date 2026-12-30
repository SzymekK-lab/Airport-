-- M3. Częściowe indeksy unikalne na aktywnych fotelach dopisuje właściciel w db/migration/checkin.
CREATE TABLE checkin.seat (            -- Miejsce
    id           uuid PRIMARY KEY,
    aircraft_id  uuid NOT NULL REFERENCES flights.aircraft (id),
    number       text NOT NULL,
    travel_class text NOT NULL CHECK (travel_class IN ('ECONOMY','BUSINESS')),
    UNIQUE (aircraft_id, number)
);

CREATE TABLE checkin.seat_assignment ( -- PrzydzialMiejsca
    id             uuid PRIMARY KEY,
    participant_id uuid NOT NULL REFERENCES reservations.participant (id),
    flight_id      uuid NOT NULL REFERENCES flights.flight (id),
    seat_id        uuid NOT NULL REFERENCES checkin.seat (id),
    status         text NOT NULL CHECK (status IN ('ACTIVE','RELEASED'))
);

CREATE TABLE checkin.check_in (        -- Odprawa
    id                 uuid PRIMARY KEY,
    participant_id     uuid NOT NULL UNIQUE REFERENCES reservations.participant (id),
    seat_assignment_id uuid NOT NULL UNIQUE REFERENCES checkin.seat_assignment (id),
    channel            text NOT NULL CHECK (channel IN ('ONLINE','DESK')),
    checked_in_at      timestamptz NOT NULL,
    status             text NOT NULL CHECK (status IN ('NOT_STARTED','IN_PROGRESS','COMPLETED','CANCELLED'))
);

CREATE TABLE checkin.boarding_pass (   -- KartaPokladowa
    id          uuid PRIMARY KEY,
    check_in_id uuid NOT NULL UNIQUE REFERENCES checkin.check_in (id),
    number      text NOT NULL UNIQUE,
    qr_token    text NOT NULL UNIQUE,
    status      text NOT NULL CHECK (status IN ('ACTIVE','USED','CANCELLED'))
);

CREATE TABLE checkin.boarding_record ( -- Wejscie
    id               uuid PRIMARY KEY,
    boarding_pass_id uuid NOT NULL UNIQUE REFERENCES checkin.boarding_pass (id),
    gate_id          uuid NOT NULL REFERENCES flights.resource (id),
    boarded_at       timestamptz NOT NULL
);

CREATE TABLE checkin.passenger_flow (  -- Przeplyw
    id           uuid PRIMARY KEY,
    terminal_id  uuid NOT NULL REFERENCES flights.terminal (id),
    zone         text NOT NULL,
    measured_at  timestamptz NOT NULL,
    people       integer NOT NULL CHECK (people >= 0),
    organization text NOT NULL
);
