// FILE: src/main/java/com/example/posbackend/service/NotificationService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.notification.NotificationCreateRequest;
import com.example.posbackend.dto.notification.NotificationResponse;

import java.util.List;

public interface NotificationService {
    NotificationResponse create(NotificationCreateRequest request, String username);
    List<NotificationResponse> getAll();
}
