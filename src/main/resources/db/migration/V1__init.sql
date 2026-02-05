CREATE TABLE user_profiles (
    telegram_user_id BIGINT PRIMARY KEY,
    level VARCHAR(10) NOT NULL,
    mode VARCHAR(20) NOT NULL,
    goal VARCHAR(20) NOT NULL,
    explanation_language VARCHAR(10) NOT NULL,
    topic TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE conversation_messages (
    id BIGSERIAL PRIMARY KEY,
    telegram_user_id BIGINT NOT NULL,
    direction VARCHAR(10) NOT NULL,
    content_type VARCHAR(10) NOT NULL,
    text_content TEXT,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_messages_user ON conversation_messages (telegram_user_id);
