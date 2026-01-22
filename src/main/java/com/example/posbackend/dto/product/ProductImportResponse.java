// FILE: src/main/java/com/example/posbackend/dto/product/ProductImportResponse.java
package com.example.posbackend.dto.product;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportResponse {

    private int successCount;
    private int failCount;

    @Builder.Default
    private List<ProductImportError> errors = new ArrayList<>();
}
