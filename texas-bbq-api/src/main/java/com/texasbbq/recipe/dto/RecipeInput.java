package com.texasbbq.recipe.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecipeInput(
        @NotBlank @Size(max = 180) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 120) String cut,
        @NotBlank String method,
        @NotBlank String difficulty,
        @NotNull @Min(0) Integer prepTimeMin,
        @NotNull @Min(0) Integer cookTimeMin,
        @NotNull @Min(1) Integer servings,
        @NotEmpty List<@NotBlank String> ingredients,
        @NotEmpty List<@NotBlank String> steps,
        String imageUrl,
        List<@NotBlank String> tags
) {}
