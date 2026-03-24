package com.scm.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.scm.entities.Contact;
import com.scm.entities.User;

public interface ContactService {

    //save contacts
    Contact save (Contact contact);

    //update contacts
    Contact update (Contact contact);


    //get contacts
    List<Contact> getAll();

    //get contact by id

    Contact getById(String id);

    //delete contact

    void delete (String id);

    //search contact
    // List<Contact> search (String name, String email,String phoneNumber);
    Page<Contact> searchByName(String nameKeyword,int size,int page,String sortBy,String direction, User user);
     Page<Contact> searchByEmail(String emailKeyword,int size,int page,String sortBy,String direction, User user);
    Page<Contact> searchByPhoneNumber(String phoneNumberkeyword,int size,int page,String sortBy,String direction, User user);


    //get contacts by userid
    List<Contact> getByUserId (String userId);

    // List<Contact> getByUser(User user);
    Page<Contact> getByUser(User user,int page,int size,String sortBy,String direction);

    
}
