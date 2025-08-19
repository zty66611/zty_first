package com.example.vueimageuploadbackend.repository;

import com.example.vueimageuploadbackend.model.Image;
import com.example.vueimageuploadbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
    List<Image> findByUser(User user);
    List<Image> findByUserId(Long userId);
    void deleteByUser(User user);
}