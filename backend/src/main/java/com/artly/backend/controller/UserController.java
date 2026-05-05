package com.artly.backend.controller;

import com.artly.backend.model.dto.request.LoginRequest;
import com.artly.backend.model.dto.response.APIResponse;
import com.artly.backend.model.dto.response.JWTResponse;
import com.artly.backend.model.entity.User;
import com.artly.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController("api/v1/users")
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;



//    @GetMapping("/{id}")
//    public ResponseEntity<APIResponse<JWTResponse>> getUserById(Long id) {
//        User user =  userService.getUserById(id);
//        return ResponseEntity.status(HttpStatus.OK).body(new APIResponse<>(true, "Login successfully!", user, HttpStatus.OK, LocalDateTime.now()));
//    }

}
