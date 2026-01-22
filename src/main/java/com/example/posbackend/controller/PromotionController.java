// FILE: src/main/java/com/example/posbackend/controller/PromotionController.java
package com.example.posbackend.controller;

import com.example.posbackend.dto.promotion.PromotionApplyRequest;
import com.example.posbackend.dto.promotion.PromotionClearRequest;
import com.example.posbackend.dto.product.ProductResponse;
import com.example.posbackend.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PromotionController {

    private final PromotionService promotionService;

    @GetMapping("/active")
    public ResponseEntity<List<ProductResponse>> getActivePromotions() {
        return ResponseEntity.ok(promotionService.getActivePromotions());
    }

    // ✅ Chỉ ADMIN được áp dụng
    @PostMapping("/apply")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> apply(@Valid @RequestBody PromotionApplyRequest request) {
        return ResponseEntity.ok(promotionService.applyPromotion(request));
    }

    // ✅ Chỉ ADMIN được gỡ
    @PostMapping("/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> clear(@Valid @RequestBody PromotionClearRequest request) {
        return ResponseEntity.ok(promotionService.clearPromotion(request.getProductId()));
    }
}
