-- PostgreSQL schema + functions (đọc) + procedures (ghi) cho realestate-api.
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

-- ========== PROJECTS & NEWS (READ ONLY) ==========

CREATE TABLE IF NOT EXISTS projects (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name              VARCHAR(255) NOT NULL,
    slug              VARCHAR(255) NOT NULL,
    thumbnail_url     VARCHAR(500),
    developer         VARCHAR(255),
    area              VARCHAR(255),
    project_type      VARCHAR(50)  NOT NULL,
    status_code       VARCHAR(50)  NOT NULL,
    is_hot            BOOLEAN      NOT NULL DEFAULT FALSE,
    short_description TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted           BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_projects_slug ON projects (slug);
CREATE INDEX IF NOT EXISTS ix_projects_created_at ON projects (created_at DESC);

CREATE TABLE IF NOT EXISTS news (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    slug              VARCHAR(255) NOT NULL,
    thumbnail_url     VARCHAR(500),
    short_description TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted           BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_news_slug ON news (slug);
CREATE INDEX IF NOT EXISTS ix_news_created_at ON news (created_at DESC);

CREATE OR REPLACE FUNCTION fn_project_search(
    p_name      VARCHAR,
    p_developer VARCHAR,
    p_area      VARCHAR,
    p_type      VARCHAR,
    p_status    VARCHAR,
    p_limit     INT,
    p_offset    INT
)
RETURNS SETOF projects LANGUAGE sql STABLE AS $$
    SELECT * FROM projects
    WHERE deleted = FALSE
      AND (p_name      IS NULL OR p_name      = '' OR name      ILIKE '%' || p_name      || '%')
      AND (p_developer IS NULL OR p_developer = '' OR developer ILIKE '%' || p_developer || '%')
      AND (p_area      IS NULL OR p_area      = '' OR area      ILIKE '%' || p_area      || '%')
      AND (p_type      IS NULL OR p_type      = '' OR project_type = p_type)
      AND (p_status    IS NULL OR p_status    = '' OR status_code  = p_status)
    ORDER BY created_at DESC
    LIMIT p_limit OFFSET p_offset;
$$;

CREATE OR REPLACE FUNCTION fn_project_count(
    p_name      VARCHAR,
    p_developer VARCHAR,
    p_area      VARCHAR,
    p_type      VARCHAR,
    p_status    VARCHAR
)
RETURNS BIGINT LANGUAGE sql STABLE AS $$
    SELECT COUNT(*) FROM projects
    WHERE deleted = FALSE
      AND (p_name      IS NULL OR p_name      = '' OR name      ILIKE '%' || p_name      || '%')
      AND (p_developer IS NULL OR p_developer = '' OR developer ILIKE '%' || p_developer || '%')
      AND (p_area      IS NULL OR p_area      = '' OR area      ILIKE '%' || p_area      || '%')
      AND (p_type      IS NULL OR p_type      = '' OR project_type = p_type)
      AND (p_status    IS NULL OR p_status    = '' OR status_code  = p_status);
$$;

CREATE OR REPLACE FUNCTION fn_project_find_hot()
RETURNS SETOF projects LANGUAGE sql STABLE AS $$
    SELECT * FROM projects
    WHERE deleted = FALSE AND is_hot = TRUE
    ORDER BY created_at DESC;
$$;

CREATE OR REPLACE FUNCTION fn_news_latest(p_limit INT)
RETURNS SETOF news LANGUAGE sql STABLE AS $$
    SELECT * FROM news
    WHERE deleted = FALSE
    ORDER BY created_at DESC
    LIMIT p_limit;
$$;
