// FILE: src/main/java/com/example/posbackend/dto/user/ResetPasswordRequest.java
package com.example.posbackend.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResetPasswordRequest {

    @NotBlank(message = "Mật khẩu mới không được để trống")
    private String newPassword;
}
