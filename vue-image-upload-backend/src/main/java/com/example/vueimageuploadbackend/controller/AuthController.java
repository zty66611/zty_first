package com.example.vueimageuploadbackend.controller;

import com.example.vueimageuploadbackend.model.User;
import com.example.vueimageuploadbackend.repository.UserRepository;
import com.example.vueimageuploadbackend.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        logger.debug("Login request received for username: {}", loginRequest.getUsername());
        try {
            Optional<User> userOptional = userRepository.findByUsername(loginRequest.getUsername());
            logger.debug("User found: {}", userOptional.isPresent());

            if (!userOptional.isPresent()) {
                logger.debug("User not found: {}", loginRequest.getUsername());
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "用户不存在");
                return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
            }

            User user = userOptional.get();
            logger.debug("User found, checking password");

            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                logger.debug("Password mismatch for user: {}", loginRequest.getUsername());
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "密码错误");
                return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
            }

            logger.debug("Password matched, generating token");
            String token = tokenProvider.generateToken(user.getUsername());
            logger.debug("Token generated successfully");

            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("fullName", user.getFullName());
            response.put("token", token);
            logger.debug("Login response prepared: {}", response);

            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            logger.error("Error during login process for username: {}", loginRequest.getUsername(), ex);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "登录处理错误");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return new ResponseEntity<>(Map.of("message", "用户名已存在"), HttpStatus.BAD_REQUEST);
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return new ResponseEntity<>(Map.of("message", "邮箱已被注册"), HttpStatus.BAD_REQUEST);
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        // 加密密码
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        
        // 保存用户
        userRepository.save(user);
        
        return ResponseEntity.ok(Map.of("message", "注册成功"));
    }

    // LoginRequest 内部类
    public static class LoginRequest {
        private String username;
        private String password;

        // getter 和 setter
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    // RegisterRequest 内部类
    public static class RegisterRequest {
        private String username;
        private String email;
        private String password;

        // getter 和 setter
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}