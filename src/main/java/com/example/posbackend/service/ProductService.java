// FILE: src/main/java/com/example/posbackend/service/ProductService.java
package com.example.posbackend.service;

import com.example.posbackend.dto.product.ProductCreateRequest;
import com.example.posbackend.dto.product.ProductImportResponse;
import com.example.posbackend.dto.product.ProductResponse;
import com.example.posbackend.dto.product.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface ProductService {

    Page<ProductResponse> getAllProducts(int page, int size, String keyword);

    // POS chỉ lấy active=true
    Page<ProductResponse> getActiveProducts(int page, int size, String keyword);

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(ProductCreateRequest request);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);

    ProductResponse deactivateProduct(Long id);

    ProductResponse activateProduct(Long id);

    void deleteProduct(Long id);

    // ✅ Upload ảnh cho sản phẩm
    ProductResponse uploadProductImage(Long productId, MultipartFile file);

    // ✅ Import sản phẩm từ Excel
    ProductImportResponse importProductsFromExcel(MultipartFile file);

    // ✅ Download template Excel
    byte[] generateExcelTemplate();
}
