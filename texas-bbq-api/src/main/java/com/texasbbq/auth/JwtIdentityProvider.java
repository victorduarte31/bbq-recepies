package com.texasbbq.auth;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.IdentityProvider;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.TokenAuthenticationRequest;
import io.quarkus.security.runtime.QuarkusPrincipal;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class JwtIdentityProvider implements IdentityProvider<TokenAuthenticationRequest> {

    @Inject
    JwtService jwtService;

    @Override
    public Class<TokenAuthenticationRequest> getRequestType() {
        return TokenAuthenticationRequest.class;
    }

    @Override
    public Uni<SecurityIdentity> authenticate(TokenAuthenticationRequest request,
                                              AuthenticationRequestContext context) {
        return Uni.createFrom().item(() -> {
            try {
                JwtService.ParsedToken parsed = jwtService.parse(request.getToken().getToken());
                return QuarkusSecurityIdentity.builder()
                        .setPrincipal(new QuarkusPrincipal(parsed.userId().toString()))
                        .addRole(parsed.role().name())
                        .addAttribute("email", parsed.email())
                        .addAttribute("name", parsed.name())
                        .addAttribute("userId", parsed.userId())
                        .build();
            } catch (JwtService.InvalidTokenException e) {
                throw new AuthenticationFailedException(e.getMessage());
            }
        });
    }
}
