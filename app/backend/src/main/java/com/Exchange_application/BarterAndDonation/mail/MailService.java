package com.Exchange_application.BarterAndDonation.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class MailService {
    private final JavaMailSender mailSender;

    public MailService(JavaMailSender mailSender){
        this.mailSender=mailSender;
    }

    public void sendMailWithAttachment(String from, String subject, String text,String to) throws MessagingException {

        String path_file1 = "src/main/resources/files/privacy_policy.pdf";
        String path_file2= "src/main/resources/files/terms_of_use.pdf";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message,true,"UTF-8");

        helper.setFrom(from);
        helper.setSubject(subject);
        helper.setText(text);
        helper.setTo(to);

        FileSystemResource file1 = new FileSystemResource(new File(path_file1));
        FileSystemResource file2 = new FileSystemResource(new File(path_file2));

        if (file1.exists() && file2.exists()){
            helper.addAttachment(file1.getFilename(),file1);
            helper.addAttachment(file2.getFilename(),file2);
        }
        else {
            throw new RuntimeException("the file in the directory (ressources/files) no such )");
        }

        mailSender.send(message);
    }


}
