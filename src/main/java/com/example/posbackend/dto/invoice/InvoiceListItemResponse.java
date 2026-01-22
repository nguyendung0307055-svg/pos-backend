package com.example.posbackend.dto.invoice;

import com.example.posbackend.entity.PaymentMethod;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceListItemResponse {

    private Long id;

    private Double totalAmount;
    private PaymentMethod paymentMethod;

    private String cashierName;

    private LocalDateTime createdAt;
}
