// FILE: src/main/java/com/example/posbackend/service/impl/ProductServiceImpl.java
package com.example.posbackend.service.impl;

import com.example.posbackend.dto.product.ProductCreateRequest;
import com.example.posbackend.dto.product.ProductImportError;
import com.example.posbackend.dto.product.ProductImportResponse;
import com.example.posbackend.dto.product.ProductResponse;
import com.example.posbackend.dto.product.ProductUpdateRequest;
import com.example.posbackend.entity.Category;
import com.example.posbackend.entity.Inventory;
import com.example.posbackend.entity.Product;
import com.example.posbackend.repository.CategoryRepository;
import com.example.posbackend.repository.InventoryRepository;
import com.example.posbackend.repository.ProductRepository;
import com.example.posbackend.service.FileStorageService;
import com.example.posbackend.service.ProductService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final FileStorageService fileStorageService;

    @Override
    public Page<ProductResponse> getAllProducts(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Product> productPage;
        if (keyword != null && !keyword.isBlank()) {
            productPage = productRepository.search(keyword.trim(), pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(this::mapToResponse);
    }

    @Override
    public Page<ProductResponse> getActiveProducts(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Product> productPage;
        if (keyword != null && !keyword.isBlank()) {
            productPage = productRepository.searchActive(keyword.trim(), pageable);
        } else {
            productPage = productRepository.findByActiveTrue(pageable);
        }

        return productPage.map(this::mapToResponse);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = findByIdOrThrow(id);
        return mapToResponse(product);
    }

    @Override
    public ProductResponse createProduct(ProductCreateRequest request) {
        String sku = request.getSku().trim();

        productRepository.findBySku(sku).ifPresent(p -> {
            throw new IllegalArgumentException("SKU đã tồn tại: " + sku);
        });

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy category id = " + request.getCategoryId()));
        }

        Product product = Product.builder()
                .name(request.getName().trim())
                .sku(sku)
                .price(request.getPrice())
                .description(request.getDescription())
                .costPrice(request.getCostPrice())
                .active(request.getActive() == null ? true : request.getActive())
                .imageUrl(request.getImageUrl())
                .category(category)
                .discountActive(false)
                .discountPercent(0)
                .discountNote(null)
                .build();

        Product saved = productRepository.save(product);

        // tạo inventory mặc định nếu chưa có
        inventoryRepository.findByProduct(saved).orElseGet(() -> {
            Inventory inv = Inventory.builder()
                    .product(saved)
                    .quantity(0)
                    .warehouse("Kho chính")
                    .build();
            return inventoryRepository.save(inv);
        });

        return mapToResponse(saved);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        Product product = findByIdOrThrow(id);

        // update sku (optional)
        if (request.getSku() != null && !request.getSku().isBlank()) {
            String newSku = request.getSku().trim();
            if (!newSku.equals(product.getSku())) {
                productRepository.findBySku(newSku).ifPresent(p -> {
                    throw new IllegalArgumentException("SKU đã tồn tại: " + newSku);
                });
                product.setSku(newSku);
            }
        }

        product.setName(request.getName().trim());

        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getCostPrice() != null) product.setCostPrice(request.getCostPrice());
        if (request.getActive() != null) product.setActive(request.getActive());
        if (request.getImageUrl() != null) product.setImageUrl(request.getImageUrl());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy category id = " + request.getCategoryId()));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    @Override
    public ProductResponse deactivateProduct(Long id) {
        Product product = findByIdOrThrow(id);
        product.setActive(false);
        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    @Override
    public ProductResponse activateProduct(Long id) {
        Product product = findByIdOrThrow(id);
        product.setActive(true);
        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    /**
     * Xoá sản phẩm:
     *  - Xoá Inventory liên quan (nếu có)
     *  - Sau đó xoá Product
     *  => Cho phép xoá cả sản phẩm vừa tạo, không còn lỗi 409 nữa.
     */
    @Override
    public void deleteProduct(Long id) {
        Product product = findByIdOrThrow(id);

        // 1. Xoá bản ghi tồn kho liên quan (nếu có)
        inventoryRepository.findByProduct(product)
                .ifPresent(inventoryRepository::delete);

        // 2. Nếu sau này có bảng khác FK tới product (invoiceItem, stockHistory...)
        //    thì cũng xoá ở đây trước khi xoá product.

        // 3. Xoá sản phẩm
        productRepository.delete(product);
        // productRepository.flush(); // tuỳ chọn
    }

    // =========================
    // ✅ Upload ảnh sản phẩm
    // =========================
    @Override
    public ProductResponse uploadProductImage(Long productId, MultipartFile file) {
        Product product = findByIdOrThrow(productId);

        String url = fileStorageService.storeProductImage(productId, file);
        product.setImageUrl(url);

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    // =========================
    // ✅ Import Excel
    // =========================
    // Template cột (row 1 là header):
    // name | sku | price | description | costPrice | active | categoryId | imageUrl
    @Override
    public ProductImportResponse importProductsFromExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File Excel không được để trống");
        }

        ProductImportResponse resp = ProductImportResponse.builder().build();
        List<ProductImportError> errors = new ArrayList<>();
        int success = 0;

        // chống trùng SKU trong cùng file
        Set<String> skuInFile = new HashSet<>();

        try (InputStream is = file.getInputStream();
             Workbook wb = WorkbookFactory.create(is)) {

            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("File Excel không có sheet nào");
            }

            // bắt đầu từ dòng 2 (index 1) vì dòng 1 là header (index 0)
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                int displayRow = r + 1; // số dòng theo Excel

                try {
                    String name = getString(row, 0);
                    String sku = getString(row, 1);
                    Double price = getDouble(row, 2);

                    String description = getStringNullable(row, 3);
                    Double costPrice = getDoubleNullable(row, 4);
                    Boolean active = getBooleanNullable(row, 5);
                    Long categoryId = getLongNullable(row, 6);
                    String imageUrl = getStringNullable(row, 7);

                    if (name == null || name.isBlank()) {
                        throw new IllegalArgumentException("Thiếu name");
                    }
                    if (sku == null || sku.isBlank()) {
                        throw new IllegalArgumentException("Thiếu sku");
                    }
                    if (price == null) {
                        throw new IllegalArgumentException("Thiếu price");
                    }
                    if (price < 0) {
                        throw new IllegalArgumentException("price phải >= 0");
                    }

                    sku = sku.trim();

                    if (skuInFile.contains(sku.toLowerCase())) {
                        throw new IllegalArgumentException("SKU bị trùng trong file: " + sku);
                    }
                    skuInFile.add(sku.toLowerCase());

                    if (productRepository.findBySku(sku).isPresent()) {
                        throw new IllegalArgumentException("SKU đã tồn tại trong DB: " + sku);
                    }

                    Category category = null;
                    if (categoryId != null) {
                        category = categoryRepository.findById(categoryId)
                                .orElseThrow(() -> new IllegalArgumentException("Category không tồn tại: " + categoryId));
                    }

                    Product p = Product.builder()
                            .name(name.trim())
                            .sku(sku)
                            .price(price)
                            .description(description)
                            .costPrice(costPrice)
                            .active(active == null ? true : active)
                            .imageUrl(imageUrl)
                            .category(category)
                            .discountActive(false)
                            .discountPercent(0)
                            .discountNote(null)
                            .build();

                    Product saved = productRepository.save(p);

                    inventoryRepository.findByProduct(saved).orElseGet(() -> {
                        Inventory inv = Inventory.builder()
                                .product(saved)
                                .quantity(0)
                                .warehouse("Kho chính")
                                .build();
                        return inventoryRepository.save(inv);
                    });

                    success++;

                } catch (Exception rowEx) {
                    errors.add(ProductImportError.builder()
                            .row(displayRow)
                            .message(rowEx.getMessage())
                            .build());
                }
            }

        } catch (Exception e) {
            // lỗi file-level
            throw new IllegalStateException("Không thể đọc file Excel: " + e.getMessage(), e);
        }

        resp.setSuccessCount(success);
        resp.setFailCount(errors.size());
        resp.setErrors(errors);
        return resp;
    }

    // =========================
    // ✅ Excel Template
    // =========================
    @Override
    public byte[] generateExcelTemplate() {
        try (Workbook wb = new XSSFWorkbook();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            Sheet sheet = wb.createSheet("products");

            Row header = sheet.createRow(0);
            String[] cols = new String[]{
                    "name", "sku", "price", "description", "costPrice", "active", "categoryId", "imageUrl"
            };
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
            }

            // example row
            Row ex = sheet.createRow(1);
            ex.createCell(0).setCellValue("Coca 330ml");
            ex.createCell(1).setCellValue("COCA330");
            ex.createCell(2).setCellValue(10000);
            ex.createCell(3).setCellValue("Nước ngọt");
            ex.createCell(4).setCellValue(7000);
            ex.createCell(5).setCellValue(true);
            ex.createCell(6).setCellValue(""); // categoryId (optional)
            ex.createCell(7).setCellValue(""); // imageUrl (optional)

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Không tạo được template Excel: " + e.getMessage(), e);
        }
    }

    // =========================
    // Helpers
    // =========================
    private Product findByIdOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với id = " + id));
    }

    private ProductResponse mapToResponse(Product product) {
        Long categoryId = null;
        String categoryName = null;
        if (product.getCategory() != null) {
            categoryId = product.getCategory().getId();
            categoryName = product.getCategory().getName();
        }

        int qty = inventoryRepository.findByProduct(product)
                .map(Inventory::getQuantity)
                .orElse(0);

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .description(product.getDescription())
                .costPrice(product.getCostPrice())
                .active(product.getActive())
                .categoryId(categoryId)
                .categoryName(categoryName)
                .quantity(qty)
                .discountPercent(product.getDiscountPercent())
                .discountActive(product.getDiscountActive())
                .discountNote(product.getDiscountNote())
                .finalPrice(product.getFinalPrice())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private String getString(Row row, int idx) {
        Cell cell = row.getCell(idx);
        if (cell == null) return null;
        cell.setCellType(CellType.STRING);
        String v = cell.getStringCellValue();
        return v == null ? null : v.trim();
    }

    private String getStringNullable(Row row, int idx) {
        String v = getString(row, idx);
        return (v == null || v.isBlank()) ? null : v;
    }

    private Double getDouble(Row row, int idx) {
        Cell cell = row.getCell(idx);
        if (cell == null) return null;

        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) {
            String s = cell.getStringCellValue();
            if (s == null || s.isBlank()) return null;
            return Double.parseDouble(s.trim());
        }
        return null;
    }

    private Double getDoubleNullable(Row row, int idx) {
        return getDouble(row, idx);
    }

    private Long getLongNullable(Row row, int idx) {
        Double d = getDouble(row, idx);
        if (d == null) return null;
        return d.longValue();
    }

    private Boolean getBooleanNullable(Row row, int idx) {
        Cell cell = row.getCell(idx);
        if (cell == null) return null;

        if (cell.getCellType() == CellType.BOOLEAN) return cell.getBooleanCellValue();
        if (cell.getCellType() == CellType.STRING) {
            String s = cell.getStringCellValue();
            if (s == null || s.isBlank()) return null;
            s = s.trim().toLowerCase();
            if (s.equals("true") || s.equals("1") || s.equals("yes")) return true;
            if (s.equals("false") || s.equals("0") || s.equals("no")) return false;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue() != 0;
        }
        return null;
    }
}
