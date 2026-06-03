package com.texasbbq.recipe;

public enum Difficulty {
    EASY,
    MEDIUM,
    HARD;

    public String toApi() {
        return name().toLowerCase();
    }

    public static Difficulty fromApi(String value) {
        if (value == null) {
            throw new IllegalArgumentException("difficulty é obrigatório");
        }
        return switch (value.toLowerCase()) {
            case "easy" -> EASY;
            case "medium" -> MEDIUM;
            case "hard" -> HARD;
            default -> throw new IllegalArgumentException("dificuldade inválida: " + value);
        };
    }
}
