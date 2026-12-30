-- M4
CREATE TABLE baggage.ground_operation ( -- OperacjaNaziemna
    id          uuid PRIMARY KEY,
    flight_id   uuid NOT NULL REFERENCES flights.flight (id),
    kind        text NOT NULL,
    status      text NOT NULL,
    started_at  timestamptz,
    finished_at timestamptz
);
CREATE INDEX ON baggage.ground_operation (flight_id);

CREATE TABLE baggage.equipment_usage ( -- UzycieSprzetu
    id           uuid PRIMARY KEY,
    operation_id uuid NOT NULL REFERENCES baggage.ground_operation (id),
    equipment_id uuid NOT NULL REFERENCES staff.equipment (id),
    from_at      timestamptz NOT NULL,
    to_at        timestamptz
);

CREATE TABLE baggage.baggage (         -- Bagaz
    id             uuid PRIMARY KEY,
    participant_id uuid NOT NULL REFERENCES reservations.participant (id),
    check_in_id    uuid REFERENCES checkin.check_in (id),
    weight_kg      numeric(6,2) NOT NULL CHECK (weight_kg >= 0),
    type           text NOT NULL,
    status         text NOT NULL CHECK (status IN ('REGISTERED','TAGGED','SORTING','IN_TRANSIT',
                       'LOADED','UNLOADED','DELIVERED','LOST','DAMAGED'))
);
CREATE INDEX ON baggage.baggage (participant_id);

CREATE TABLE baggage.baggage_tag (     -- Etykieta
    id         uuid PRIMARY KEY,
    baggage_id uuid NOT NULL UNIQUE REFERENCES baggage.baggage (id),
    code       text NOT NULL UNIQUE,
    created_at timestamptz NOT NULL
);

CREATE TABLE baggage.baggage_movement ( -- RuchBagazu
    id           uuid PRIMARY KEY,
    baggage_id   uuid NOT NULL REFERENCES baggage.baggage (id),
    operation_id uuid REFERENCES baggage.ground_operation (id),
    moved_at     timestamptz NOT NULL,
    status       text NOT NULL
);
CREATE INDEX ON baggage.baggage_movement (baggage_id);

CREATE TABLE baggage.baggage_case (    -- SprawaBagazu
    id          uuid PRIMARY KEY,
    baggage_id  uuid NOT NULL REFERENCES baggage.baggage (id),
    number      text NOT NULL UNIQUE,
    status      text NOT NULL,
    description text NOT NULL
);
