package com.scm.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scm.entities.User;
import com.scm.helpers.EmailHelper;
import com.scm.helpers.ResourceNotFoundException;
import com.scm.repository.UserRepository;
import com.scm.services.EmailService;
import com.scm.services.UserService;

@Service
public class UserServiceImpl implements  UserService {

    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

  
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    private Logger logger=LoggerFactory.getLogger(this.getClass());

    @Override
    public User saveUser(User user) {
        
logger.info("Saving new user with email: {}", user.getEmail());

        //user id: have to auto generate
        String userId=UUID.randomUUID().toString();
        user.setUserId(userId);
        //password encode
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        //any default value set here

       

        String emailToken=UUID.randomUUID().toString();
        user.setEmailToken(emailToken);
 
        // return userRepository.save(user);
        User savedUser= userRepository.save(user);

        String emailLink=EmailHelper.getLinkForEmailVerification(emailToken);
        user.setEmailToken(emailToken);

        emailService.sendEmail(savedUser.getEmail(),"Verify Email:Email Contact Manager",emailLink);


        return savedUser;

        
    }

    @Override
    public Optional<User> getUserById(String id) {
        logger.info("Fetching user with id: {}", id);
      return userRepository.findById(id);
    }

    @Override
    public Optional<User> updateUser(User user) {
         logger.info("Updating user with id: {}", user.getUserId());

     User user2  =   userRepository.findById(user.getUserId()).orElseThrow(()->new ResourceNotFoundException("User not found!!"));
     //update user2 from user
     user2.setName(user.getName());
     user2.setEmail(user.getEmail());
     user2.setPassword(user.getPassword());
     user2.setAbout(user.getAbout());
     user2.setPhoneno(user.getPhoneno());
     user2.setProfilePic(user.getProfilePic());
     user2.setEnabled(user.isEnabled());
     user2.setEmailVerified(user.isEmailVerified());
     user2.setPhoneVerified(user.isPhoneVerified());
     user2.setProvider(user.getProvider());
     user2.setProviderUserId(user.getProviderUserId());

     //save the user in database
     User save =userRepository.save(user2);

     return Optional.ofNullable(save);

      
    }

    @Override
    public void deleteUser(String id) {
        logger.info("Deleting user with id: {}", id);
       User user2  =   userRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found!!"));
    userRepository.delete(user2);
    }

    @Override
public boolean isUserExist(String userId) {
      logger.debug("Checking if user exists with id: {}", userId);
    // Built-in JPA method! Extremely fast.
    return userRepository.existsById(userId);
}

@Override
public boolean isUserExistByEmail(String email) {
      logger.debug("Checking if user exists with email: {}", email);
    // Custom JPA method (see below)
    return userRepository.existsByEmail(email);
}
    @Override
    public List<User> getAllUsers() {
        logger.info("Fetching all users");
       return userRepository.findAll();
    }

    @Override
    public User getUserByEmail(String email) {
    return userRepository.findByEmail(email).orElse(null);
    }

}
