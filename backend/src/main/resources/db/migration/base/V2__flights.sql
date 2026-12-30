-- M1. Ograniczenia EXCLUDE na przydziałach dopisuje właściciel modułu w db/migration/flights.
CREATE TABLE flights.airport (         -- Lotnisko
    id      uuid PRIMARY KEY,
    iata    text NOT NULL UNIQUE CHECK (iata ~ '^[A-Z]{3}$'),
    name    text NOT NULL,
    city    text NOT NULL,
    country text NOT NULL
);

CREATE TABLE flights.airline (         -- LiniaLotnicza
    id   uuid PRIMARY KEY,
    iata text NOT NULL UNIQUE,
    name text NOT NULL
);

CREATE TABLE flights.aircraft (        -- Samolot
    id               uuid PRIMARY KEY,
    airline_id       uuid NOT NULL REFERENCES flights.airline (id),
    registration     text NOT NULL UNIQUE,
    model            text NOT NULL,
    capacity         integer NOT NULL CHECK (capacity > 0),
    technical_status text NOT NULL
);

CREATE TABLE flights.flight (          -- Lot
    id                   uuid PRIMARY KEY,
    airline_id           uuid NOT NULL REFERENCES flights.airline (id),
    aircraft_id          uuid REFERENCES flights.aircraft (id),
    departure_airport_id uuid NOT NULL REFERENCES flights.airport (id),
    arrival_airport_id   uuid NOT NULL REFERENCES flights.airport (id),
    number               text NOT NULL,
    departure_at         timestamptz NOT NULL,
    arrival_at           timestamptz NOT NULL,
    status               text NOT NULL CHECK (status IN ('SCHEDULED','DELAYED','BOARDING',
                             'BOARDING_COMPLETED','DEPARTED','ARRIVED','CANCELLED')),
    CHECK (arrival_at > departure_at),
    CHECK (departure_airport_id <> arrival_airport_id)
);
CREATE INDEX ON flights.flight (departure_at);

CREATE TABLE flights.terminal (        -- Terminal
    id         uuid PRIMARY KEY,
    airport_id uuid NOT NULL REFERENCES flights.airport (id),
    name       text NOT NULL
);

CREATE TABLE flights.resource (        -- Zasob
    id          uuid PRIMARY KEY,
    airport_id  uuid NOT NULL REFERENCES flights.airport (id),
    terminal_id uuid REFERENCES flights.terminal (id),
    code        text NOT NULL,
    type        text NOT NULL CHECK (type IN ('GATE','RUNWAY','CHECKIN_DESK','PARKING_STAND','TAXIWAY')),
    status      text NOT NULL,
    UNIQUE (airport_id, type, code)
);

CREATE TABLE flights.resource_allocation ( -- PrzydzialZasobu
    id          uuid PRIMARY KEY,
    flight_id   uuid NOT NULL REFERENCES flights.flight (id),
    resource_id uuid NOT NULL REFERENCES flights.resource (id),
    from_at     timestamptz NOT NULL,
    to_at       timestamptz NOT NULL,
    status      text NOT NULL CHECK (status IN ('ACTIVE','RELEASED')),
    CHECK (to_at > from_at)
);
CREATE INDEX ON flights.resource_allocation (flight_id);

CREATE TABLE flights.flight_history (  -- HistoriaLotu
    id         uuid PRIMARY KEY,
    flight_id  uuid NOT NULL REFERENCES flights.flight (id),
    author_id  uuid NOT NULL REFERENCES core.account (id),
    changed_at timestamptz NOT NULL,
    old_value  text NOT NULL,
    new_value  text NOT NULL,
    field      text NOT NULL
);
CREATE INDEX ON flights.flight_history (flight_id);
