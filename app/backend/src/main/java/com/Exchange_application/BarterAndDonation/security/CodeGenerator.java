package com.Exchange_application.BarterAndDonation.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class CodeGenerator {
    private final SecureRandom secureRandom = new SecureRandom();

    public String generation_verification_code(){
        int code = secureRandom.nextInt(1000000);
        return String.format("%06d", code);
    }
}
