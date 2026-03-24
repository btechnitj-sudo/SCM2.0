package com.scm.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.scm.entities.Contact;
import com.scm.entities.User;

@Repository
public interface  ContactRepository extends  JpaRepository<Contact, String> {

    //find the contact by user
 //  List<Contact> findByUser(User user);


    //for pagination
    Page<Contact> findByUser(User user,Pageable pageable);

    //custom query method
    @Query("Select c from Contact c where c.user.id= :userId")
    List<Contact> findByUserId(@Param("userId") String userId);

    Page<Contact> findByUserAndNameContaining(User user,String nameKeyword,  Pageable pageable);
    Page<Contact> findByUserAndEmailContaining(User user,String emailKeyword,Pageable pageable);
    Page<Contact> findByUserAndPhoneNumberContaining(User user,String phoneKeyword,Pageable pageable);

   
    
}
