// FILE: src/main/java/com/example/posbackend/service/impl/PromotionServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.promotion.PromotionApplyRequest;
import com.example.posbackend.dto.product.ProductResponse;
import com.example.posbackend.entity.Inventory;
import com.example.posbackend.entity.Product;
import com.example.posbackend.repository.InventoryRepository;
import com.example.posbackend.repository.ProductRepository;
import com.example.posbackend.service.PromotionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PromotionServiceImpl implements PromotionService {

    private final ProductRepository productRepository;

    // ✅ FIX: dùng InventoryRepository (repo) thay vì InventoryServiceImpl (service)
    private final InventoryRepository inventoryRepository;

    @Override
    public ProductResponse applyPromotion(PromotionApplyRequest request) {
        Product p = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm id=" + request.getProductId()));

        p.setDiscountPercent(request.getDiscountPercent());
        p.setDiscountActive(true);
        p.setDiscountNote(request.getNote());

        Product saved = productRepository.save(p);
        return map(saved);
    }

    @Override
    public ProductResponse clearPromotion(Long productId) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm id=" + productId));

        p.setDiscountPercent(null);
        p.setDiscountActive(false);
        p.setDiscountNote(null);

        Product saved = productRepository.save(p);
        return map(saved);
    }

    @Override
    public List<ProductResponse> getActivePromotions() {
        // đơn giản: lọc tại memory (vì project bài tập). Nếu muốn tối ưu thì viết query.
        return productRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getDiscountActive()) && p.getDiscountPercent() != null && p.getDiscountPercent() > 0)
                .map(this::map)
                .toList();
    }

    private ProductResponse map(Product product) {
        int qty = inventoryRepository.findByProduct(product)
                .map(Inventory::getQuantity)
                .orElse(0);

        Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;
        String categoryName = product.getCategory() != null ? product.getCategory().getName() : null;

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .price(product.getPrice())
                .description(product.getDescription())
                .costPrice(product.getCostPrice())
                .active(product.getActive())
                .imageUrl(product.getImageUrl())
                .categoryId(categoryId)
                .categoryName(categoryName)
                .quantity(qty)

                .discountPercent(product.getDiscountPercent())
                .discountActive(product.getDiscountActive())
                .discountNote(product.getDiscountNote())
                .finalPrice(product.getFinalPrice())

                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
