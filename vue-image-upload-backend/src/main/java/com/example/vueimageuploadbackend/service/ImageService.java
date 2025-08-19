package com.example.vueimageuploadbackend.service;

import com.example.vueimageuploadbackend.model.Image;
import com.example.vueimageuploadbackend.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageService {
    Image uploadImage(MultipartFile file, User user);
    Image getImageById(Long id);
    List<Image> getImagesByUser(User user);
    void deleteImage(Long id);
    String analyzeImage(Image image);
}