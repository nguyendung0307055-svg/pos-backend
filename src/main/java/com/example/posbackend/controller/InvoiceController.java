package com.example.posbackend.controller;

import com.example.posbackend.dto.invoice.InvoiceCreateRequest;
import com.example.posbackend.dto.invoice.InvoiceDetailResponse;
import com.example.posbackend.dto.invoice.InvoiceListItemResponse;
import com.example.posbackend.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InvoiceController {

    private final InvoiceService invoiceService;

    // Tạo hoá đơn (màn POS sẽ gọi)
    @PostMapping
    public ResponseEntity<InvoiceDetailResponse> createInvoice(
            @Valid @RequestBody InvoiceCreateRequest request
    ) {
        InvoiceDetailResponse response = invoiceService.createInvoice(request);
        return ResponseEntity.ok(response);
    }

    // Danh sách hóa đơn (lọc theo khoảng ngày, nhân viên, phương thức thanh toán)
    @GetMapping
    public ResponseEntity<Page<InvoiceListItemResponse>> getInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String fromDate,      // yyyy-MM-dd
            @RequestParam(required = false) String toDate,        // yyyy-MM-dd
            @RequestParam(required = false) Long cashierId,
            @RequestParam(required = false) String paymentMethod  // CASH / BANK_TRANSFER / E_WALLET
    ) {
        Page<InvoiceListItemResponse> result = invoiceService.searchInvoices(
                page, size, fromDate, toDate, cashierId, paymentMethod
        );
        return ResponseEntity.ok(result);
    }

    // Chi tiết hóa đơn
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDetailResponse> getInvoiceDetail(@PathVariable Long id) {
        InvoiceDetailResponse detail = invoiceService.getInvoiceDetail(id);
        return ResponseEntity.ok(detail);
    }

    // (Tuỳ chọn) huỷ hóa đơn, hoặc đổi trạng thái
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
}
