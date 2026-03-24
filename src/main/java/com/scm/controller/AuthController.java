package com.scm.controller;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.scm.entities.User;
import com.scm.helpers.EmailHelper;
import com.scm.repository.UserRepository;
import com.scm.services.EmailService;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private EmailService emailService;

   


    private UserRepository userRepository;

   


//verify email

public AuthController(EmailService emailService, UserRepository userRepository) {
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

@GetMapping("/verify-email")
public String verifyEmail(@RequestParam String token){

    // System.out.println("Verify email");

    User user = userRepository.findByEmailToken(token).orElse(null);

    if(user!=null){
        //user fetch hua hai::process krna hai
        if(user.getEmailToken().equals(token)){
            user.setEmailVerified(true);
            user.setEnabled(true);
            userRepository.save(user);
             return "success_page";
        }

       return "error_page";

    }

    return "error_page";
}

@GetMapping("/resend-verification")
public String resendVerificationEmail(
        @RequestParam(required = false) String token,
        RedirectAttributes redirectAttributes
) {

    User user = userRepository.findByEmailToken(token).orElse(null);

    // Invalid token
    if(user == null) {
        redirectAttributes.addFlashAttribute("error", "Verification link is invalid or expired.");
        return "redirect:/login";
    }

    // Already verified
    if(user.isEmailVerified()) {
        redirectAttributes.addFlashAttribute("message", "✅ This email is already verified! You can login now.");
        return "redirect:/login";
    }

    // Generate brand new token
    String newToken = UUID.randomUUID().toString();
    user.setEmailToken(newToken);
    userRepository.save(user);

    // ✅ Use your existing EmailHelper! No duplicated urls!
    String verifyLink = EmailHelper.getLinkForEmailVerification(newToken);

    // Send email using your existing service
    emailService.sendEmail(
            user.getEmail(),
            "Verify your SCM Account",
            "Hello " + user.getName() + "\n\n" +
            "Click this link to verify your account: \n" + verifyLink + "\n\n" +
            "This link will expire in 24 hours."
    );

    redirectAttributes.addFlashAttribute("message", "✅ New verification email sent successfully! Please check your inbox.");
    return "redirect:/login";
}
    
}
