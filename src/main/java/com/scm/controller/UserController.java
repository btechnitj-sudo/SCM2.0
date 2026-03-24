package com.scm.controller;

import java.security.Principal;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.scm.entities.User;
import com.scm.helpers.GetEmailHelper;
import com.scm.repository.UserRepository;
import com.scm.services.ImageService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    Logger log=LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ImageService imageService;



    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

  

    //user dashboard page
    @GetMapping("/dashboard")
    public String userDashboard(){
        return "user/dashboard";
    }


    //user profile
     @GetMapping("/profile")
    public String userProfile(){
        //String name=principal.getName();
    //  String username=  GetEmailHelper.getEmailOfLoggedInUser(authentication);
    //     logger.info("User logged in :" + username);

    //     User user = userService.getUserByEmail(username);
    //     logger.info(user.getName());
    //     logger.info(user.getEmail());

    //     model.addAttribute("loggedInUser",user);

        return "user/profile";
    }
 // ✅ FIXED: Edit Profile Form (GET) - Uses Authentication, NOT Session
    @GetMapping("/edit-profile")
    public String showEditProfileForm(Authentication authentication, Model model) {
        try {
            String userEmail = GetEmailHelper.getEmailOfLoggedInUser(authentication);
            
            User loggedInUser = userService.getUserByEmail(userEmail);
            
            if (loggedInUser == null) {
                log.error("User not found: {}", userEmail);
                return "redirect:/login";
            }
            
            model.addAttribute("loggedInUser", loggedInUser);
            log.info("Loaded edit profile form for: {}", userEmail);
            
            return "user/edit-profile";
        } catch (Exception e) {
            log.error("Error loading edit profile", e);
            return "redirect:/login";
        }
    }

    // ✅ FIXED: Update Profile (POST) - Uses Authentication, NOT Session
    @PostMapping("/update-profile")
    public String updateProfile(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phoneno") String phoneno,
            @RequestParam("about") String about,
            @RequestParam(value = "profilePicture", required = false) MultipartFile profilePicture,
            Authentication authentication,
            Model model) {
        
        try {
            String userEmail = GetEmailHelper.getEmailOfLoggedInUser(authentication);
            
            User currentUser = userService.getUserByEmail(userEmail);
            
            if (currentUser == null) {
                log.error("User not found: {}", userEmail);
                return "redirect:/login";
            }
            
            // ⚠️ IMPORTANT: Don't change email for OAuth users
            if (currentUser.getProvider().name().equals("GOOGLE") || 
                currentUser.getProvider().name().equals("FACEBOOK")) {
                log.warn("OAuth users cannot change email");
                // Revert email to original
                email = currentUser.getEmail(); 
            }
            
            // Update fields
            currentUser.setName(name);
            currentUser.setPhoneno(phoneno);
            currentUser.setAbout(about);
            
            // Handle Cloudinary image upload
            if (profilePicture != null && !profilePicture.isEmpty()) {
                log.info("Uploading profile picture...");
                String imageUrl = imageService.uploadImage(profilePicture);
                currentUser.setProfilePic(imageUrl);
                log.info("Upload successful: {}", imageUrl);
            }
            
            // Save to Database
            userService.updateUser(currentUser);
            log.info("Profile updated successfully for: {}", userEmail);
            
            return "redirect:/user/profile?success";
            
        } catch (Exception e) {
            log.error("Failed to update profile", e);
            model.addAttribute("message", "Failed to update profile: " + e.getMessage());
            model.addAttribute("messageType", "error");
            
            // Get fresh user data for form
            String userEmail = GetEmailHelper.getEmailOfLoggedInUser(authentication);
            User currentUser = userService.getUserByEmail(userEmail);
            model.addAttribute("loggedInUser", currentUser);
            
            return "user/edit-profile";
        }
    }
}