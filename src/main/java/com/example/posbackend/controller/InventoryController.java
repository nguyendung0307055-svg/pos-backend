// FILE: src/main/java/com/example/posbackend/controller/InventoryController.java
package com.example.posbackend.controller;

import com.example.posbackend.dto.inventory.InventoryAdjustRequest;
import com.example.posbackend.dto.inventory.InventoryImportRequest;
import com.example.posbackend.dto.inventory.InventoryResponse;
import com.example.posbackend.dto.inventory.StockHistoryResponse;
import com.example.posbackend.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<Page<InventoryResponse>> getInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(inventoryService.getInventory(page, size, keyword));
    }

    @PostMapping("/import")
    public ResponseEntity<InventoryResponse> importStock(
            @Valid @RequestBody InventoryImportRequest request
    ) {
        return ResponseEntity.ok(inventoryService.importStock(request));
    }

    @PostMapping("/adjust")
    public ResponseEntity<InventoryResponse> adjustStock(
            @Valid @RequestBody InventoryAdjustRequest request
    ) {
        return ResponseEntity.ok(inventoryService.adjustStock(request));
    }

    @GetMapping("/history")
    public ResponseEntity<Page<StockHistoryResponse>> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long productId
    ) {
        return ResponseEntity.ok(inventoryService.getStockHistory(page, size, productId));
    }
}
