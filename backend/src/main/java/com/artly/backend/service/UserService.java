package com.artly.backend.service;

import com.artly.backend.model.dto.request.UserDTO;
import com.artly.backend.model.entity.User;

import java.util.Optional;

public interface UserService {
    UserDTO getUserById(Long id);
    Optional<UserDTO> getUserByUsername(String username);
}
