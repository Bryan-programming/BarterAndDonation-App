package com.Exchange_application.BarterAndDonation.security.jwt;

import com.Exchange_application.BarterAndDonation.user.UserEntity;
import com.Exchange_application.BarterAndDonation.user.UserRepository;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {
    private final UserRepository userRepository;
    private final String secretKey= "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    public JwtService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    public Map<String,String> generate( String email){
        UserEntity user  = userRepository.findByEmail(email)
                                    .orElseThrow(() -> new UsernameNotFoundException("user not found"));

        return generatejwt(user);
    }

    private Map<String, String> generatejwt(UserEntity user){

        Map<String,String> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("name", user.getName());

        final long  current_time = System.currentTimeMillis();
        final long expiration_time = current_time + 30*60*1000;

        String bearer= Jwts.builder()
                .issuedAt(new Date(current_time))
                .expiration(new Date(expiration_time))
                .claims(claims)
                .subject(user.getEmail())
                .signWith(getkey(), SignatureAlgorithm.HS256)
                .compact();

        Map<String,String> jwt = new HashMap<>();
        jwt.put("bearer",bearer);
        return jwt;
    }

    private Key getkey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
