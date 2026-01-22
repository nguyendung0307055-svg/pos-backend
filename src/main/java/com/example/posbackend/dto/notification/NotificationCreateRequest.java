// FILE: src/main/java/com/example/posbackend/dto/notification/NotificationCreateRequest.java
package com.example.posbackend.dto.notification;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationCreateRequest {
    @NotBlank
    private String message;
}
