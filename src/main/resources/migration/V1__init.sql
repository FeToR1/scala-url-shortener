CREATE TABLE IF NOT EXISTS users
(
    user_id     UUID PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS links
(
    link_id      UUID PRIMARY KEY,
    user_id      UUID NOT NULL,
    original_url TEXT NOT NULL,
    short_url    TEXT NOT NULL UNIQUE,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    clicks_count INT DEFAULT 0,
    CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);


CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email ON users (email);
CREATE INDEX IF NOT EXISTS idx_links_user_id ON links (user_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_links_short_url ON links (short_url);
CREATE INDEX IF NOT EXISTS idx_links_created_at ON links (created_at);

