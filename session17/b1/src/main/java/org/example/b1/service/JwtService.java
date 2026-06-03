package org.example.b1.service;

import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.example.b1.entity.Jwt;
import org.example.b1.entity.User;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final Jwt jwt;
    private final SecretKey secretKey;
    public String generateToken( User user ) {
        Date now = new Date();
        Date expiration=new Date(now.getTime() + jwt.getExpiration());
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(secretKey)
                .compact();
    }
}
