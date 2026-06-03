package com.texasbbq.recipe;

import com.texasbbq.common.NotFoundException;
import com.texasbbq.common.PageResponse;
import com.texasbbq.recipe.dto.RecipeDto;
import com.texasbbq.recipe.dto.RecipeInput;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class RecipeService {

    @Inject
    RecipeRepository repository;

    @Inject
    RecipeMapper mapper;

    public PageResponse<RecipeDto> list(RecipeSort sort, int page, int size) {
        List<Recipe> recipes = switch (sort) {
            case LIKES -> repository.listOrderedByLikes(page, size);
            case RECENT -> repository.listOrdered(page, size);
        };
        long total = repository.count();
        return PageResponse.of(mapper.toDtoList(recipes), page, size, total);
    }

    public RecipeDto get(UUID id) {
        return mapper.toDto(findOrThrow(id));
    }

    @Transactional
    public RecipeDto create(RecipeInput input, UUID authorId) {
        Recipe r = mapper.newEntity(input, authorId);
        repository.persist(r);
        return mapper.toDto(r);
    }

    @Transactional
    public RecipeDto update(UUID id, RecipeInput input, UUID requesterId, boolean isAdmin) {
        Recipe r = findOrThrow(id);
        r.assertCanBeModifiedBy(requesterId, isAdmin);
        mapper.applyInput(r, input);
        return mapper.toDto(r);
    }

    @Transactional
    public void delete(UUID id, UUID requesterId, boolean isAdmin) {
        Recipe r = findOrThrow(id);
        r.assertCanBeModifiedBy(requesterId, isAdmin);
        repository.delete(r);
    }

    @Transactional
    public RecipeDto toggleLike(UUID recipeId, UUID userId) {
        Recipe r = findOrThrow(recipeId);
        r.toggleLikeBy(userId);
        return mapper.toDto(r);
    }

    private Recipe findOrThrow(UUID id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Receita não encontrada."));
    }
}
