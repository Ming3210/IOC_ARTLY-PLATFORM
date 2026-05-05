package com.artly.backend.service.impl;

import com.artly.backend.model.dto.request.LoginRequest;
import com.artly.backend.model.dto.request.RegisterRequest;
import com.artly.backend.model.dto.response.JWTResponse;
import com.artly.backend.model.entity.User;
import com.artly.backend.utils.enums.UserStatus;
import com.artly.backend.repository.UserRepository;
import com.artly.backend.security.jwt.JWTProvider;
import com.artly.backend.security.principal.UserPrincipal;
import com.artly.backend.service.AuthService;
import com.artly.backend.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private MailService mailService;


    @Override
    public User register(RegisterRequest registerRequest) {
        if (userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Tên tài khoản đã tồn tại");
        }

        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }
        User user = new User();

        user.setUsername(registerRequest.getUsername());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setRole(registerRequest.getRole());
        user.setStatus(UserStatus.PENDING); // Đặt trạng thái chờ xác thực
        user.setVerificationToken(UUID.randomUUID().toString()); // Tạo token ngẫu nhiên
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        User savedUser = userRepository.save(user);
        
        // Gửi email chào mừng (Bất đồng bộ)
        mailService.sendWelcomeEmail(savedUser);
        
        return savedUser;


    }

    @Override
    public JWTResponse login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("User không tồn tại"));

            if (user.getStatus() == UserStatus.PENDING) {
                throw new RuntimeException("Tài khoản chưa được xác thực email. Vui lòng kiểm tra hộp thư.");
            }
            
            if (user.getStatus() == UserStatus.BANNED) {
                throw new RuntimeException("Tài khoản của bạn đã bị khóa.");
            }

            String accessToken = jwtProvider.generateToken(user.getUsername());
            String refreshToken = jwtProvider.generateRefreshToken(user.getUsername());

            return JWTResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getDisplayName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .status(user.getStatus())

                    .authorities(userPrincipal.getAuthorities())
                    .token(accessToken)
                    .refreshToken(refreshToken)
                    .build();

        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Sai tài khoản hoặc mật khẩu");
        } catch (AuthenticationException e) {
            throw new RuntimeException("Xác thực thất bại: " + e.getMessage());
        }
    }

    @Override
    public boolean verifyUser(String token) {
        Optional<User> userOpt = userRepository.findByVerificationToken(token);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setStatus(UserStatus.ACTIVE);
            user.setEmailVerified(true);
            user.setVerificationToken(null); // Xóa token sau khi dùng
            userRepository.save(user);
            return true;
        }
        return false;
    }
}
