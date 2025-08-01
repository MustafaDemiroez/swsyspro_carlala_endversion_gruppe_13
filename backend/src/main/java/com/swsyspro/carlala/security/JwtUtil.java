package com.swsyspro.carlala.security;

import com.swsyspro.carlala.data.Nutzer;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final Key key = Keys.hmacShaKeyFor("dein_geheimer_schluessel_ist_lang_genug".getBytes());
    private final long EXPIRATION = 1000 * 60 * 60;

    public String generateToken(Nutzer nutzer) {
        return Jwts.builder()
                .setSubject(nutzer.getEmail())
                .claim("nutzerId", nutzer.getNutzerId())
                .claim("nutzerArt", nutzer.getNutzerArt().name())
                .claim("vorname", nutzer.getVorname())
                .claim("nachname", nutzer.getNachname())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);
            String email = claims.getSubject();
            Integer nutzerId = claims.get("nutzerId", Integer.class);

            return email != null && nutzerId != null && email.equals(userDetails.getUsername());
        } catch (Exception e) {
            return false;
        }
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractUserNutzerArt(String token) {
        return extractClaim(token, claims -> claims.get("nutzerArt", String.class));
    }

    public Integer extractUserNutzerId(String token) {
        return extractClaim(token, claims -> claims.get("nutzerId", Integer.class));
    }
}