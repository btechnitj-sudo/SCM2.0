package com.scm.config;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.scm.entities.Providers;
import com.scm.entities.User;
import com.scm.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthAuthenticationHandler implements AuthenticationSuccessHandler{

     Logger logger=LoggerFactory.getLogger(OAuthAuthenticationHandler.class);

     private UserRepository userRepository;
     

    public OAuthAuthenticationHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) throws IOException, ServletException {
    logger.info("✅ OAuth Login Success");

     var token = (OAuth2AuthenticationToken) authentication;
    String provider = token.getAuthorizedClientRegistrationId();
    logger.info("✅ Provider: {}", provider);

    //get user details from OAuth
    DefaultOAuth2User oauthUser =  (DefaultOAuth2User) authentication.getPrincipal();

    // Print all attributes so you can see what you get
    oauthUser.getAttributes().forEach( (k,v) -> logger.info("{} = {}", k, v));


    //create new user object 
    User user = new User();
    user.setUserId(UUID.randomUUID().toString());
    user.setEmailVerified(true);
    user.setEnabled(true);
    user.setPassword("dummy");


    //google
    if(provider.equalsIgnoreCase("google")){
        user.setEmail(oauthUser.getAttribute("email"));
        user.setName(oauthUser.getAttribute("name"));
        user.setProfilePic(oauthUser.getAttribute("picture"));
        user.setProviderUserId(oauthUser.getName());
        user.setProvider(Providers.GOOGLE);
        user.setAbout("created using google");

        //github
    } else if(provider.equalsIgnoreCase("github")){

        String login    = oauthUser.getAttribute("login");
        String email    = oauthUser.getAttribute("email");
        String avatar   = oauthUser.getAttribute("avatar_url");

        // Fallback if user has email private / null
        if(email == null) email = login + "@github.oauth";

        user.setEmail(email);
        user.setName(login);
        user.setProfilePic(avatar);
        user.setProviderUserId(oauthUser.getName());
        user.setProvider(Providers.GITHUB);
        user.setAbout("created using github");
    }


    // ✅ Check if user already exists
    User existingUser = userRepository.findByEmail(user.getEmail()).orElse(null);

    if(existingUser == null) {
        // Only save if this is a new user
        userRepository.save(user);
        logger.info("✅ Created new user: {}", user.getEmail());
    } else {
        logger.info("✅ Existing user logged in: {}", user.getEmail());
    }


    // ✅ REDIRECT ALWAYS GOES HERE OUTSIDE THE IF BLOCK
    // This was your worst bug. Redirect must run always, not only for new users.
    new DefaultRedirectStrategy().sendRedirect(request, response, "/user/profile");

   /*  @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
      logger.info("OAuthAuthenticationHandler");

      //identify the provider

    var oauth2AuthenticationToken= (OAuth2AuthenticationToken) authentication;

    String authorizedClientRegistrationId = oauth2AuthenticationToken.getAuthorizedClientRegistrationId();

    logger.info(authorizedClientRegistrationId);

     DefaultOAuth2User oAuth2User=  (DefaultOAuth2User) authentication.getPrincipal();

      oAuth2User.getAttributes().forEach( (key, value) -> {
     logger.info("  {} => {}", key, value);
    });

    User user= new User();
    user.setUserId(UUID.randomUUID().toString());
    user.setEmailVerified(true);
    user.setEnabled(true);
    

    
    //google
//google attributes

if(authorizedClientRegistrationId.equalsIgnoreCase("google")){

     user.setEmail(oAuth2User.getAttribute("email").toString());
     user.setName(oAuth2User.getAttribute("name").toString());
     user.setProfilePic(oAuth2User.getAttribute("picture").toString());
     user.setProviderUserId(oAuth2User.getName());

}

//github
//github attribute
else if(authorizedClientRegistrationId.equalsIgnoreCase("github")){
    String email=oAuth2User.getAttribute("email")!=null ? oAuth2User.getAttribute("email").toString() : oAuth2User.getAttribute("login").toString() + "gamil.com";
String picture =oAuth2User.getAttribute("defaultAvtar").toString();
String name=oAuth2User.getAttribute("login").toString();
String providerUserId=oAuth2User.getName();

  user.setEmail(email);
    user.setName(name);
     user.setProfilePic(picture);
      user.setProviderUserId(providerUserId);

}
else if(authorizedClientRegistrationId.equalsIgnoreCase("linkedin")){

}
else{
    logger.info("OAuthAuthenticaitonHandler:Unknown Provider");
}
    // DefaultOAuth2User user=  (DefaultOAuth2User) authentication.getPrincipal();

    // logger.info(user.getName());

   
    // user.getAttributes().forEach( (key, value) -> {
    //     logger.info("  {} => {}", key, value);
    // });

    // logger.info(user.getAuthorities().toString());
        

    // String email=user.getAttribute("email").toString();
    // String name=user.getAttribute("name").toString();
    // String picture=user.getAttribute("picture").toString();

    //create user and save in database

    // User user1= new User();
    // user1.setEmail(email);
    // user1.setName(name);
    // user1.setProfilePic(picture);
    // user1.setUserId(UUID.randomUUID().toString());
    // user1.setProvider(Providers.GOOGLE);
    // user1.setEnabled(true);
    
    // user1.setEmailVerified(true);
    // user1.setProviderUserId(user.getName());
    // user1.setAbout("created using google");

    // User user2 = userRepository.findByEmail(email).orElse(null);
    // if(user2==null){
    //     userRepository.save(user1);
    //     logger.info("User Saved:" + email);
    // }


    //save the user
      User user2 = userRepository.findByEmail(user.getEmail()).orElse(null);
    if(user2==null){
        userRepository.save(user);
        logger.info("User Saved:" + user.getEmail());

      new DefaultRedirectStrategy().sendRedirect(request, response, "/user/profile");
     }
            } */
        }
    }