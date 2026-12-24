-- PostgreSQL schema + functions (đọc) + procedures (ghi) cho realestate-api (Auth).
-- OTP được lưu trên Redis (có TTL tự động hết hạn), không lưu trong bảng users.

CREATE TABLE IF NOT EXISTS users (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name       VARCHAR(100),
    email           VARCHAR(255) NOT NULL,
    phone           VARCHAR(20),
    password_hash   VARCHAR(100) NOT NULL,
    email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted         BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_users_email ON users (email);
CREATE UNIQUE INDEX IF NOT EXISTS ux_users_phone ON users (phone) WHERE phone IS NOT NULL;

-- ========== READ: FUNCTIONS (SELECT) ==========

CREATE OR REPLACE FUNCTION fn_user_find_by_email(p_email VARCHAR)
RETURNS SETOF users LANGUAGE sql STABLE AS $$
    SELECT * FROM users WHERE email = p_email AND deleted = FALSE;
$$;

CREATE OR REPLACE FUNCTION fn_user_find_by_phone(p_phone VARCHAR)
RETURNS SETOF users LANGUAGE sql STABLE AS $$
    SELECT * FROM users WHERE phone = p_phone AND deleted = FALSE;
$$;

-- ========== WRITE: PROCEDURES (CALL) ==========

CREATE OR REPLACE PROCEDURE sp_user_mark_verified(p_id BIGINT)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE users
    SET email_verified = TRUE,
        updated_at = now()
    WHERE id = p_id;
END $$;
