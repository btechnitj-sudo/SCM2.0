package com.scm.helpers;



import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;


public class GetEmailHelper {

     public static String getEmailOfLoggedInUser(Authentication authentication) {
        if (authentication == null) return null;

        // Still need to check the specific type of authentication
        if (authentication instanceof OAuth2AuthenticationToken oAuth2Token) {
            OAuth2User oAuth2User = oAuth2Token.getPrincipal();
            String provider = oAuth2Token.getAuthorizedClientRegistrationId();

            if (provider.equalsIgnoreCase("google")) {
                return oAuth2User.getAttribute("email");
            }
            // GitHub might have null email
            else if (provider.equalsIgnoreCase("github")) {
                String email = oAuth2User.getAttribute("email");
                if (email == null) {
                    // Fallback: use login + @github.oauth (same as you saved in DB)
                    return oAuth2User.getAttribute("login") + "@github.oauth";
                }
                return email;
            }
            // ... other provider logic
            
            return null;
        } 
        
        // For form login, we get the name directly. No casting needed for this.
        else {
            return authentication.getName();
        }
    }

  /*  // public static String getEmailOfLoggedInUser(Principal principal)    {
        //agar email id  password se login kiya to email kaise nikale
       // ✅ Case 1: User logged in using OAuth2 (Google / GitHub)
        if (principal instanceof OAuth2AuthenticationToken) {

            OAuth2AuthenticationToken oAuth2Token = (OAuth2AuthenticationToken) principal;
            OAuth2User oAuth2User = oAuth2Token.getPrincipal();

            // Get provider name (google / github)
            String provider = oAuth2Token.getAuthorizedClientRegistrationId();

            // Google sends "email" attribute
            if (provider.equalsIgnoreCase("google")) {
                return oAuth2User.getAttribute("email");
            }

            // GitHub might have null email
            else if (provider.equalsIgnoreCase("github")) {
                String email = oAuth2User.getAttribute("email");
                if (email == null) {
                    // Fallback: use login + @github.oauth (same as you saved in DB)
                    return oAuth2User.getAttribute("login") + "@github.oauth";
                }
                return email;
            }

            return null;
        }

        // ✅ Case 2: User logged in using Email + Password (form login)
        else if (principal instanceof UsernamePasswordAuthenticationToken) {
            return principal.getName();
        }

        return null;
    }
        */
    
}
