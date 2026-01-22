package com.example.posbackend.service;

import com.example.posbackend.dto.invoice.InvoiceCreateRequest;
import com.example.posbackend.dto.invoice.InvoiceDetailResponse;
import com.example.posbackend.dto.invoice.InvoiceListItemResponse;
import org.springframework.data.domain.Page;

public interface InvoiceService {

    InvoiceDetailResponse createInvoice(InvoiceCreateRequest request);

    Page<InvoiceListItemResponse> searchInvoices(
            int page,
            int size,
            String fromDate,
            String toDate,
            Long cashierId,
            String paymentMethod
    );

    InvoiceDetailResponse getInvoiceDetail(Long id);

    void deleteInvoice(Long id);
}
