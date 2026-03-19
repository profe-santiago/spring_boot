CREATE TABLE users (
                       id         BIGSERIAL    PRIMARY KEY,
                       name       VARCHAR(100) NOT NULL,
                       email      VARCHAR(255) NOT NULL UNIQUE,
                       is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);