package com.texasbbq.config;

import io.quarkus.runtime.LaunchMode;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

@ApplicationScoped
public class JwtSecretValidator {

    private static final Logger LOG = Logger.getLogger(JwtSecretValidator.class);
    private static final String INSECURE_DEFAULT =
            "change-me-in-production-this-must-be-at-least-32-bytes-long-secret-key";
    private static final int MIN_BYTES = 32;

    @ConfigProperty(name = "app.jwt.secret")
    String secret;

    void onStart(@Observes StartupEvent ev) {
        byte[] bytes = secret.getBytes();
        boolean tooShort = bytes.length < MIN_BYTES;
        boolean insecureDefault = INSECURE_DEFAULT.equals(secret);

        if (LaunchMode.current() == LaunchMode.NORMAL && (tooShort || insecureDefault)) {
            throw new IllegalStateException(
                    "JWT_SECRET inseguro em produção: defina uma chave aleatória com >= " + MIN_BYTES + " bytes.");
        }
        if (insecureDefault) {
            LOG.warn("Usando JWT secret padrão (apenas dev/test). Defina JWT_SECRET em qualquer ambiente real.");
        }
    }
}
