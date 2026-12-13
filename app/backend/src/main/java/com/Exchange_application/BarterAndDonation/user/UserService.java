package com.Exchange_application.BarterAndDonation.user;


import com.Exchange_application.BarterAndDonation.auth.ValidationRequestDTO;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserWaitingValidationRepository userWaitingValidationRepository;

    public UserService(UserRepository userRepository,UserWaitingValidationRepository userWaitingValidationRepository){
        this.userRepository=userRepository;
        this.userWaitingValidationRepository=userWaitingValidationRepository;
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

