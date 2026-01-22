package com.example.posbackend.dto.user;

import com.example.posbackend.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @Email(message = "Email không hợp lệ")
    private String email;

    // Cho phép null / rỗng: nếu có giá trị thì đổi mật khẩu
    private String password;

    private Set<Role> roles;
}
