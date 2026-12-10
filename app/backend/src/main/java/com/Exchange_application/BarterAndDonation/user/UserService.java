package com.Exchange_application.BarterAndDonation.user;

import com.Exchange_application.BarterAndDonation.auth.LoginRequestDTO;
import com.Exchange_application.BarterAndDonation.auth.RegisterRequestDTO;
import com.Exchange_application.BarterAndDonation.auth.ValidationRequestDTO;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserWaitingValidationRepository userWaitingValidationRepository;

    public UserService(UserRepository userRepository,UserWaitingValidationRepository userWaitingValidationRepository,
                                                                    PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.userWaitingValidationRepository=userWaitingValidationRepository;
    }

    @Transactional
    public void  validationUsers( RegisterRequestDTO request){
        UserEntity user = new UserEntity() ;
        if (userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new IllegalArgumentException("This email already exist try with a another email");
        }
        user.setName(request.getName());
        user.setCity(request.getCity());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
    }

    @Transactional
    public boolean  loginUser(LoginRequestDTO request){
        return userRepository.findByEmail(request.getEmail().toLowerCase()).
                map(user ->passwordEncoder.matches(request.getPassword(),user.getPassword())).orElse(false);

    }

    @Transactional
    public void  validationUser( ValidationRequestDTO request) {
        String email = request.getEmail().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("This email already exists, try with another email");
        }

        UserWaitingValidationEntity pendingUser = userWaitingValidationRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No pending validation found for this email"));

        if (!request.getCode().equals(pendingUser.getCode())) {
            throw new IllegalArgumentException("Invalid validation code");
        }

        UserEntity user = new UserEntity();
        user.setName(pendingUser.getName());
        user.setCity(pendingUser.getCity());
        user.setEmail(email);
        user.setPassword(pendingUser.getPassword());

        userRepository.save(user);
        userWaitingValidationRepository.delete(pendingUser);
    }

}

