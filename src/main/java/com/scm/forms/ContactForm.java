package com.scm.forms;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ContactForm {
    
    @NotBlank(message="Name is required")
    private String name;

    @NotBlank(message="Email is required")
    @Email(message="Invalid email address[example@gmail.com]")
    private String email;

@NotBlank(message="phone number is required")
    private String phoneNumber;

    @NotBlank(message="Address is required")
    private String address;

    private String description;
     
    private boolean favourite;

    private String websiteLink;

    private String linkedInLink;

    //annotation create to validate file
    //size
    //resolution
    private MultipartFile contactImage;

    private String picture;


}
