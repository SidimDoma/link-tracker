--liquibase formatted sql
--changeset your_name:4

CREATE TABLE IF NOT EXISTS link_tags (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    link_id BIGINT NOT NULL,
    tag_name VARCHAR(255) NOT NULL,

    CONSTRAINT fk_tag_chat FOREIGN KEY(chat_id) REFERENCES chats(tg_chat_id) ON DELETE CASCADE,

    CONSTRAINT fk_tag_link FOREIGN KEY(link_id) REFERENCES links(id) ON DELETE CASCADE,

    UNIQUE(chat_id, link_id, tag_name)
);
