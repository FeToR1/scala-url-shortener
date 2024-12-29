CREATE OR REPLACE FUNCTION increment_click_count(shortUrl TEXT)
    RETURNS TABLE (
                      user_email VARCHAR(255),
                      original_url TEXT,
                      short_url TEXT,
                      clicks_count INT,
                      created_at TIMESTAMP
                  ) AS $$
BEGIN
    UPDATE links
    SET clicks_count = clicks_count + 1
    WHERE short_url = shortUrl
    RETURNING user_email, original_url, short_url, clicks_count, created_at;
END;
$$ LANGUAGE plpgsql;
