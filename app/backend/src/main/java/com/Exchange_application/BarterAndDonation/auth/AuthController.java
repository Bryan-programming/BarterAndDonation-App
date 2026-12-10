package com.Exchange_application.BarterAndDonation.auth;

import com.Exchange_application.BarterAndDonation.user.UserService;
import com.Exchange_application.BarterAndDonation.user.UserWaitingValidationService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final UserWaitingValidationService userWaitingValidationService;

    public AuthController(UserService userService, UserWaitingValidationService userWaitingValidationService){
        this.userService=userService;
        this.userWaitingValidationService=userWaitingValidationService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login (@Valid @RequestBody LoginRequestDTO request){
        if (userService.loginUser(request)){
            return ResponseEntity.status(HttpStatus.CREATED).body("Connexion successfull");
        }
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Your email address or your password is wrong");
    }

    @PostMapping("/validation")
    public ResponseEntity<String> validation (@Valid @RequestBody ValidationRequestDTO request){
        userService.validationUser(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Your validation passed successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<String> register (@Valid  @RequestBody RegisterRequestDTO request){
        if (userWaitingValidationService.registerUser(request)){
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Your registration passed successfully");

        }

        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("You registration failed  because your email address is banned ");


    }
}
