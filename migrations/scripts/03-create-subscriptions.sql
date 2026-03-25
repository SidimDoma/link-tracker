--liquibase formatted sql

--changeset your_name:3
CREATE TABLE IF NOT EXISTS subscriptions (
    chat_id BIGINT REFERENCES chats(id) ON DELETE CASCADE,
    link_id BIGINT REFERENCES links(id) ON DELETE CASCADE,
    tags TEXT[] DEFAULT '{}',
    PRIMARY KEY (chat_id, link_id)
);
