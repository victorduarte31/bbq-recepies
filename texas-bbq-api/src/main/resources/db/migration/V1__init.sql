CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(120) NOT NULL,
    email           VARCHAR(180) NOT NULL UNIQUE,
    password_hash   VARCHAR(120) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users (LOWER(email));

CREATE TABLE recipes (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title           VARCHAR(180) NOT NULL,
    description     TEXT         NOT NULL,
    cut             VARCHAR(120) NOT NULL,
    method          VARCHAR(30)  NOT NULL,
    difficulty      VARCHAR(20)  NOT NULL,
    prep_time_min   INTEGER      NOT NULL,
    cook_time_min   INTEGER      NOT NULL,
    servings        INTEGER      NOT NULL,
    image_url       TEXT,
    author_id       UUID         NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_recipes_author ON recipes (author_id);
CREATE INDEX idx_recipes_created ON recipes (created_at DESC);

CREATE TABLE recipe_ingredients (
    recipe_id   UUID    NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    idx         INTEGER NOT NULL,
    ingredient  TEXT    NOT NULL,
    PRIMARY KEY (recipe_id, idx)
);

CREATE TABLE recipe_steps (
    recipe_id   UUID    NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    idx         INTEGER NOT NULL,
    step        TEXT    NOT NULL,
    PRIMARY KEY (recipe_id, idx)
);

CREATE TABLE recipe_tags (
    recipe_id   UUID         NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    tag         VARCHAR(80)  NOT NULL,
    PRIMARY KEY (recipe_id, tag)
);

CREATE TABLE curiosities (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title       VARCHAR(180) NOT NULL,
    body        TEXT         NOT NULL,
    category    VARCHAR(80)  NOT NULL,
    icon        VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
