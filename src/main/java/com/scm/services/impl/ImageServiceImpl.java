package com.scm.services.impl;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.scm.services.ImageService;

@Service
public class ImageServiceImpl  implements ImageService{
    
private Cloudinary cloudinary;


    public ImageServiceImpl(Cloudinary cloudinary) {
    this.cloudinary = cloudinary;
}


// You can define common reusable transformations as constants, no need to repeat code
private static final Transformation CONTACT_IMAGE_RESIZE = new Transformation()
        .width(800)
        .crop("limit");

 @Override
public String uploadImage(MultipartFile contactImage) {

    // Debug: Check what we're receiving
        System.out.println("=== DEBUG START ===");
        System.out.println("File name: " + contactImage.getOriginalFilename());
        System.out.println("File size: " + contactImage.getSize() + " bytes");
        System.out.println("Content type: " + contactImage.getContentType());
        System.out.println("Is empty: " + contactImage.isEmpty());
        
        // Check if file is empty
        if (contactImage.isEmpty()) {
            System.out.println("ERROR: File is empty!");
            throw new RuntimeException("Please select a valid image file");
        }
        
        // Check file size
        if (contactImage.getSize() == 0) {
            System.out.println("ERROR: File size is 0 bytes!");
            throw new RuntimeException("The selected file is empty");
        }
    // // 🎯 Pre validate files early, before calling Cloudinary API
    // if(contactImage.getSize() > 5 * 1024 * 1024) throw new RuntimeException("Max image upload size is 5MB");
    // if(!List.of("image/jpeg", "image/png", "image/webp","image/jpg").contains(contactImage.getContentType()))
    //     throw new RuntimeException("Only JPG, PNG and WebP images are allowed");

    String uniquePublicId = UUID.randomUUID().toString();

    try {
        Map<?, ?> uploadResponse = cloudinary.uploader().upload(
                // 🎯 Pass input stream directly, no need to read to byte[]
                // contactImage.getInputStream(),
                 contactImage.getBytes(),
                // 🎯 Use native Java Map.of instead of manual HashMap
                Map.of(
                    "public_id", uniquePublicId,
                    "folder", "uploads/contacts",
                    "quality", "auto",
                    "fetch_format", "auto",
                    "resource_type", "image"
                )
        );

        /*
        💡 Modern Upgrade: Use a Java Record to return BOTH secure_url + public_id, so you can save
        the public_id to your database to delete images later when you delete contact entries:
        public record UploadResult(String secureUrl, String publicId) {}
        return new UploadResult(uploadResponse.get("secure_url").toString(), uniquePublicId);
        */
        return uploadResponse.get("secure_url").toString();

    } catch (IOException e) {
        throw new RuntimeException("Failed to upload image to Cloudinary", e);
    }
}

@Override
public String getUrlFromPublicId(String publicId) {
    return cloudinary.url()
            // 🎯 Reuse the constant transformation we defined earlier, no repeated code
            .transformation(CONTACT_IMAGE_RESIZE)
            .generate(publicId);
}

  /* @Override
    public String uploadImage(MultipartFile contactImage) {

        
        //code likhna hoga jo image ko upload kar rha ho

        // Generate 100% unique file ID, ZERO risk of filename conflicts / overwrites
        String uniquePublicId = UUID.randomUUID().toString();

        // String filename=UUID.randomUUID().toString();

         try {
            // 🎯 No more manual input stream reading!
            // Spring's built-in MultipartFile.getBytes() safely reads 100% of the file with zero buffer errors
            Map<?, ?> uploadResponse = cloudinary.uploader().upload(
                    contactImage.getBytes(),
                    // Use native Java Map.of, no 3rd party utility classes required
                    Map.of(
                        "public_id", uniquePublicId,
                        // 🎯 Modern best practice: Organize uploads into folders in your Cloudinary media library
                        "folder", "uploads/contacts",
                        // Auto optimize images: Cloudinary reduces file size by ~70% with NO visible quality loss
                        "quality", "auto",
                        "fetch_format", "auto", // automatically serve modern AVIF / WebP format to end users
                        "resource_type", "image" // automatically reject non-image files
                    )
            );

             // Return the permanent HTTPS URL you can directly save to your database
            return uploadResponse.get("secure_url").toString();

        // try {
        //     byte[] data =new byte[contactImage.getInputStream().available()];

        //     contactImage.getInputStream().read(data);

        //     cloudinary.uploader().upload(data,ObjectUtils.asMap("public_id",contactImage.getOriginalFilename()));


 } catch (IOException e) {
            // 🎯 No more silent printStackTrace!
            // Throw exception so your Global Exception Handler can catch it and show user friendly error messages
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }
    }

        // } catch (IOException e) {
            
        //     e.printStackTrace();
        // }

        //return hoga :url





   
@Override
public String getUrlFromPublicId(String publicId) {
    return cloudinary
            .url()
            // On-the-fly image transformations (you never need to re-upload images to edit them)
            // This is the most widely used Cloudinary feature in 2026
            .transformation()
            .width(800)
            .crop("limit") // auto resize large images to max 800px width, never stretch small images
            .generate(publicId);
} */ 
}
