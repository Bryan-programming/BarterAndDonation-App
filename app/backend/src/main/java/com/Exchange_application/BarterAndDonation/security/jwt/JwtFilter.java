package com.Exchange_application.BarterAndDonation.security.jwt;

import com.Exchange_application.BarterAndDonation.user.UserEntity;
import com.Exchange_application.BarterAndDonation.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Service
public class JwtFilter extends OncePerRequestFilter {
   private final JwtService jwtService;
   private final UserRepository userRepository;


   public JwtFilter(JwtService jwtService,UserRepository userRepository){
       this.jwtService=jwtService;
       this.userRepository=userRepository;
   }
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        String authorization_header =  request.getHeader("Authorization");
        if(authorization_header != null && authorization_header.startsWith("Bearer ")){
            String token = authorization_header.substring(7);
            UserEntity user= userRepository.findByEmail(jwtService.extractUsermail(token)).orElseThrow();

            if (jwtService.isTokenValid(token,user) && SecurityContextHolder.getContext().getAuthentication()==null){
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(user,null,
                                                                                                                    Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }

        }

        filterChain.doFilter(request,response);

    }

}