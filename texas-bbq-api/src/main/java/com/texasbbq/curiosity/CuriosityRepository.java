package com.texasbbq.curiosity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CuriosityRepository implements PanacheRepositoryBase<Curiosity, UUID> {

    public List<Curiosity> listAllOrdered() {
        return listAll(Sort.by("createdAt", Sort.Direction.Ascending));
    }
}
