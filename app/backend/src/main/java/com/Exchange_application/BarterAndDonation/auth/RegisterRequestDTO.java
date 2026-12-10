package com.Exchange_application.BarterAndDonation.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {
    @NotBlank(message = "your name is mandatory")
    private String name;

    @NotBlank(message = " your city is mandatory")
    private  String city;

    @NotBlank(message = "email is mandatory")
    @Email
    private String email;

    @NotBlank(message = "password is mandatory")
    private String password;





}
