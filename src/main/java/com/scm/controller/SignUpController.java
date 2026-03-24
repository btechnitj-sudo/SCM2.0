package com.scm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.scm.entities.User;
import com.scm.forms.UserForm;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.UserService;

import jakarta.validation.Valid;

@Controller
public class SignUpController {

    private UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }


     @GetMapping("/register")
    public String register(Model model){
          // System.out.println("About page loading");

        UserForm userForm=new UserForm();
        //default data can be send also
        // userForm.setName("Naveen");
        // userForm.setPhoneno("77737373737");
        // userForm.setEmail("Naveen@gmail.com");

        model.addAttribute("userForm",userForm);
      
        return "register";
    }

    //processing controller
    @PostMapping("/do-register")
    public String processRegister(@Valid @ModelAttribute UserForm userForm,BindingResult bindingResult, RedirectAttributes redirectAttributes){
        // System.out.println("Processing registration");
       // Create a URL that dynamically generates an image based on the user's name
String defaultAvatar = "https://ui-avatars.com/api/?name=" + userForm.getName() + "&background=random";

        //fetch form data
        //UserForm
         System.out.println(userForm);

         //validate form data
         if(bindingResult.hasErrors()){
            return "register";
         }
         
          // Check for existing email
    if (userService.isUserExistByEmail(userForm.getEmail())) {
        bindingResult.rejectValue("email", "error.email", "Email already registered");
        return "register";
    }
           
       // 2. Convert UserForm (DTO) to User (Entity)
    // We take the data out of the form and put it into the actual Database Object
    // User user = User.builder()
    //         .name(userForm.getName())
    //         .email(userForm.getEmail())
    //         .password(userForm.getPassword())
    //         .about(userForm.getAbout())
    //         .phoneno(userForm.getPhoneno())
    //         // Set some default values for a brand new user
    //         .profilePic("defaultAvatar") 
    //         .enabled(false) // Maybe false until they verify email
    //         .build();

    User user=new User();
    user.setName(userForm.getName());
    user.setEmail(userForm.getEmail());
    user.setPassword(userForm.getPassword());
    user.setAbout(userForm.getAbout());
    user.setPhoneno(userForm.getPhoneno());
    user.setEnabled(false);
    user.setProfilePic(defaultAvatar);
    // 3. Save to database
    // Pass the 'user' entity, NOT the 'userForm'
    User savedUser = userService.saveUser(user);

     redirectAttributes.addFlashAttribute(
        "appMessage",
        new Message("Registration successful", MessageType.SUCCESS)
    );

    System.out.println("user saved");
    
        return "redirect:/register";
    }
}
