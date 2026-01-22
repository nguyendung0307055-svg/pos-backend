// FILE: src/main/java/com/example/posbackend/controller/FileController.java
package com.example.posbackend.controller;

import com.example.posbackend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FileController {

    private final FileStorageService fileStorageService;

    // ✅ FIX: truyền đúng productId + file
    // POST /api/files/products/{productId} (form-data: file)
    @PostMapping("/products/{productId}")
    public ResponseEntity<Map<String, Object>> uploadProductImage(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file
    ) {
        String url = fileStorageService.storeProductImage(productId, file);
        return ResponseEntity.ok(Map.of(
                "imageUrl", url
        ));
    }
}
