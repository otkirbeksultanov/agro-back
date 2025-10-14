package com.internal.agro.controller;

import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.PageResponse;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Товары", description = "Управление товарами в маркетплейсе")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(
            summary = "Получить все товары",
            description = "Возвращает список всех товаров с пагинацией",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список товаров",
                            content = @Content(schema = @Schema(implementation = PageResponse.class)))
            }
    )
    public PageResponse<ProductResponse> getAllProducts(Pageable pageable) {
        Page<ProductResponse> page = productService.getAllProducts(pageable);
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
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
}
