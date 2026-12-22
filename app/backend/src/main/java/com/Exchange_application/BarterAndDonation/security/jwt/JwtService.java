package com.Exchange_application.BarterAndDonation.security.jwt;

import com.Exchange_application.BarterAndDonation.auth.LoginRequestDTO;
import com.Exchange_application.BarterAndDonation.user.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private final String secretKey="FErx93LeBYAzXhqvsGx7W0BMdcd5z63Nb0viCokC18Hjdfzefzeifozejiezjzeirjzoeprezojezjotejrzeojzer";


    public String extractUsermail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);

    }

    public boolean isTokenValid(String token, UserEntity user) {
        final String user_mail = extractUsermail(token);
        return (user_mail.equals(user.getEmail())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getkey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Map<String, String> generatejwt(String email){

        Map<String,String> claims = new HashMap<>();
        String admin_mail="joyce@gmail.com";
        claims.put("role","user");
        if(email.equals(admin_mail)){
            claims.put("role","admin");
        }
        final long  current_time = System.currentTimeMillis();
        final long expiration_time = current_time + 30*60*1000;

        String bearer= Jwts.builder()
                .issuedAt(new Date(current_time))
                .expiration(new Date(expiration_time))
                .claims(claims)
                .subject(email)
                .signWith(getkey(), Jwts.SIG.HS256)
                .compact();

        Map<String,String> jwt = new HashMap<>();
        jwt.put("bearer",bearer);
        return jwt;
    }

    private SecretKey getkey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
