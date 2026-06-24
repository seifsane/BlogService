package com.example.resource.Control;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class JWTService {
    public String generateToken(String username) {
        Set<String> roles = new HashSet<>();
        roles.add("user");

        return Jwt.issuer("blogger-app")
                .upn(username)
                .groups(roles)
                .expiresAt(System.currentTimeMillis()/1000 + 3600)
                .sign();
    }
}
