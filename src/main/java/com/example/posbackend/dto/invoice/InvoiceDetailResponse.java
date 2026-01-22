package com.example.posbackend.dto.invoice;

import com.example.posbackend.entity.PaymentMethod;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDetailResponse {

    private Long id;

    private Double totalAmount;
    private PaymentMethod paymentMethod;

    private Long cashierId;
    private String cashierName;

    private LocalDateTime createdAt;

    private List<InvoiceItemResponse> items;
}
