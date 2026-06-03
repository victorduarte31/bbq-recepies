package com.texasbbq.curiosity;

import com.texasbbq.common.NotFoundException;
import com.texasbbq.curiosity.dto.CuriosityDto;
import com.texasbbq.curiosity.dto.CuriosityInput;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Path("/api/curiosities")
@Tag(name = "Curiosities", description = "Curiosidades sobre o churrasco texano")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuriosityResource {

    @Inject
    CuriosityRepository repository;

    @GET
    public List<CuriosityDto> list() {
        return repository.listAllOrdered().stream().map(this::toDto).toList();
    }

    @GET
    @Path("/{id}")
    public CuriosityDto get(@PathParam("id") UUID id) {
        return repository.findByIdOptional(id)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Curiosidade não encontrada."));
    }

    @POST
    @RolesAllowed({"ADMIN", "PITMASTER"})
    @Transactional
    public Response create(@Valid CuriosityInput body) {
        Curiosity c = new Curiosity();
        c.title = body.title().trim();
        c.body = body.body().trim();
        c.category = body.category().trim();
        c.icon = body.icon().trim();
        c.createdAt = OffsetDateTime.now();
        repository.persist(c);
        return Response.status(Response.Status.CREATED).entity(toDto(c)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Transactional
    public Response delete(@PathParam("id") UUID id) {
        Curiosity c = repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Curiosidade não encontrada."));
        repository.delete(c);
        return Response.noContent().build();
    }

    private CuriosityDto toDto(Curiosity c) {
        return new CuriosityDto(c.id.toString(), c.title, c.body, c.category, c.icon);
    }
}
