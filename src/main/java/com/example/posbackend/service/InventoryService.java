// FILE: src/main/java/com/example/posbackend/service/InventoryService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.inventory.InventoryAdjustRequest;
import com.example.posbackend.dto.inventory.InventoryImportRequest;
import com.example.posbackend.dto.inventory.InventoryResponse;
import com.example.posbackend.dto.inventory.StockHistoryResponse;
import org.springframework.data.domain.Page;

public interface InventoryService {

    Page<InventoryResponse> getInventory(int page, int size, String keyword);

    InventoryResponse importStock(InventoryImportRequest request);

    InventoryResponse adjustStock(InventoryAdjustRequest request);

    Page<StockHistoryResponse> getStockHistory(int page, int size, Long productId);
}
