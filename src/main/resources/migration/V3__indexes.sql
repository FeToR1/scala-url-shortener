CREATE UNIQUE INDEX IF NOT EXISTS idx_user_email ON "user" (email);

CREATE INDEX IF NOT EXISTS idx_link_user_id ON "link" (user_id);

CREATE UNIQUE INDEX IF NOT EXISTS idx_link_short_url ON "link" (short_url);

CREATE INDEX IF NOT EXISTS idx_link_created_at ON "link" (created_at);