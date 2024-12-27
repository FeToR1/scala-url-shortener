CREATE OR REPLACE FUNCTION increment_click_count(shortUrl TEXT)
    RETURNS TABLE (
                      user_email VARCHAR(255),
                      original_url TEXT,
                      short_url TEXT,
                      created_at TIMESTAMP,
                      updated_at TIMESTAMP,
                      clicks_count INT
                  ) AS $$
BEGIN
    UPDATE links
    SET clicks_count = clicks_count + 1
    WHERE short_url = shortUrl
    RETURNING user_email, original_url, short_url, created_at, updated_at, clicks_count;
END;
$$ LANGUAGE plpgsql;
