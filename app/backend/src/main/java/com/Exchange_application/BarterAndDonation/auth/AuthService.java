package com.Exchange_application.BarterAndDonation.auth;

import com.Exchange_application.BarterAndDonation.mail.MailService;
import com.Exchange_application.BarterAndDonation.security.CodeGenerator;
import com.Exchange_application.BarterAndDonation.user.*;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserWaitingValidationRepository userWaitingValidationRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodeGenerator codeGenerator;
    private final MailService mailService;
    private final UserBannedRepository userBannedRepository;

    public AuthService(UserRepository userRepository,UserWaitingValidationRepository userWaitingValidationRepository,UserBannedRepository userBannedRepository,
                       PasswordEncoder passwordEncoder,CodeGenerator codeGenerator, MailService mailService){
        this.userRepository=userRepository;
        this.userWaitingValidationRepository=userWaitingValidationRepository;
        this.userBannedRepository=userBannedRepository;
        this.passwordEncoder=passwordEncoder;
        this.codeGenerator=codeGenerator;
        this.mailService=mailService;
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
        user.setRole("user");

        userRepository.save(user);
        userWaitingValidationRepository.delete(pendingUser);
    }

    @Transactional
    public boolean  registerUser (RegisterRequestDTO request){
        String code = codeGenerator.generation_verification_code();
        String senderEmail= "noreply@donation.com";
        String text= """
        Hello %s,

        Welcome to the BarterAndDonation community! We are delighted to have you with us.

        To complete your registration, please use the following verification code: %s

        Important: By entering this code and validating your registration, you confirm that you have read and
         
        agreed to our Terms of Use (User Charter) and Privacy Policy,which are attached to this email.

        If you did not request this registration, please ignore this message.

        Best regards,
        
        The BarterAndDonation Team
        """.formatted(request.getName(), code);


        if (userBannedRepository.findByEmail(request.getEmail()).isPresent()){
            return false;
        }


        userWaitingValidationRepository.findByEmail(request.getEmail()).
                ifPresentOrElse(user ->
                {
                    // Here,I am trying to stop a brute force attack by the bot during the registration step
                    if(user.getNumber_of_validation_attempt()<=10){
                        user.setName(request.getName());
                        user.setCity(request.getCity());
                        user.setCode(code);
                        user.setPassword(passwordEncoder.encode(request.getPassword()));
                        user.setNumber_of_validation_attempt(user.getNumber_of_validation_attempt()+1);
                        try {
                            mailService.sendMailWithAttachment(senderEmail,"validation code",text,request.getEmail());
                        } catch (MessagingException e){
                            throw new RuntimeException(e);
                        }

                    }

                    else{

                        UserBannedEntity userBanned = new UserBannedEntity();
                        userBanned.setEmail(user.getEmail());

                        userWaitingValidationRepository.delete(user);
                        userBannedRepository.save(userBanned);
                    }
                },() ->
                {
                    UserWaitingValidationEntity user = new UserWaitingValidationEntity();
                    user.setName(request.getName());
                    user.setCity(request.getCity());
                    user.setEmail(request.getEmail().toLowerCase());
                    user.setCode(code);
                    user.setPassword(passwordEncoder.encode(request.getPassword()));
                    user.setNumber_of_validation_attempt(1);

                    userWaitingValidationRepository.save(user);

                    try {
                        mailService.sendMailWithAttachment(senderEmail,"validation code",text,request.getEmail());
                    } catch (MessagingException e){
                        throw new RuntimeException(e);
                    }

                });

        return true;

    }
}
