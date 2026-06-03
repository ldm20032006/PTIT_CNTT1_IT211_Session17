package org.example.b1.config;

import io.jsonwebtoken.security.Keys;
import org.example.b1.entity.Jwt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(Jwt jwt) {
        return Keys.hmacShaKeyFor(
                jwt.getSecret()
                        .getBytes(StandardCharsets.UTF_8)
        );
    }
}
