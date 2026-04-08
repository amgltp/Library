package com.adventureBook.Library.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;


import java.nio.charset.StandardCharsets;
import java.security.Key;


@Service
public class AdventureBookJwtService {

    private static final String ADVENTURE_BOOK_SECRET_KEY = "adventure_book_secret_key_which_is_actually_long_enough";

    private static final Key KEY = Keys.hmacShaKeyFor(ADVENTURE_BOOK_SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public String generateAdventureBookJwtToken(String adventureBookPlayerId) {
        return Jwts.builder()
                .setSubject(adventureBookPlayerId)
                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getAdventureBookPlayerId(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
