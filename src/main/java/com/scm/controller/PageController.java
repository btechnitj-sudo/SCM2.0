package com.scm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index(){
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Model model){
        System.out.println("Home page");
        model.addAttribute("name","Substring Technologies");
        model.addAttribute("youtubeChannel","Learn code with naveen");
        model.addAttribute("githubRepo","http://github.com");
        

        return "home";
    }

    //about

    @GetMapping("/about")
    public String aboutPage(){
        System.out.println("About page loading");
        return "about";
    }

    //services

    @GetMapping("/services")
    public String aboutServices(){
        System.out.println("About page loading");
        return "services";
    }

    
    @GetMapping("/contact")
    public String contact(){
        System.out.println("About page loading");
        return "contact";
    }
    
    
    @GetMapping("/login")
    public String login(){
        System.out.println("About page loading");
        return "login";

        
    }

    
    // @GetMapping("/register")
    // public String register(){
    //     System.out.println("About page loading");
    //     return "register";
    // }
    
}
