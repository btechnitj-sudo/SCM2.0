 package com.scm.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.scm.entities.User;
import com.scm.repository.UserRepository;
import com.scm.security.CustomUserDetails;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private UserRepository userRepository;
    

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
User user= userRepository.findByEmail(username).orElseThrow(()->new UsernameNotFoundException("User not found with email:" + username));

return new CustomUserDetails(user);

}
}
