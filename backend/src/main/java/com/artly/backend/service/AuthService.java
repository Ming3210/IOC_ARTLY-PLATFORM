package com.artly.backend.service;

import com.artly.backend.model.dto.request.LoginRequest;
import com.artly.backend.model.dto.request.RegisterRequest;
import com.artly.backend.model.dto.response.JWTResponse;
import com.artly.backend.model.entity.User;

public interface AuthService {
    User register(RegisterRequest registerRequest);
    JWTResponse login(LoginRequest loginRequest);
    boolean verifyUser(String token);
}
