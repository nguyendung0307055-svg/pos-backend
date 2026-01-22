// FILE: src/main/java/com/example/posbackend/dto/product/ProductImportResult.java
package com.example.posbackend.dto.product;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportResult {
    private int totalRows;
    private int createdCount;
    private int updatedCount;
    private int failedCount;

    @Builder.Default
    private List<ProductImportError> errors = new ArrayList<>();
}
