package com.texasbbq.recipe;

public enum CookingMethod {
    SMOKED,
    GRILLED,
    PIT,
    REVERSE_SEAR;

    public String toApi() {
        return switch (this) {
            case SMOKED -> "smoked";
            case GRILLED -> "grilled";
            case PIT -> "pit";
            case REVERSE_SEAR -> "reverse-sear";
        };
    }

    public static CookingMethod fromApi(String value) {
        if (value == null) {
            throw new IllegalArgumentException("method é obrigatório");
        }
        return switch (value.toLowerCase()) {
            case "smoked" -> SMOKED;
            case "grilled" -> GRILLED;
            case "pit" -> PIT;
            case "reverse-sear", "reverse_sear" -> REVERSE_SEAR;
            default -> throw new IllegalArgumentException("método inválido: " + value);
        };
    }
}
