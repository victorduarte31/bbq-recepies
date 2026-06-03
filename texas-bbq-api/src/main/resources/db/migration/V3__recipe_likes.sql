-- Tabela de junção: quem curtiu cada receita.
-- Modelo "user-set" simples: presença = curtido. A contagem de likes
-- é derivada do tamanho do conjunto (sem coluna desnormalizada
-- para evitar drift entre count e estado real).

CREATE TABLE recipe_likes (
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    user_id   UUID NOT NULL REFERENCES users(id)   ON DELETE CASCADE,
    PRIMARY KEY (recipe_id, user_id)
);

CREATE INDEX idx_recipe_likes_user ON recipe_likes (user_id);
