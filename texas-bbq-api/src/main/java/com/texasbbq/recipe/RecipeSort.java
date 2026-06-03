package com.texasbbq.recipe;

/**
 * Critério de ordenação aceito por {@code GET /api/recipes?sort=...}.
 * Centralizado para que o resource e o service compartilhem o mesmo parser.
 */
public enum RecipeSort {
    RECENT,
    LIKES;

    public static RecipeSort fromApi(String value) {
        if (value == null || value.isBlank()) return RECENT;
        return switch (value.toLowerCase()) {
            case "recent", "recentes", "newest" -> RECENT;
            case "likes", "curtidas", "popular" -> LIKES;
            default -> throw new IllegalArgumentException("sort inválido: " + value);
        };
    }
}
