package com.scm.services.impl;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.scm.services.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    // @Value("${spring.mail.properties.domain_name}")
    // private String domainName;
    @Value("${spring.mail.username}")
    private String domainName;


    private JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    @Override
    public void sendEmail(String to, String subject, String body) {

       
       SimpleMailMessage message=new SimpleMailMessage();
       message.setTo(to);
       message.setSubject(subject);
       message.setText(body);
       message.setFrom(domainName);
       mailSender.send(message);


        
    }
    
}
