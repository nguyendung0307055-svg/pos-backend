package com.example.posbackend.service;

import com.example.posbackend.dto.auth.AuthRequest;
import com.example.posbackend.dto.auth.AuthResponse;
import com.example.posbackend.dto.auth.RegisterRequest;
import com.example.posbackend.dto.user.UserResponse;

public interface AuthService {

    AuthResponse login(AuthRequest request);

    UserResponse register(RegisterRequest request);

    UserResponse getCurrentUser();
}
