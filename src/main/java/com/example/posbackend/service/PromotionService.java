// FILE: src/main/java/com/example/posbackend/service/PromotionService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.promotion.PromotionApplyRequest;
import com.example.posbackend.dto.product.ProductResponse;

import java.util.List;

public interface PromotionService {
    ProductResponse applyPromotion(PromotionApplyRequest request);
    ProductResponse clearPromotion(Long productId);
    List<ProductResponse> getActivePromotions();
}
