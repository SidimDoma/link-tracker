--liquibase formatted sql

--changeset your_name:2
CREATE TABLE IF NOT EXISTS links (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    url TEXT NOT NULL UNIQUE,
    last_check_time TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_update_time TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_links_url ON links(url);
