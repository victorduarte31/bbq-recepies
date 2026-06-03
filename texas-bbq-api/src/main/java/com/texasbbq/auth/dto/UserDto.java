package com.texasbbq.auth.dto;

public record UserDto(
        String id,
        String name,
        String email,
        String role
) {}
