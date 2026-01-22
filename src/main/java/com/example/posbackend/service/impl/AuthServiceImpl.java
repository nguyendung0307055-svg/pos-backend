// FILE: src/main/java/com/example/posbackend/service/impl/AuthServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.auth.AuthRequest;
import com.example.posbackend.dto.auth.AuthResponse;
import com.example.posbackend.dto.auth.RegisterRequest;
import com.example.posbackend.dto.user.UserResponse;
import com.example.posbackend.entity.Role;
import com.example.posbackend.entity.User;
import com.example.posbackend.repository.UserRepository;
import com.example.posbackend.service.AuthService;
import com.example.posbackend.service.UserService;
import com.example.posbackend.util.JwtService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User.UserBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    @Override
    public AuthResponse login(AuthRequest request) {
        // 1) Xác thực username/password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2) Lưu vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3) Lấy UserDetails để generate JWT
        UserDetails userDetails;

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            userDetails = (UserDetails) principal;
        } else {
            // Một số cấu hình có thể trả về principal là String (username)
            // => tạo tạm UserDetails chỉ để sinh token
            String usernameFromAuth = authentication.getName();
            UserBuilder builder = org.springframework.security.core.userdetails.User
                    .withUsername(usernameFromAuth)
                    .password("") // không dùng tới
                    .authorities(Collections.emptyList());
            userDetails = builder.build();
        }

        String token = jwtService.generateToken(userDetails);

        // 4) Lấy thông tin User từ DB để trả về cho frontend
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));

        UserResponse userResponse = userService.getById(user.getId());

        return AuthResponse.builder()
                .accessToken(token)
                .user(userResponse)
                .build();
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .roles(Collections.singleton(Role.CASHIER))
                .build();

        User saved = userRepository.save(user);
        return userService.getById(saved.getId());
    }

    @Override
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated");
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));

        return userService.getById(user.getId());
    }
}
