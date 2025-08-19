package com.example.vueimageuploadbackend.service;

import com.example.vueimageuploadbackend.model.User;
import java.util.Optional;

public interface UserService {
    User registerUser(User user);
    User findByUsername(String username);
    User findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    User updateUser(User user);
    void deleteUser(Long userId);
}