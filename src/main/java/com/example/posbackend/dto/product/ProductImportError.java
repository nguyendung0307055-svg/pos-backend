// FILE: src/main/java/com/example/posbackend/dto/product/ProductImportError.java
package com.example.posbackend.dto.product;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImportError {
    private int row;
    private String message;
}
