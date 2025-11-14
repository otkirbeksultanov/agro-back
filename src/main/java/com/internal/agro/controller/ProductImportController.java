package com.internal.agro.controller;

import com.internal.agro.entity.product.Product;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ExcelImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products/import")
@RequiredArgsConstructor
@Tag(name = "Импорт продуктов из Excel", description = "Импорт товаров из Excel")
public class ProductImportController {

    private final ExcelImportService excelImportService;
    private final ProductMapper productMapper;

    @PreAuthorize("hasRole('FARMER')")
    @PostMapping("/excel")
    @Operation(
            summary = "Импорт товаров из Excel",
            description = "Загружает Excel-файл и создает новые товары на его основе",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Excel файл с товарами (XLSX)",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "string", format = "binary")
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Товары успешно импортированы",
                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponse.class)))),
                    @ApiResponse(responseCode = "400", description = "Ошибка в Excel файле или валидации"),
                    @ApiResponse(responseCode = "401", description = "Неавторизован"),
                    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
            }
    )
    public ResponseEntity<List<ProductResponse>> importFromExcel(@RequestParam("file") MultipartFile file) {
        List<Product> products = excelImportService.importFromExcel(file);
        List<ProductResponse> responses = products.stream()
                .map(productMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }
}
