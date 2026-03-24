package com.scm.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

import com.scm.helpers.Message;
import com.scm.helpers.MessageType;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;




@Configuration
public class SecurityConfig {
    
    @Autowired
private  OAuthAuthenticationHandler handler;


    private UserDetailsService userDetailsService;
    

     public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

     @Bean
 public PasswordEncoder passwordEncoder() {
     return new BCryptPasswordEncoder();
 }

 //configuration of authentication provider
 @Bean
 public AuthenticationProvider authenticationProvider(){
    DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder());
    return provider;
    
 }

 @Bean
 public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
http

     .csrf(csrf->csrf.disable())
     .authorizeHttpRequests(authorize->authorize
    //   .requestMatchers("/home","/register").permitAll()
    .requestMatchers("/user","/user/**").authenticated()
    .anyRequest().permitAll())
    // 
    .formLogin(form->form
    .loginPage("/login")
    .loginProcessingUrl("/authenticate")
    //  .successForwardUrl("/user/dashboard")
    .defaultSuccessUrl("/user/profile", true)
    // .failureForwardUrl("/login?error=true")
    .usernameParameter("email")
    .passwordParameter("password")
    .failureHandler(new AuthenticationFailureHandler() {

        @Override
        public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                AuthenticationException exception) throws IOException, ServletException {

                    Message message;
            if(exception instanceof DisabledException){
                   message = new Message("Your account is not verified. Please check your email.", MessageType.ERROR);
    }
     else {
        message = new Message("Invalid credentials. Please try again", MessageType.ERROR);
    }
     FlashMap flashMap = new FlashMap();
    flashMap.put("appMessage", message);

    SessionFlashMapManager flashMapManager = new SessionFlashMapManager();
    flashMapManager.saveOutputFlashMap(flashMap, request, response);


    response.sendRedirect("/login");

            }
        
            
    })
)
    // .successHandler(new AuthenticationSuccessHandler() {

    //     @Override
    //     public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
    //             Authentication authentication) throws IOException, ServletException {
    //         // TODO Auto-generated method stub
    //         throw new UnsupportedOperationException("Unimplemented method 'onAuthenticationSuccess'");
    //     }
        
    // })


    .logout(logout->logout
        .logoutUrl("/logout"))


        // .oauth2Login(Customizer.withDefaults()
        .oauth2Login(oauth2->oauth2
        .loginPage("/login")
        .successHandler(handler)
    

    );
//    .oauth2Login(Customizer.withDefaults());
    
     
    return http.build();
 }

    //user create and login java code with in memory service
    // @Bean
    // public UserDetailsService userDetailsService(){
    //    UserDetails user1 = User
    // .withUsername("kiran")
    // .password(passwordEncoder().encode("kiran123"))  // ✅ Encoded
    // .roles("USER")
    // .build();

    //  UserDetails user2 = User
    // .withUsername("rishi")
    // .password(passwordEncoder().encode("rishi123"))  // ✅ Encoded
    // .roles("USER")
    // .build();

    //     return new InMemoryUserDetailsManager(user1,user2);
        
    // }
    
}
