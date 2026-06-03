package com.texasbbq.recipe.dto;

import java.util.List;

public record RecipeDto(
        String id,
        String title,
        String description,
        String cut,
        String method,
        String difficulty,
        Integer prepTimeMin,
        Integer cookTimeMin,
        Integer servings,
        List<String> ingredients,
        List<String> steps,
        String imageUrl,
        List<String> tags,
        String authorId,
        String createdAt,
        Integer likes,
        List<String> likedBy
) {}
