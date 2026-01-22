// FILE: src/main/java/com/example/posbackend/service/impl/InvoiceServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.invoice.InvoiceCreateRequest;
import com.example.posbackend.dto.invoice.InvoiceDetailResponse;
import com.example.posbackend.dto.invoice.InvoiceItemRequest;
import com.example.posbackend.dto.invoice.InvoiceItemResponse;
import com.example.posbackend.dto.invoice.InvoiceListItemResponse;
import com.example.posbackend.entity.Inventory;
import com.example.posbackend.entity.Invoice;
import com.example.posbackend.entity.InvoiceItem;
import com.example.posbackend.entity.PaymentMethod;
import com.example.posbackend.entity.Product;
import com.example.posbackend.entity.User;
import com.example.posbackend.repository.InventoryRepository;
import com.example.posbackend.repository.InvoiceRepository;
import com.example.posbackend.repository.ProductRepository;
import com.example.posbackend.repository.UserRepository;
import com.example.posbackend.service.InvoiceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public InvoiceDetailResponse createInvoice(InvoiceCreateRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn phải có ít nhất 1 dòng hàng.");
        }

        User cashier = userRepository.findById(request.getCashierId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên thu ngân"));

        PaymentMethod paymentMethod;
        try {
            paymentMethod = PaymentMethod.valueOf(request.getPaymentMethod());
        } catch (Exception e) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ: " + request.getPaymentMethod());
        }

        Invoice invoice = new Invoice();
        invoice.setCashier(cashier);
        invoice.setPaymentMethod(paymentMethod);

        double total = 0.0;

        for (InvoiceItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với id = " + itemReq.getProductId()));

            Inventory inventory = inventoryRepository.findByProduct(product)
                    .orElseGet(() -> {
                        Inventory inv = Inventory.builder()
                                .product(product)
                                .quantity(0)
                                .warehouse("Kho chính")
                                .build();
                        return inventoryRepository.save(inv);
                    });

            if (inventory.getQuantity() < itemReq.getQuantity()) {
                throw new IllegalArgumentException("Tồn kho không đủ cho sản phẩm: " + product.getName());
            }

            inventory.setQuantity(inventory.getQuantity() - itemReq.getQuantity());
            inventoryRepository.save(inventory);

            // ✅ CHỐT GIÁ THEO finalPrice (đã giảm)
            Double unitPrice = product.getFinalPrice();

            InvoiceItem invoiceItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(unitPrice)
                    .build();

            invoice.addItem(invoiceItem);

            total += unitPrice * itemReq.getQuantity();
        }

        invoice.setTotalAmount(total);

        Invoice saved = invoiceRepository.save(invoice);
        return mapToDetailResponse(saved);
    }

    @Override
    public Page<InvoiceListItemResponse> searchInvoices(
            int page,
            int size,
            String fromDateStr,
            String toDateStr,
            Long cashierId,
            String paymentMethodStr
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        LocalDateTime from = null;
        LocalDateTime to = null;

        if (fromDateStr != null && !fromDateStr.isBlank()) {
            try {
                LocalDate d = LocalDate.parse(fromDateStr);
                from = d.atStartOfDay();
            } catch (Exception ignored) {}
        }

        if (toDateStr != null && !toDateStr.isBlank()) {
            try {
                LocalDate d = LocalDate.parse(toDateStr);
                to = d.atTime(LocalTime.MAX);
            } catch (Exception ignored) {}
        }

        PaymentMethod paymentMethod = null;
        if (paymentMethodStr != null && !paymentMethodStr.isBlank()) {
            try {
                paymentMethod = PaymentMethod.valueOf(paymentMethodStr);
            } catch (IllegalArgumentException ignored) {}
        }

        Page<Invoice> invoicePage = invoiceRepository.searchInvoices(
                from,
                to,
                cashierId,
                paymentMethod,
                pageable
        );

        return invoicePage.map(this::mapToListItemResponse);
    }

    @Override
    public InvoiceDetailResponse getInvoiceDetail(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy hóa đơn với id = " + id));
        return mapToDetailResponse(invoice);
    }

    @Override
    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy hóa đơn với id = " + id));
        invoiceRepository.delete(invoice);
    }

    private InvoiceDetailResponse mapToDetailResponse(Invoice invoice) {
        Long cashierId = null;
        String cashierName = null;
        if (invoice.getCashier() != null) {
            cashierId = invoice.getCashier().getId();
            cashierName = invoice.getCashier().getFullName();
        }

        return InvoiceDetailResponse.builder()
                .id(invoice.getId())
                .totalAmount(invoice.getTotalAmount())
                .paymentMethod(invoice.getPaymentMethod())
                .cashierId(cashierId)
                .cashierName(cashierName)
                .createdAt(invoice.getCreatedAt())
                .items(
                        invoice.getItems() == null
                                ? java.util.List.of()
                                : invoice.getItems().stream()
                                .map(this::mapToItemResponse)
                                .collect(Collectors.toList())
                )
                .build();
    }

    private InvoiceItemResponse mapToItemResponse(InvoiceItem item) {
        return InvoiceItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                .productName(item.getProduct() != null ? item.getProduct().getName() : null)
                .sku(item.getProduct() != null ? item.getProduct().getSku() : null)
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subTotal(item.getPrice() * item.getQuantity())
                .build();
    }

    private InvoiceListItemResponse mapToListItemResponse(Invoice invoice) {
        String cashierName = null;
        if (invoice.getCashier() != null) {
            cashierName = invoice.getCashier().getFullName();
        }

        return InvoiceListItemResponse.builder()
                .id(invoice.getId())
                .totalAmount(invoice.getTotalAmount())
                .paymentMethod(invoice.getPaymentMethod())
                .cashierName(cashierName)
                .createdAt(invoice.getCreatedAt())
                .build();
    }
}
