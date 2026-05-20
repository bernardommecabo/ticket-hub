CREATE TABLE booking (
    id          UUID            NOT NULL,
    event_id    UUID            NOT NULL,
    customer_id UUID            NOT NULL,
    seat_id     VARCHAR(255)    NOT NULL,
    price       NUMERIC(19, 2)  NOT NULL,
    status      VARCHAR(50)     NOT NULL,
    created_at  TIMESTAMP,

    CONSTRAINT pk_booking PRIMARY KEY (id)
);
