// FILE: src/main/java/com/example/posbackend/dto/user/UserResponse.java
package com.example.posbackend.dto.user;

import com.example.posbackend.entity.Role;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private Set<Role> roles;

    // ✅ trả ra để UI biết đang active hay bị khóa
    private boolean active;
}
