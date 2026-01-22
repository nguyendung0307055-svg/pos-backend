// FILE: src/main/java/com/example/posbackend/dto/promotion/PromotionClearRequest.java
package com.example.posbackend.dto.promotion;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PromotionClearRequest {
    @NotNull
    private Long productId;
}
