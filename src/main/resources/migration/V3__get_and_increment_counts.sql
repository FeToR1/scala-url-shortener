CREATE OR REPLACE FUNCTION increment_click_count(shortUrl TEXT)
    RETURNS TABLE
            (
                user_email   VARCHAR(255),
                original_url TEXT,
                short_url    TEXT,
                clicks_count INT,
                created_at   TIMESTAMP
            )
AS
$$
BEGIN
    RETURN QUERY
        UPDATE links
            SET clicks_count = links.clicks_count + 1
            WHERE links.short_url = shortUrl
            RETURNING links.user_email,
                links.original_url,
                links.short_url,
                links.clicks_count,
                links.created_at;
END;
$$ LANGUAGE plpgsql;
