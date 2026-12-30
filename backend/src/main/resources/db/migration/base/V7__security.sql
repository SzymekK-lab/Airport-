-- M6
CREATE TABLE security.incident (       -- Incydent
    id           uuid PRIMARY KEY,
    resource_id  uuid REFERENCES flights.resource (id),
    flight_id    uuid REFERENCES flights.flight (id),
    passenger_id uuid REFERENCES reservations.passenger (id),
    reporter_id  uuid NOT NULL REFERENCES staff.employee (id),
    leader_id    uuid REFERENCES staff.employee (id),
    category     text NOT NULL,
    priority     text NOT NULL,
    status       text NOT NULL CHECK (status IN ('REPORTED','ACKNOWLEDGED','IN_PROGRESS','RESOLVED','CLOSED')),
    description  text NOT NULL
);

CREATE TABLE security.intervention (   -- Interwencja
    id           uuid PRIMARY KEY,
    incident_id  uuid NOT NULL REFERENCES security.incident (id),
    employee_id  uuid NOT NULL REFERENCES staff.employee (id),
    occurred_at  timestamptz NOT NULL,
    action       text NOT NULL,
    status_after text NOT NULL
);
CREATE INDEX ON security.intervention (incident_id);

CREATE TABLE security.access_permission ( -- Przepustka
    id          uuid PRIMARY KEY,
    employee_id uuid NOT NULL REFERENCES staff.employee (id),
    zone        text NOT NULL,
    from_at     timestamptz NOT NULL,
    to_at       timestamptz NOT NULL,
    CHECK (to_at > from_at)
);

CREATE TABLE security.airport_service ( -- Usluga
    id        uuid PRIMARY KEY,
    name      text NOT NULL,
    type      text NOT NULL,
    price     numeric(12,2) NOT NULL CHECK (price >= 0),
    available boolean NOT NULL
);

CREATE TABLE security.service_order (  -- Zamowienie
    id             uuid PRIMARY KEY,
    service_id     uuid NOT NULL REFERENCES security.airport_service (id),
    reservation_id uuid NOT NULL REFERENCES reservations.reservation (id),
    from_at        timestamptz,
    to_at          timestamptz,
    status         text NOT NULL
);

CREATE TABLE security.parking (        -- Parking
    id       uuid PRIMARY KEY,
    code     text NOT NULL UNIQUE,
    capacity integer NOT NULL CHECK (capacity > 0),
    location text NOT NULL
);

CREATE TABLE security.parking_reservation ( -- RezerwacjaParkingu
    id         uuid PRIMARY KEY,
    order_id   uuid NOT NULL UNIQUE REFERENCES security.service_order (id),
    parking_id uuid NOT NULL REFERENCES security.parking (id),
    spot       text NOT NULL
);

CREATE TABLE security.complaint (      -- Reklamacja
    id             uuid PRIMARY KEY,
    passenger_id   uuid NOT NULL REFERENCES reservations.passenger (id),
    reservation_id uuid REFERENCES reservations.reservation (id),
    flight_id      uuid REFERENCES flights.flight (id),
    baggage_id     uuid REFERENCES baggage.baggage (id),
    submitted_at   timestamptz NOT NULL,
    description    text NOT NULL,
    status         text NOT NULL,
    response       text
);

ALTER TABLE staff.task
    ADD CONSTRAINT task_operation_fk FOREIGN KEY (operation_id) REFERENCES baggage.ground_operation (id);
