package com.texasbbq.user;

public enum Role {
    ADMIN,
    PITMASTER,
    USER;

    public String toApi() {
        return switch (this) {
            case ADMIN -> "admin";
            case PITMASTER -> "pitmaster";
            case USER -> "user";
        };
    }

    public static Role fromApi(String value) {
        if (value == null) return USER;
        return switch (value.toLowerCase()) {
            case "admin" -> ADMIN;
            case "pitmaster" -> PITMASTER;
            default -> USER;
        };
    }
}
