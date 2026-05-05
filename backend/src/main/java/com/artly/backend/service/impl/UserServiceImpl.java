package com.artly.backend.service.impl;

import com.artly.backend.model.dto.request.UserDTO;
import com.artly.backend.model.entity.User;
import com.artly.backend.repository.UserRepository;
import com.artly.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserDTO getUserById(Long id) {
       User user =  userRepository.findById(id).orElseThrow(()-> new UsernameNotFoundException("User not found"));
       return UserDTO.builder()
               .bio(user.getBio())
               .email(user.getEmail())
               .bannerUrl(user.getBannerUrl())
               .displayName(user.getDisplayName())
               .emailVerified(user.isEmailVerified())
               .totalArtworks(user.getTotalArtworks())
               .totalFollowing(user.getTotalFollowing())
               .twitterHandle(user.getTwitterHandle())
               .websiteUrl(user.getWebsiteUrl())
               .premium(user.isPremium())
               .id(user.getId())
               .username(user.getUsername())
               .avatarUrl(user.getAvatarUrl())
               .role(user.getRole())
               .status(user.getStatus())
               .totalFollowers(user.getTotalFollowers())
               .totalLikesRcv(user.getTotalLikesRcv())
               .build();
    }

    @Override
    public Optional<UserDTO> getUserByUsername(String username) {
        return userRepository.findByUsernameOrEmail(username).map(user -> {
            UserDTO dto = new UserDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setDisplayName(user.getDisplayName());
            dto.setRole(user.getRole());
            dto.setStatus(user.getStatus());
            return dto;
        });
    }
}
