package com.scm.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.forms.ContactForm;
import com.scm.forms.ContactSearchForm;
import com.scm.helpers.GetEmailHelper;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.ContactService;
import com.scm.services.ImageService;
import com.scm.services.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/user/contact")
public class ContactController {

    private Logger logger=LoggerFactory.getLogger(ContactController.class);

    UserService userService;

    ContactService contactService;

    ImageService imageService;

   



    public ContactController(UserService userService, ContactService contactService, ImageService imageService) {
        this.userService = userService;
        this.contactService = contactService;
        this.imageService = imageService;
    }


    //add contact page:handler
    @GetMapping("/add")
    public String addContactView(Model model){

        ContactForm contactForm= new ContactForm();
        // contactForm.setName("Naveen");
    

        model.addAttribute("contactForm",contactForm);


        return "user/add-contact";
    }


    @PostMapping("/add")
    public String saveContact(@Valid @ModelAttribute ContactForm contactForm,BindingResult result,Authentication authentication,Model model,RedirectAttributes redirectAttributes){
        System.out.println(contactForm);
      //validate the contact form
      if(result.hasErrors()){
         model.addAttribute("appMessage",
                new Message("Please correct the following errors", MessageType.ERROR));
        return "user/add-contact"; // NOT redirect
      }
        
        //process form data
        String username=GetEmailHelper.getEmailOfLoggedInUser(authentication);

        // convert contactForm to contact

        User user = userService.getUserByEmail(username);
        //process te contact picture

        //upload krne ka code


      String fileURL =  imageService.uploadImage(contactForm.getContactImage());

        logger.info("file information:{}",contactForm.getContactImage().getOriginalFilename());
        
        Contact contact=new Contact();
        contact.setName(contactForm.getName());
        contact.setEmail(contactForm.getEmail());
        contact.setFavourite(contactForm.isFavourite());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setAddress(contactForm.getAddress());
        contact.setDescription(contactForm.getDescription());
        contact.setLinkedInLink(contactForm.getLinkedInLink());
        contact.setWebsiteLink(contactForm.getWebsiteLink());
        contact.setPicture(fileURL);

        contact.setUser(user);

        //process form data
        contactService.save(contact);

          redirectAttributes.addFlashAttribute(
        "appMessage",
        new Message("Registration successful", MessageType.SUCCESS)
    );


        return "redirect:/user/contact/add";

    }


    @GetMapping
    public String viewContacts(@RequestParam(value="page",defaultValue="0")int page,@RequestParam(value="size",defaultValue="2")int size,@RequestParam(value="sortBy",defaultValue="name")String sortBy,@RequestParam(value="direction",defaultValue="asc")String direction,Model model,Authentication authentication){

//load all the user contacts
String username=GetEmailHelper.getEmailOfLoggedInUser(authentication);

User user=userService.getUserByEmail(username);

// List<Contact> contacts = contactService.getByUser(user);
 Page<Contact> pageContacts = contactService.getByUser(user,page,size,sortBy,direction);



model.addAttribute("pageContacts",pageContacts);

model.addAttribute("contactSearchForm",new ContactSearchForm());



      return "user/contacts";
    }

