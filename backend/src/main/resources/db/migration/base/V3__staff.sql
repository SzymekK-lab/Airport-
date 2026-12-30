-- M5
CREATE TABLE staff.department (        -- Dzial
    id   uuid PRIMARY KEY,
    name text NOT NULL UNIQUE
);

CREATE TABLE staff.employee (          -- Pracownik
    id             uuid PRIMARY KEY,
    account_id     uuid NOT NULL UNIQUE REFERENCES core.account (id),
    department_id  uuid NOT NULL REFERENCES staff.department (id),
    number         text NOT NULL UNIQUE,
    position       text NOT NULL,
    qualifications jsonb NOT NULL DEFAULT '[]'
);

CREATE TABLE staff.shift (             -- Zmiana (także nieobecność, pole kind)
    id          uuid PRIMARY KEY,
    employee_id uuid NOT NULL REFERENCES staff.employee (id),
    from_at     timestamptz NOT NULL,
    to_at       timestamptz NOT NULL,
    kind        text NOT NULL,
    CHECK (to_at > from_at)
);
CREATE INDEX ON staff.shift (employee_id);

CREATE TABLE staff.equipment (         -- Wyposazenie
    id       uuid PRIMARY KEY,
    code     text NOT NULL UNIQUE,
    location text NOT NULL,
    status   text NOT NULL,
    type     text NOT NULL
);

-- operation_id wskazuje baggage.ground_operation, klucz obcy dodaje V7
CREATE TABLE staff.task (              -- Zadanie
    id           uuid PRIMARY KEY,
    operation_id uuid,
    type         text NOT NULL,
    zone         text NOT NULL,
    due_at       timestamptz NOT NULL,
    status       text NOT NULL CHECK (status IN ('PENDING','ASSIGNED','IN_PROGRESS','COMPLETED','CANCELLED')),
    description  text NOT NULL
);

CREATE TABLE staff.task_assignment (   -- PrzydzialPracy
    id          uuid PRIMARY KEY,
    employee_id uuid NOT NULL REFERENCES staff.employee (id),
    task_id     uuid NOT NULL REFERENCES staff.task (id),
    from_at     timestamptz NOT NULL,
    to_at       timestamptz NOT NULL,
    CHECK (to_at > from_at)
);
CREATE INDEX ON staff.task_assignment (employee_id);

CREATE TABLE staff.fault (             -- Usterka
    id           uuid PRIMARY KEY,
    resource_id  uuid REFERENCES flights.resource (id),
    equipment_id uuid REFERENCES staff.equipment (id),
    task_id      uuid REFERENCES staff.task (id),
    description  text NOT NULL,
    location     text NOT NULL,
    reported_at  timestamptz NOT NULL,
    status       text NOT NULL
);

CREATE TABLE staff.inspection (        -- Przeglad
    id           uuid PRIMARY KEY,
    equipment_id uuid NOT NULL REFERENCES staff.equipment (id),
    performer_id uuid REFERENCES staff.employee (id),
    due_at       timestamptz NOT NULL,
    performed_at timestamptz,
    result       text
);

-- M1, tutaj ze względu na klucz do pracownika
CREATE TABLE flights.atc_clearance (   -- ZgodaATC
    id            uuid PRIMARY KEY,
    flight_id     uuid NOT NULL REFERENCES flights.flight (id),
    controller_id uuid NOT NULL REFERENCES staff.employee (id),
    kind          text NOT NULL CHECK (kind IN ('TAKEOFF','LANDING','TAXI')),
    issued_at     timestamptz NOT NULL
);
