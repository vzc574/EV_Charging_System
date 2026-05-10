-- Run as EV_USER/EV_PASS

-- These may already exist from your previous step.
-- If Oracle says column already exists or table already exists, ignore that error and continue.

ALTER TABLE charging_stations ADD (
    station_name VARCHAR2(100),
    latitude NUMBER(10,6),
    longitude NUMBER(10,6),
    charger_type VARCHAR2(50),
    price_per_min NUMBER(8,2),
    owner_id NUMBER
);

CREATE TABLE station_feedback (
    feedback_id NUMBER PRIMARY KEY,
    driver_name VARCHAR2(100),
    station_name VARCHAR2(100),
    rating NUMBER,
    feedback_text VARCHAR2(500),
    feedback_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reservations (
    reservation_id NUMBER PRIMARY KEY,
    driver_name VARCHAR2(100),
    station_name VARCHAR2(100),
    reserve_time TIMESTAMP,
    status VARCHAR2(20)
);
