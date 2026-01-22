// FILE: src/main/java/com/example/posbackend/dto/promotion/PromotionApplyRequest.java
package com.example.posbackend.dto.promotion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PromotionApplyRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    @Max(90)
    private Integer discountPercent;

    private String note;
}
