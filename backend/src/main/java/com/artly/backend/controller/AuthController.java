package com.artly.backend.controller;

import com.artly.backend.model.dto.request.LoginRequest;
import com.artly.backend.model.dto.request.RegisterRequest;
import com.artly.backend.model.dto.response.APIResponse;
import com.artly.backend.model.dto.response.JWTResponse;
import com.artly.backend.model.entity.User;
import com.artly.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<APIResponse<JWTResponse>> login(@Valid @RequestBody LoginRequest userLogin) {
        JWTResponse user =  authService.login(userLogin);
        return ResponseEntity.status(HttpStatus.OK).body(new APIResponse<>(true, "Login successfully!", user, HttpStatus.OK, LocalDateTime.now()));
    }

    @PostMapping("/register")
    public ResponseEntity<APIResponse<User>> registerUser(@Valid @RequestBody RegisterRequest userRegister){
        User newUser = authService.register(userRegister);
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Register user successfully! Please check your email to verify your account.", newUser, HttpStatus.CREATED, LocalDateTime.now()));
    }

    @GetMapping("/verify")
    public ResponseEntity<APIResponse<String>> verifyUser(@RequestParam String token) {
        boolean verified = authService.verifyUser(token);
        if (verified) {
            return ResponseEntity.ok(new APIResponse<>(true, "Xác thực tài khoản thành công! Bạn có thể đăng nhập ngay bây giờ.", null, HttpStatus.OK, LocalDateTime.now()));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new APIResponse<>(false, "Mã xác thực không hợp lệ hoặc đã hết hạn.", null, HttpStatus.BAD_REQUEST, LocalDateTime.now()));
        }
    }
}
