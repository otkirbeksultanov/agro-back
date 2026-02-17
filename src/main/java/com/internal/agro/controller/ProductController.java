package com.internal.agro.controller;

import com.internal.agro.dto.CategoryProductsDto;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.PageResponse;
import com.internal.agro.response.ProductDetailDto;
import com.internal.agro.response.ProductListDto;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ProductExportService;
import com.internal.agro.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import okhttp3.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Товары", description = "Управление товарами в маркетплейсе")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final ProductExportService exportService;

    @PreAuthorize("hasRole('FARMER')")
    @GetMapping
    @Operation(
            summary = "Получить все товары",
            description = "Возвращает список всех товаров с пагинацией",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список товаров",
                            content = @Content(schema = @Schema(implementation = PageResponse.class)))
            }
    )
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        Page<ProductResponse> page = productService.getAllProducts(pageable);
        return ResponseEntity.ok(page);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/slug/{slug}")
    public ProductDetailDto getProduct(@PathVariable String slug) {
        return productMapper.toDetailDto(productService.getProductBySlug(slug));
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/id/{id}")
    public ProductListDto getProductById(@PathVariable Long id) {
        return productMapper.toProductListDto(productService.getProductById(id));
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/published")
    public PageResponse<ProductListDto> getPublishedProducts(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<Long> categoryIds,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false, defaultValue = "newest") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Long> farmerIds
    ) {
        Page<ProductListDto> page = productService.getPublishedProducts(
                pageNumber, pageSize, minPrice, maxPrice, categoryIds, minRating, sortBy, sortOrder, search, farmerIds
        );

        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/top-by-categories")
    public ResponseEntity<List<CategoryProductsDto>> getTopCategoriesWithProducts() {
        List<CategoryProductsDto> result = productService.getTopCategoriesWithProducts();
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('FARMER')")
    @Operation(
            summary = "Создать новый товар",
            description = "Позволяет фермеру добавить новый товар с изображениями",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Товар успешно создан",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Некорректные данные"),
                    @ApiResponse(responseCode = "401", description = "Неавторизован"),
                    @ApiResponse(responseCode = "403", description = "Нет прав для создания товара")
            }
    )
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestPart("product") CreateProductRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {

        ProductResponse response = productService.createProduct(request, images);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FARMER')")
    @Operation(
            summary = "Обновить товар",
            description = "Позволяет фермеру обновить существующий товар с изображениями",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Товар успешно обновлён",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Некорректные данные"),
                    @ApiResponse(responseCode = "401", description = "Неавторизован"),
                    @ApiResponse(responseCode = "403", description = "Нет прав для обновления товара"),
                    @ApiResponse(responseCode = "404", description = "Товар не найден")
            }
    )
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestPart("product") UpdateProductRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {

        ProductResponse response = productService.updateProduct(id, request, images);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/search")
    @Operation(
            summary = "Поиск товаров по названию",
            description = "Возвращает список товаров по поисковому запросу (ограничено 20 результатами)"
    )
    public ResponseEntity<Page<ProductListDto>> searchProducts(
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<ProductListDto> page = productService.searchProducts(query, pageable);
        return ResponseEntity.ok(page);
    }

    @PreAuthorize("hasRole('FARMER')")
    @GetMapping("/search/farmer")
    @Operation(
            summary = "Поиск товаров по названию",
            description = "Возвращает список товаров по поисковому запросу (ограничено 20 результатами)"
    )
    public ResponseEntity<List<ProductListDto>> searchFarmerProducts(
            @RequestParam String query) {
        List<ProductListDto> page = productService.searchFarmerProducts(query);
        return ResponseEntity.ok(page);
    }

    @PreAuthorize("hasRole('FARMER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long id) {
        productService.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('FARMER')")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportProductsToExcel() throws IOException {
        ByteArrayInputStream in = exportService.exportProductsToExcel();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=products.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(in.readAllBytes());
    }

    @PreAuthorize("hasRole('FARMER')")
    @PatchMapping("/restore/{id}")
    public ResponseEntity<Void> restoreProduct(
            @PathVariable Long id,
            @RequestParam(required = false) Integer quantity
    ) {
        productService.restoreProduct(id, quantity);
        return ResponseEntity.ok().build();
    }
}
