package com.Exchange_application.BarterAndDonation.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {
    @NotBlank(message = " Email is mandatory")
    @Email
    private String email;
    @NotBlank
    private String password;
}
