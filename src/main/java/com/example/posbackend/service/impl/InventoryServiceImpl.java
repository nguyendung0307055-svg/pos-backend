// FILE: src/main/java/com/example/posbackend/service/impl/InventoryServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.inventory.InventoryAdjustRequest;
import com.example.posbackend.dto.inventory.InventoryImportRequest;
import com.example.posbackend.dto.inventory.InventoryResponse;
import com.example.posbackend.dto.inventory.StockHistoryResponse;
import com.example.posbackend.entity.Inventory;
import com.example.posbackend.entity.Product;
import com.example.posbackend.entity.StockHistory;
import com.example.posbackend.entity.StockType;
import com.example.posbackend.repository.InventoryRepository;
import com.example.posbackend.repository.ProductRepository;
import com.example.posbackend.repository.StockHistoryRepository;
import com.example.posbackend.service.InventoryService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final StockHistoryRepository stockHistoryRepository;

    @Override
    public Page<InventoryResponse> getInventory(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<Inventory> invPage;
        if (keyword != null && !keyword.isBlank()) {
            invPage = inventoryRepository.search(keyword.trim(), pageable);
        } else {
            invPage = inventoryRepository.findAll(pageable);
        }

        return invPage.map(this::mapInventoryToResponse);
    }

    @Override
    public InventoryResponse importStock(InventoryImportRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với id = " + request.getProductId()));

        Inventory inv = inventoryRepository.findByProduct(product).orElseGet(() -> {
            Inventory created = Inventory.builder()
                    .product(product)
                    .sku(product.getSku())
                    .quantity(0)
                    .warehouse("Kho chính")
                    .build();
            return inventoryRepository.save(created);
        });

        String warehouse = (request.getWarehouse() == null || request.getWarehouse().isBlank())
                ? (inv.getWarehouse() == null || inv.getWarehouse().isBlank() ? "Kho chính" : inv.getWarehouse())
                : request.getWarehouse().trim();
        inv.setWarehouse(warehouse);

        int current = inv.getQuantity() == null ? 0 : inv.getQuantity();
        int add = request.getQuantity() == null ? 0 : request.getQuantity();
        inv.setQuantity(current + add);

        Inventory saved = inventoryRepository.save(inv);

        StockHistory h = StockHistory.builder()
                .product(product)
                .sku(product.getSku())
                .type(StockType.IMPORT)
                .quantityChange(add)
                .note(request.getNote())
                .build();
        stockHistoryRepository.save(h);

        return mapInventoryToResponse(saved);
    }

    @Override
    public InventoryResponse adjustStock(InventoryAdjustRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với id = " + request.getProductId()));

        Inventory inv = inventoryRepository.findByProduct(product).orElseGet(() -> {
            Inventory created = Inventory.builder()
                    .product(product)
                    .sku(product.getSku())
                    .quantity(0)
                    .warehouse("Kho chính")
                    .build();
            return inventoryRepository.save(created);
        });

        int current = inv.getQuantity() == null ? 0 : inv.getQuantity();
        int change = request.getQuantityChange() == null ? 0 : request.getQuantityChange();
        int next = current + change;

        if (next < 0) {
            throw new IllegalArgumentException("Không thể điều chỉnh vì tồn kho sẽ âm. Tồn hiện tại: " + current);
        }

        inv.setQuantity(next);
        Inventory saved = inventoryRepository.save(inv);

        StockType type = change >= 0 ? StockType.ADJUST_UP : StockType.ADJUST_DOWN;

        StockHistory h = StockHistory.builder()
                .product(product)
                .sku(product.getSku())
                .type(type)
                .quantityChange(change)
                .note(request.getNote())
                .build();
        stockHistoryRepository.save(h);

        return mapInventoryToResponse(saved);
    }

    @Override
    public Page<StockHistoryResponse> getStockHistory(int page, int size, Long productId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending()));

        Page<StockHistory> historyPage = (productId != null)
                ? stockHistoryRepository.findByProductId(productId, pageable)
                : stockHistoryRepository.findAll(pageable);

        return historyPage.map(this::mapHistoryToResponse);
    }

    // ✅ CHỖ NÀY ĐÃ ĐƯỢC SỬA ĐỂ TRẢ VỀ imageUrl
    private InventoryResponse mapInventoryToResponse(Inventory inv) {
        Long productId = null;
        String productName = null;
        String sku = inv.getSku();
        String imageUrl = null;            // <-- thêm

        Product product = inv.getProduct();
        if (product != null) {
            productId = product.getId();
            productName = product.getName();
            if (sku == null) sku = product.getSku();
            imageUrl = product.getImageUrl();   // <-- lấy ảnh từ product
        }

        return InventoryResponse.builder()
                .id(inv.getId())
                .productId(productId)
                .productName(productName)
                .sku(sku)
                .quantity(inv.getQuantity() == null ? 0 : inv.getQuantity())
                .warehouse(inv.getWarehouse())
                .imageUrl(imageUrl)              // <-- map sang DTO
                .build();
    }

    private StockHistoryResponse mapHistoryToResponse(StockHistory h) {
        Long productId = null;
        String productName = null;
        String sku = h.getSku();

        if (h.getProduct() != null) {
            productId = h.getProduct().getId();
            productName = h.getProduct().getName();
            if (sku == null) sku = h.getProduct().getSku();
        }

        return StockHistoryResponse.builder()
                .id(h.getId())
                .productId(productId)
                .productName(productName)
                .sku(sku)
                .type(h.getType())
                .quantityChange(h.getQuantityChange() == null ? 0 : h.getQuantityChange())
                .note(h.getNote())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
