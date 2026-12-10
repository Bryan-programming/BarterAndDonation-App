package com.Exchange_application.BarterAndDonation.user;

import com.Exchange_application.BarterAndDonation.auth.RegisterRequestDTO;
import com.Exchange_application.BarterAndDonation.mail.MailService;
import com.Exchange_application.BarterAndDonation.security.CodeGenerator;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class UserWaitingValidationService {
    private final UserWaitingValidationRepository userWaitingValidationRepository;
    private final UserBannedRepository userBannedRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodeGenerator codeGenerator;
    private final MailService mailService;


    public UserWaitingValidationService(UserWaitingValidationRepository userWaitingValidationRepository,UserBannedRepository userBannedRepository,
                                                                            PasswordEncoder passwordEncoder,CodeGenerator codeGenerator, MailService mailService) {

        this.userWaitingValidationRepository=userWaitingValidationRepository;
        this.userBannedRepository=userBannedRepository;
        this.passwordEncoder=passwordEncoder;
        this.codeGenerator=codeGenerator;
        this.mailService=mailService;

    }

    @Transactional
    public boolean  registerUser (RegisterRequestDTO request){
        String code = codeGenerator.generation_verification_code();
        String senderEmail= "noreply@donation.com";
        String text="Hello dear "+ request.getName() +" welcome to our community "+
                "we are happy to have you with us, your verification code is "+code+" if you valid your account" +
                " with the code, we will suppose that you are read and accept our terms of use and the confidentiality policy";

        if (userBannedRepository.findByEmail(request.getEmail()).isPresent()){
            return false;
        }


        userWaitingValidationRepository.findByEmail(request.getEmail()).
                                ifPresentOrElse(user ->
                                                {
                                                    if(user.getNumber_of_validation_attempt()<=4){
                                                    user.setName(request.getName());
                                                    user.setCity(request.getCity());
                                                    user.setCode(code);
                                                    user.setPassword(passwordEncoder.encode(request.getPassword()));
                                                    user.setNumber_of_validation_attempt(user.getNumber_of_validation_attempt()+1);

                                                        try {
                                                            mailService.sendMailWithAttachment(senderEmail,"validation code",text,request.getEmail());
                                                        } catch (MessagingException e) {
                                                            throw new RuntimeException(e);
                                                        }

                                                    }
                                                    //  or else place user email in the table user_banned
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
                                                    } catch (MessagingException e) {
                                                        throw new RuntimeException(e);
                                                    }
                                                });
        return true;

    }
}