    //search handler
@GetMapping("/search")
public String searchHandler(@ModelAttribute ContactSearchForm contactSearchForm,@RequestParam(value="size",defaultValue="2")int size,@RequestParam(value="page",defaultValue="0")int page,@RequestParam(value="sortBy",defaultValue="name")String sortBy,@RequestParam(value="direction",defaultValue="asc")String direction,Model model,Authentication authentication){
    
    logger.info("field {} keyword {}", contactSearchForm.getField(), contactSearchForm.getKeyword());

String field=contactSearchForm.getField();
String keyword=contactSearchForm.getKeyword();

    User user=userService.getUserByEmail(GetEmailHelper.getEmailOfLoggedInUser(authentication));


    Page<Contact> pageContacts = Page.empty();

    
    if(field.equalsIgnoreCase("name")){
 pageContacts=contactService.searchByName(keyword,size,page,sortBy,direction,user);

    }
    else if(field.equalsIgnoreCase("email")){
        pageContacts=contactService.searchByEmail(keyword,size,page,sortBy,direction,user);
    }
    else if(field.equalsIgnoreCase("phone")){
        pageContacts=contactService.searchByPhoneNumber(keyword,size,page,sortBy,direction,user);
    }

    logger.info("pageContacts {}", pageContacts);

    model.addAttribute("contactSearchForm",contactSearchForm);

    model.addAttribute("pageContacts",pageContacts);



    return "user/search";
}

@GetMapping("/delete/{contactId}")
public String deleteContact(@PathVariable String contactId,RedirectAttributes redirectAttributes){

    contactService.delete(contactId);

    logger.info("contact deleted: {}",contactId);

    redirectAttributes.addFlashAttribute(
        "appMessage",
        new Message("Contact deleted successfully", MessageType.SUCCESS)
    );


    return "redirect:/user/contact";

}
    
//update handler
@GetMapping("/update/{contactId}")
public String updateContact(@PathVariable String contactId,Model model){
    
    Contact contact = contactService.getById(contactId);

   ContactForm contactForm=new ContactForm();
   contactForm.setName(contact.getName());
   contactForm.setPhoneNumber(contact.getPhoneNumber());
   contactForm.setEmail(contact.getEmail());
   contactForm.setFavourite(contact.isFavourite());
   contactForm.setAddress(contact.getAddress());
   contactForm.setDescription(contact.getDescription());
   contactForm.setLinkedInLink(contact.getLinkedInLink());
   contactForm.setWebsiteLink(contact.getWebsiteLink());
   contactForm.setPicture(contact.getPicture());


 model.addAttribute("contactForm",contactForm);
 model.addAttribute("contactId",contactId);



    return "user/update_contact_view";

}

@PostMapping("/update/{contactId}")
public String updateContactProcess(@PathVariable String contactId,@Valid @ModelAttribute ContactForm contactForm,BindingResult result,Model model,RedirectAttributes redirectAttributes){


    if(result.hasErrors()){

        return "user/update_contact_view";


    }
   // ✅ 1. Load EXISTING contact from database first. Never new Contact()
    Contact existingContact = contactService.getById(contactId);

    if(existingContact == null) {
        redirectAttributes.addFlashAttribute("appMessage", new Message("Contact not found", MessageType.ERROR));
        return "redirect:/user/contact";
    }


    // ✅ 2. Update only the fields from the form
    existingContact.setName(contactForm.getName());
    existingContact.setPhoneNumber(contactForm.getPhoneNumber());
    existingContact.setEmail(contactForm.getEmail());
    existingContact.setFavourite(contactForm.isFavourite());
    existingContact.setAddress(contactForm.getAddress());
    existingContact.setDescription(contactForm.getDescription());
    existingContact.setWebsiteLink(contactForm.getWebsiteLink());
    existingContact.setLinkedInLink(contactForm.getLinkedInLink());


   //process image
  if(contactForm.getContactImage()!=null && !contactForm.getContactImage().isEmpty()){
 // ✅ Optional: Delete old image first if it exists
    // if(existingContact.getCloudinaryImagePublicId() != null) {
    //     imageService.deleteImage(existingContact.getCloudinaryImagePublicId());
    // }


    String fileName= UUID.randomUUID().toString();
 String imageUrl= imageService.uploadImage(contactForm.getContactImage());
 existingContact.setCloudinaryImagePublicId(imageUrl);
 existingContact.setPicture(imageUrl);
 contactForm.setPicture(imageUrl);
  } 

  
  
   

    // ✅ 4. Save the updated existing contact
    Contact updatedContact = contactService.update(existingContact);


    // ✅ 5. Success message
    redirectAttributes.addFlashAttribute("appMessage", new Message("Contact updated successfully", MessageType.SUCCESS));


    // ✅ 6. Correct redirect
    return "redirect:/user/contact";

    // OR if you want to stay on the edit page after update:
//      return "redirect:/user/contact/update/" + contactId;
// }
}

}