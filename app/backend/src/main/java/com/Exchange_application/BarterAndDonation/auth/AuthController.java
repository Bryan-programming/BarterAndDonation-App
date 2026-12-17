package com.Exchange_application.BarterAndDonation.auth;

import com.Exchange_application.BarterAndDonation.security.jwt.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthService authService,
                                            AuthenticationManager authenticationManager, JwtService jwtService){

        this.authService=authService;
        this.authenticationManager=authenticationManager;
        this.jwtService=jwtService;
    }

    @PostMapping("/login")
    public Map<String, String> login (@Valid @RequestBody LoginRequestDTO request){
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword()));

        if (authentication.isAuthenticated()){
            return jwtService.generatejwt(request.getEmail());
        }

        return Map.of("error","you do not have a permission to login");
    }

    @PostMapping("/validation")
    public ResponseEntity<String> validation (@Valid @RequestBody ValidationRequestDTO request){
        authService.validationUser(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Your validation passed successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<String> register (@Valid  @RequestBody RegisterRequestDTO request){
        if (authService.registerUser(request)){
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Your registration passed successfully");

        }

        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("You registration failed  because your email address is banned ");


    }

}
