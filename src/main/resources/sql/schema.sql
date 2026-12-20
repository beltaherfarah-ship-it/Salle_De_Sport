-- =====================================================================
--  Gym Management System - SQLite schema
--  Executed automatically at startup by DatabaseInitializer.
--  "IF NOT EXISTS" makes the script safe to run on every launch.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Members
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS members (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name        TEXT    NOT NULL,
    last_name         TEXT    NOT NULL,
    email             TEXT    NOT NULL UNIQUE,
    phone             TEXT    NOT NULL,
    membership_type   TEXT    NOT NULL CHECK (membership_type IN ('STUDENT', 'STANDARD', 'PREMIUM')),
    registration_date TEXT    NOT NULL,
    status            TEXT    NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SUSPENDED', 'INACTIVE'))
);

-- ---------------------------------------------------------------------
-- 2. Memberships (subscriptions history: one active membership per member)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS memberships (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id       INTEGER NOT NULL REFERENCES members (id) ON DELETE CASCADE,
    type            TEXT    NOT NULL CHECK (type IN ('STUDENT', 'STANDARD', 'PREMIUM')),
    description     TEXT    NOT NULL,
    monthly_price   REAL    NOT NULL CHECK (monthly_price >= 0),
    duration_months INTEGER NOT NULL CHECK (duration_months > 0),
    benefits        TEXT    NOT NULL,
    start_date      TEXT    NOT NULL,
    end_date        TEXT    NOT NULL,
    active          INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1)),
    CHECK (end_date > start_date)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_memberships_one_active
    ON memberships (member_id) WHERE active = 1;

-- ---------------------------------------------------------------------
-- 3. Courses
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    name             TEXT    NOT NULL,
    description      TEXT    NOT NULL DEFAULT '',
    coach            TEXT    NOT NULL,
    course_date      TEXT    NOT NULL,
    start_time       TEXT    NOT NULL,
    end_time         TEXT    NOT NULL,
    max_capacity     INTEGER NOT NULL CHECK (max_capacity > 0),
    available_places INTEGER NOT NULL CHECK (available_places >= 0),
    CHECK (available_places <= max_capacity),
    CHECK (end_time > start_time),
    UNIQUE (name, course_date, start_time)
);

-- ---------------------------------------------------------------------
-- 4. Reservations
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reservations (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id   INTEGER NOT NULL REFERENCES members (id) ON DELETE CASCADE,
    course_id   INTEGER NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
    status      TEXT    NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')),
    price       REAL    NOT NULL CHECK (price >= 0),
    time_period TEXT    NOT NULL CHECK (time_period IN ('PEAK', 'OFF_PEAK')),
    created_at  TEXT    NOT NULL,
    updated_at  TEXT    NOT NULL
);

-- A member cannot hold two active (pending/confirmed) reservations for the same course
CREATE UNIQUE INDEX IF NOT EXISTS ux_reservations_active
    ON reservations (member_id, course_id) WHERE status IN ('PENDING', 'CONFIRMED');

-- ---------------------------------------------------------------------
-- 5. Notifications history
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id  INTEGER REFERENCES members (id) ON DELETE SET NULL,
    channel    TEXT    NOT NULL CHECK (channel IN ('EMAIL', 'SMS', 'INTERNAL')),
    event_type TEXT    NOT NULL CHECK (event_type IN ('MEMBER_REGISTERED', 'RESERVATION_CONFIRMED',
                                                      'RESERVATION_CANCELLED', 'COURSE_SCHEDULE_CHANGED')),
    recipient  TEXT    NOT NULL,
    message    TEXT    NOT NULL,
    created_at TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS ix_reservations_course ON reservations (course_id);
CREATE INDEX IF NOT EXISTS ix_notifications_member ON notifications (member_id);
