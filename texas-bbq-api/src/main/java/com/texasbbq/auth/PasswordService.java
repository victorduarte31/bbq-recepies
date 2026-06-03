package com.texasbbq.auth;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordService {

    private static final int COST = 12;

    public String hash(String raw) {
        return BCrypt.withDefaults().hashToString(COST, raw.toCharArray());
    }

    public boolean verify(String raw, String hashed) {
        if (raw == null || hashed == null) return false;
        return BCrypt.verifyer().verify(raw.toCharArray(), hashed).verified;
    }
}
