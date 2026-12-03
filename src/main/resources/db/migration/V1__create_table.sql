CREATE TABLE users
(
    id BIGINT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    role VARCHAR(255) NOT NULL DEFAULT 'USER'
);

CREATE TABLE projects
(
    id      BIGINT PRIMARY KEY,
    user_id BIGINT       NOT NULL,
    name    VARCHAR(255) NOT NULL,
    CONSTRAINT fk_projects_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);

CREATE TABLE sources
(
    id              BIGINT PRIMARY KEY,
    url             TEXT UNIQUE NOT NULL,
    status          TEXT DEFAULT 'active',
    last_fetched_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE project_sources
(
    project_id BIGINT REFERENCES projects (id) ON DELETE CASCADE,
    source_id  BIGINT REFERENCES sources (id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    PRIMARY KEY (project_id, source_id)
);

CREATE TABLE tags
(
    id  BIGINT PRIMARY KEY,
    tag TEXT UNIQUE NOT NULL
);

CREATE TABLE project_tags
(
    project_id BIGINT REFERENCES projects (id) ON DELETE CASCADE,
    tag_id     BIGINT REFERENCES tags (id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    PRIMARY KEY (project_id, tag_id)
);