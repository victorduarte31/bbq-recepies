package com.texasbbq.common;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;

public class ExceptionMappers {

    private static final Logger LOG = Logger.getLogger(ExceptionMappers.class);

    @Provider
    public static class NotFoundMapper implements ExceptionMapper<NotFoundException> {
        @Override
        public Response toResponse(NotFoundException ex) {
            return Response.status(404).entity(ErrorResponse.of(404, ex.getMessage())).build();
        }
    }

    @Provider
    public static class ConflictMapper implements ExceptionMapper<ConflictException> {
        @Override
        public Response toResponse(ConflictException ex) {
            return Response.status(409).entity(ErrorResponse.of(409, ex.getMessage())).build();
        }
    }

    @Provider
    public static class CustomUnauthorizedMapper implements ExceptionMapper<com.texasbbq.common.UnauthorizedException> {
        @Override
        public Response toResponse(com.texasbbq.common.UnauthorizedException ex) {
            return Response.status(401).entity(ErrorResponse.of(401, ex.getMessage())).build();
        }
    }

    @Provider
    public static class QuarkusUnauthorizedMapper implements ExceptionMapper<UnauthorizedException> {
        @Override
        public Response toResponse(UnauthorizedException ex) {
            return Response.status(401).entity(ErrorResponse.of(401, "Não autenticado.")).build();
        }
    }

    @Provider
    public static class AuthFailedMapper implements ExceptionMapper<AuthenticationFailedException> {
        @Override
        public Response toResponse(AuthenticationFailedException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Token inválido.";
            return Response.status(401).entity(ErrorResponse.of(401, msg)).build();
        }
    }

    @Provider
    public static class ForbiddenMapper implements ExceptionMapper<ForbiddenException> {
        @Override
        public Response toResponse(ForbiddenException ex) {
            return Response.status(403).entity(ErrorResponse.of(403, "Acesso negado.")).build();
        }
    }

    @Provider
    public static class ValidationMapper implements ExceptionMapper<ConstraintViolationException> {
        @Override
        public Response toResponse(ConstraintViolationException ex) {
            List<String> details = ex.getConstraintViolations().stream()
                    .map(ExceptionMappers::formatViolation)
                    .toList();
            return Response.status(400)
                    .entity(new ErrorResponse(400, "Dados inválidos.", details))
                    .build();
        }
    }

    @Provider
    public static class IllegalArgumentMapper implements ExceptionMapper<IllegalArgumentException> {
        @Override
        public Response toResponse(IllegalArgumentException ex) {
            return Response.status(400).entity(ErrorResponse.of(400, ex.getMessage())).build();
        }
    }

    @Provider
    public static class GenericMapper implements ExceptionMapper<Throwable> {
        @Override
        public Response toResponse(Throwable ex) {
            LOG.error("Erro inesperado", ex);
            return Response.status(500).entity(ErrorResponse.of(500, "Erro interno do servidor.")).build();
        }
    }

    private static String formatViolation(ConstraintViolation<?> v) {
        String path = v.getPropertyPath().toString();
        int dot = path.lastIndexOf('.');
        String field = dot >= 0 ? path.substring(dot + 1) : path;
        return field + ": " + v.getMessage();
    }
}
