package com.texasbbq.auth;

import com.texasbbq.auth.dto.AuthResponse;
import com.texasbbq.auth.dto.LoginRequest;
import com.texasbbq.auth.dto.RegisterRequest;
import com.texasbbq.auth.dto.UserDto;
import com.texasbbq.common.UnauthorizedException;
import com.texasbbq.user.UserRepository;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.UUID;

@Path("/api/auth")
@Tag(name = "Auth", description = "Cadastro, login e dados do usuário autenticado")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    AuthService authService;

    @Inject
    UserRepository userRepository;

    @Inject
    SecurityIdentity identity;

    @POST
    @Path("/register")
    public Response register(@Valid RegisterRequest body) {
        AuthResponse res = authService.register(body);
        return Response.status(Response.Status.CREATED).entity(res).build();
    }

    @POST
    @Path("/login")
    public AuthResponse login(@Valid LoginRequest body) {
        return authService.login(body);
    }

    @GET
    @Path("/me")
    @Authenticated
    public UserDto me() {
        UUID userId = UUID.fromString(identity.getPrincipal().getName());
        return userRepository.findByIdOptional(userId)
                .map(authService::toDto)
                .orElseThrow(() -> new UnauthorizedException("Usuário do token não existe mais."));
    }
}
