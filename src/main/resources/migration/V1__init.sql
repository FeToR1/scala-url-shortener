CREATE TABLE IF NOT EXISTS users
(
    email      VARCHAR(255) PRIMARY KEY,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS links
(
    short_url    TEXT PRIMARY KEY,
    user_email   VARCHAR(255),
    original_url TEXT NOT NULL,
    clicks_count INT       DEFAULT 0,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- мне кажется, стоит использовать default вместо NOT NULL, даже если это поле не может быть пустым
    CONSTRAINT fk_user_email FOREIGN KEY (user_email) REFERENCES users (email) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_links_user_email ON links (user_email);
CREATE INDEX IF NOT EXISTS idx_links_created_at ON links (created_at);
CREATE INDEX IF NOT EXISTS idx_links_clicks_count ON links (clicks_count);
