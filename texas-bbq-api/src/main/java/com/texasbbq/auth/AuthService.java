package com.texasbbq.auth;

import com.texasbbq.auth.dto.AuthResponse;
import com.texasbbq.auth.dto.LoginRequest;
import com.texasbbq.auth.dto.RegisterRequest;
import com.texasbbq.auth.dto.UserDto;
import com.texasbbq.common.ConflictException;
import com.texasbbq.common.UnauthorizedException;
import com.texasbbq.user.Role;
import com.texasbbq.user.User;
import com.texasbbq.user.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@ApplicationScoped
public class AuthService {

    @Inject
    UserRepository userRepository;

    @Inject
    PasswordService passwordService;

    @Inject
    JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ConflictException("Já existe uma conta com este e-mail.");
        }
        User user = new User();
        user.id = UUID.randomUUID();
        user.name = req.name().trim();
        user.email = req.email().trim().toLowerCase();
        user.passwordHash = passwordService.hash(req.password());
        user.role = Role.USER;
        user.createdAt = OffsetDateTime.now();
        userRepository.persist(user);
        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new UnauthorizedException("E-mail ou senha incorretos."));
        if (!passwordService.verify(req.password(), user.passwordHash)) {
            throw new UnauthorizedException("E-mail ou senha incorretos.");
        }
        return buildResponse(user);
    }

    public UserDto toDto(User user) {
        return new UserDto(user.id.toString(), user.name, user.email, user.role.toApi());
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.issue(user);
        return new AuthResponse(token, toDto(user));
    }
}
