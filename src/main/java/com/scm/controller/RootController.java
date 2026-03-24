package com.scm.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.scm.entities.User;
import com.scm.helpers.GetEmailHelper;
import com.scm.services.UserService;

@ControllerAdvice
public class RootController {

    Logger logger=LoggerFactory.getLogger(this.getClass());

    private UserService userService;

    public RootController(UserService userService) {
        this.userService = userService;
    }

      @ModelAttribute
    public void addLoggedInUserInformation(Model model,Authentication authentication){
        if (authentication == null || !authentication.isAuthenticated()) {
        return; // Exit the method early
    }
        System.out.println("Adding logged in user information to the model");
         String username=  GetEmailHelper.getEmailOfLoggedInUser(authentication);
        logger.info("User logged in :" + username);

        User user = userService.getUserByEmail(username);

      System.out.println(user);

        
        logger.info(user.getName());
        logger.info(user.getEmail());

        model.addAttribute("loggedInUser",user);
    }
}  

