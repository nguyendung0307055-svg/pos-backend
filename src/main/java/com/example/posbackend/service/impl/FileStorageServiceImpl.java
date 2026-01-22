// FILE: src/main/java/com/example/posbackend/service/impl/FileStorageServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.service.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final String UPLOAD_DIR = "uploads";
    private static final String PRODUCT_DIR = "products";

    @Override
    public String storeProductImage(Long productId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File ảnh không được để trống");
        }

        String original = file.getOriginalFilename();
        String ext = StringUtils.getFilenameExtension(original);
        ext = (ext == null || ext.isBlank()) ? "jpg" : ext.toLowerCase();

        if (!ext.matches("jpg|jpeg|png|webp")) {
            throw new IllegalArgumentException("Chỉ hỗ trợ ảnh: jpg, jpeg, png, webp");
        }

        String filename = "p" + productId + "_" + UUID.randomUUID() + "." + ext;

        try {
            Path dir = Paths.get(UPLOAD_DIR, PRODUCT_DIR).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            Path target = dir.resolve(filename).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // URL public (WebConfig sẽ map /uploads/** => file:uploads/)
            return "/" + UPLOAD_DIR + "/" + PRODUCT_DIR + "/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể lưu ảnh lên server: " + e.getMessage(), e);
        }
    }
}
