package com.artly.backend.security.principal;

import com.artly.backend.model.entity.User;
import com.artly.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepository.findByUsernameOrEmail(username).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        return UserPrincipal.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .password(user.getPasswordHash())
                .createdAt(user.getCreatedAt().toLocalDateTime())
                .updatedAt(user.getUpdatedAt().toLocalDateTime())
                .status(user.getStatus())
                .authorities(Collections.singleton(new SimpleGrantedAuthority(user.getRole().name())))
                .build();
    }
}
