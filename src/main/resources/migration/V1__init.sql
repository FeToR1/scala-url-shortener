CREATE TABLE IF NOT EXISTS users
(
    email       VARCHAR(255) PRIMARY KEY,

    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS links
(
    short_url    TEXT PRIMARY KEY ,

    user_email        VARCHAR(255) NOT NULL,
    original_url TEXT NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    clicks_count INT DEFAULT 0,
    CONSTRAINT fk_email FOREIGN KEY (user_email) REFERENCES users (email) ON DELETE CASCADE
);


CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);

CREATE INDEX IF NOT EXISTS idx_links_email ON links(user_email);
CREATE INDEX IF NOT EXISTS idx_links_created_at ON links(created_at);
CREATE INDEX IF NOT EXISTS idx_links_clicks_count ON links(clicks_count);