// FILE: src/main/java/com/example/posbackend/dto/notification/NotificationResponse.java
package com.example.posbackend.dto.notification;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private Long id;
    private String message;
    private LocalDateTime createdAt;

    private Long createdById;
    private String createdByName;
}
