// FILE: src/main/java/com/example/posbackend/service/FileStorageService.java
package com.example.posbackend.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeProductImage(Long productId, MultipartFile file);
}
