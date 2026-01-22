package com.example.posbackend.dto.invoice;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceCreateRequest {

    @NotNull(message = "cashierId không được để trống")
    private Long cashierId;

    /**
     * PAYMENT_METHOD: CASH, BANK_TRANSFER, E_WALLET
     */
    @NotNull(message = "paymentMethod không được để trống")
    private String paymentMethod;

    @NotEmpty(message = "Danh sách sản phẩm không được để trống")
    private List<InvoiceItemRequest> items;
}
