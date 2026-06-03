package com.texasbbq.recipe;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @Column(name = "title", nullable = false, length = 180)
    public String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    public String description;

    @Column(name = "cut", nullable = false, length = 120)
    public String cut;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 30)
    public CookingMethod method;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 20)
    public Difficulty difficulty;

    @Column(name = "prep_time_min", nullable = false)
    public Integer prepTimeMin;

    @Column(name = "cook_time_min", nullable = false)
    public Integer cookTimeMin;

    @Column(name = "servings", nullable = false)
    public Integer servings;

    @Column(name = "image_url", columnDefinition = "TEXT")
    public String imageUrl;

    @Column(name = "author_id", nullable = false)
    public UUID authorId;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_ingredients", joinColumns = @JoinColumn(name = "recipe_id"))
    @OrderColumn(name = "idx")
    @Column(name = "ingredient", nullable = false, columnDefinition = "TEXT")
    public List<String> ingredients = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_steps", joinColumns = @JoinColumn(name = "recipe_id"))
    @OrderColumn(name = "idx")
    @Column(name = "step", nullable = false, columnDefinition = "TEXT")
    public List<String> steps = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_tags", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "tag", nullable = false, length = 80)
    public Set<String> tags = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_likes", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "user_id", nullable = false)
    public Set<UUID> likedBy = new HashSet<>();

    public boolean isOwnedBy(UUID userId) {
        return authorId.equals(userId);
    }

    public void assertCanBeModifiedBy(UUID requesterId, boolean isAdmin) {
        if (!isAdmin && !isOwnedBy(requesterId)) {
            throw new com.texasbbq.common.UnauthorizedException("Você não é o autor desta receita.");
        }
    }

    public void toggleLikeBy(UUID userId) {
        if (!likedBy.remove(userId)) {
            likedBy.add(userId);
        }
    }
}
