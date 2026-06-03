package com.texasbbq.recipe;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class RecipeRepository implements PanacheRepositoryBase<Recipe, UUID> {

    public List<Recipe> listOrdered(int page, int size) {
        return findAll(Sort.by("createdAt", Sort.Direction.Descending))
                .page(Page.of(page, size))
                .list();
    }

    public List<Recipe> listOrderedByLikes(int page, int size) {
        return getEntityManager()
                .createQuery(
                        "select r from Recipe r " +
                                "order by size(r.likedBy) desc, r.createdAt desc",
                        Recipe.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }
}
