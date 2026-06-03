package com.texasbbq.auth.dto;

public record AuthResponse(String token, UserDto user) {}
