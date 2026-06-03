package com.texasbbq.recipe;

import com.texasbbq.common.ErrorResponse;
import com.texasbbq.common.PageResponse;
import com.texasbbq.recipe.dto.RecipeDto;
import com.texasbbq.recipe.dto.RecipeInput;
import com.texasbbq.user.Role;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.UUID;

@Path("/api/recipes")
@Tag(name = "Recipes", description = "Receitas de churrasco texano")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RecipeResource {

    @Inject
    RecipeService service;

    @Inject
    SecurityIdentity identity;

    @GET
    @Operation(
            summary = "Lista receitas",
            description = "Retorna todas as receitas. Use ?sort=likes para ordenar pelas mais curtidas."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Página de receitas",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = PageResponse.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Parâmetro sort inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public PageResponse<RecipeDto> list(
            @Parameter(
                    description = "Critério de ordenação: 'recent' (padrão) ou 'likes'.",
                    schema = @Schema(type = SchemaType.STRING, enumeration = {"recent", "likes"}, defaultValue = "recent")
            )
            @QueryParam("sort") @DefaultValue("recent") String sort,
            @Parameter(description = "Página (0-based).", schema = @Schema(type = SchemaType.INTEGER, defaultValue = "0"))
            @QueryParam("page") @DefaultValue("0") int page,
            @Parameter(description = "Tamanho da página (1-100).", schema = @Schema(type = SchemaType.INTEGER, defaultValue = "20"))
            @QueryParam("size") @DefaultValue("20") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        return service.list(RecipeSort.fromApi(sort), safePage, safeSize);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Detalhe da receita", description = "Retorna a receita pelo seu identificador.")
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Receita encontrada",
                    content = @Content(schema = @Schema(implementation = RecipeDto.class))
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Receita não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public RecipeDto get(@PathParam("id") UUID id) {
        return service.get(id);
    }

    @POST
    @Authenticated
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cria uma nova receita", description = "Requer autenticação. O autor será o usuário do token.")
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Receita criada",
                    content = @Content(schema = @Schema(implementation = RecipeDto.class))
            ),
            @APIResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @APIResponse(responseCode = "401", description = "Não autenticado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response create(@Valid RecipeInput body) {
        UUID userId = UUID.fromString(identity.getPrincipal().getName());
        RecipeDto created = service.create(body, userId);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Authenticated
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Atualiza uma receita",
            description = "Permitido apenas para o autor da receita (admins também podem moderar)."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Receita atualizada",
                    content = @Content(schema = @Schema(implementation = RecipeDto.class))
            ),
            @APIResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @APIResponse(responseCode = "401", description = "Não autenticado ou não é o autor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @APIResponse(responseCode = "404", description = "Receita não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public RecipeDto update(@PathParam("id") UUID id, @Valid RecipeInput body) {
        UUID userId = UUID.fromString(identity.getPrincipal().getName());
        boolean isAdmin = identity.hasRole(Role.ADMIN.name());
        return service.update(id, body, userId, isAdmin);
    }

    @DELETE
    @Path("/{id}")
    @Authenticated
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Remove uma receita",
            description = "Permitido apenas para o autor da receita (admins também podem moderar)."
    )
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Receita removida"),
            @APIResponse(responseCode = "401", description = "Não autenticado ou não é o autor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @APIResponse(responseCode = "404", description = "Receita não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response delete(@PathParam("id") UUID id) {
        UUID userId = UUID.fromString(identity.getPrincipal().getName());
        boolean isAdmin = identity.hasRole(Role.ADMIN.name());
        service.delete(id, userId, isAdmin);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/like")
    @Authenticated
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Liga/desliga o like da receita",
            description = "Operação toggle: se o usuário já curtiu, o like é removido; caso contrário, é adicionado. Retorna a receita atualizada."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Receita atualizada com a contagem de likes em dia",
                    content = @Content(schema = @Schema(implementation = RecipeDto.class))
            ),
            @APIResponse(responseCode = "401", description = "Não autenticado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @APIResponse(responseCode = "404", description = "Receita não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public RecipeDto toggleLike(@PathParam("id") UUID id) {
        UUID userId = UUID.fromString(identity.getPrincipal().getName());
        return service.toggleLike(id, userId);
    }
}
