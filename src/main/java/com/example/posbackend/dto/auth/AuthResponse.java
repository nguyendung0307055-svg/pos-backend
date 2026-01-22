package com.example.posbackend.dto.auth;

import com.example.posbackend.dto.user.UserResponse;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    // 👈 Tên field cố định: accessToken
    private String accessToken;

    private UserResponse user;
}
