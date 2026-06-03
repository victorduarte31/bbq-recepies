package com.texasbbq.recipe;

import com.texasbbq.recipe.dto.RecipeDto;
import com.texasbbq.recipe.dto.RecipeInput;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class RecipeMapper {

    public RecipeDto toDto(Recipe r) {
        List<String> likedByIds = r.likedBy.stream().map(UUID::toString).toList();
        return new RecipeDto(
                r.id.toString(),
                r.title,
                r.description,
                r.cut,
                r.method.toApi(),
                r.difficulty.toApi(),
                r.prepTimeMin,
                r.cookTimeMin,
                r.servings,
                new ArrayList<>(r.ingredients),
                new ArrayList<>(r.steps),
                r.imageUrl,
                new ArrayList<>(r.tags),
                r.authorId.toString(),
                r.createdAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                likedByIds.size(),
                likedByIds
        );
    }

    public Recipe newEntity(RecipeInput in, UUID authorId) {
        Recipe r = new Recipe();
        r.id = UUID.randomUUID();
        applyInput(r, in);
        r.authorId = authorId;
        r.createdAt = OffsetDateTime.now();
        return r;
    }

    public void applyInput(Recipe r, RecipeInput in) {
        r.title = in.title().trim();
        r.description = in.description().trim();
        r.cut = in.cut().trim();
        r.method = CookingMethod.fromApi(in.method());
        r.difficulty = Difficulty.fromApi(in.difficulty());
        r.prepTimeMin = in.prepTimeMin();
        r.cookTimeMin = in.cookTimeMin();
        r.servings = in.servings();
        r.imageUrl = in.imageUrl() == null ? null : in.imageUrl().trim();
        r.ingredients = new ArrayList<>(in.ingredients());
        r.steps = new ArrayList<>(in.steps());
        r.tags = in.tags() == null ? new HashSet<>() : new HashSet<>(in.tags());
    }

    public List<RecipeDto> toDtoList(List<Recipe> recipes) {
        return recipes.stream().map(this::toDto).toList();
    }
}
