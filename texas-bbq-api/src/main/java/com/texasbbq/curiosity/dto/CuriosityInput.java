package com.texasbbq.curiosity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CuriosityInput(
        @NotBlank @Size(max = 180) String title,
        @NotBlank String body,
        @NotBlank @Size(max = 80) String category,
        @NotBlank @Size(max = 20) String icon
) {}
