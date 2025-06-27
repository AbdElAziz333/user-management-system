CREATE TYPE role_enum as ENUM('ROLE_USER', 'ROLE_ADMIN');
CREATE TYPE auth_provider_enum as ENUM('LOCAL', 'GOOGLE');
CREATE TYPE gender_enum as ENUM('MALE', 'FEMALE', 'PREFER_NOT_TO_SAY');

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    email VARCHAR(255) NOT NULL UNIQUE,
    password TEXT,
    gender gender_enum,
    role role_enum DEFAULT 'ROLE_USER' NOT NULL,
    provider_id TEXT,
    auth_provider auth_provider_enum NOT NULL,
    date_of_birth DATE,
    registered_at DATE DEFAULT CURRENT_DATE NOT NULL,
    updated_at DATE
)