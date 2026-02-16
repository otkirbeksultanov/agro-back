package com.internal.agro.factory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.internal.agro.dto.ExcelProductRow;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.repository.CategoryRepository;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductFactory {

    private final CategoryRepository categoryRepository;
    private final com.internal.agro.repository.ProductTypeRepository productTypeRepository;
    private final com.internal.agro.repository.ListingTypeRepository listingTypeRepository;
    private final SlugUtil slugUtil;

    public Product fromRequest(CreateProductRequest request, FarmerProfile farmer) {
        String baseTitle = (request.getTitle() != null && !request.getTitle().trim().isEmpty())
                ? request.getTitle()
                : UUID.randomUUID().toString();

        String additionalInfoJson = "{}";
        try {
            if (request.getAdditionalInfo() != null && !request.getAdditionalInfo().isEmpty()) {
                Map<String, String> infoMap = request.getAdditionalInfo().stream()
                        .filter(entry -> entry.get("key") != null && !entry.get("key").isEmpty())
                        .collect(Collectors.toMap(
                                entry -> entry.get("key"),
                                entry -> entry.get("value"),
                                (a, b) -> b));
                additionalInfoJson = new ObjectMapper().writeValueAsString(infoMap);
            }
        } catch (Exception e) {
            additionalInfoJson = "{}";
        }

        Product product = Product.builder()
                .title(request.getTitle())
                .shortDescription(request.getShortDescription())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .availableFrom(request.getAvailableFrom())
                .minOrderQuantity(request.getMinOrderQuantity() != null ? request.getMinOrderQuantity() : 1)
                .unit(request.getUnit())
                .farmer(farmer)
                .isActive(true)
                .sku(request.getSku())
                .barcode(request.getBarcode())
                .status(request.getStatus())
                .isPerishable(
                        request.getLogistics() != null && Boolean.TRUE.equals(request.getLogistics().getIsPerishable()))
                .viewsCount(0)
                .ordersCount(0)
                .slug(slugUtil.toUniqueSlug(baseTitle))
                .additionalInfo(additionalInfoJson)
                .images(new ArrayList<>())
                .build();

        if (request.getProductTypeId() != null) {
            product.setProductType(productTypeRepository.findById(request.getProductTypeId())
                    .orElseThrow(() -> new BusinessException("Тип продукта не найден: " + request.getProductTypeId())));
        }

        if (request.getListingTypeId() != null) {
            product.setListingType(listingTypeRepository.findById(request.getListingTypeId())
                    .orElseThrow(() -> new BusinessException("Тип листинга не найден: " + request.getListingTypeId())));
        }

        List<Category> categories = categoryRepository.findAllById(request.getCategoryIds());
        if (categories.size() != request.getCategoryIds().size()) {
            throw new BusinessException("Некоторые категории не найдены");
        }
        product.setCategories(categories);

        return product;
    }

    public Product fromExcelRow(ExcelProductRow row, FarmerProfile farmer) {
        String baseTitle = (row.getTitle() != null && !row.getTitle().trim().isEmpty())
                ? row.getTitle()
                : UUID.randomUUID().toString();

        Product product = Product.builder()
                .title(row.getTitle())
                .description(row.getDescription())
                .price(row.getPrice())
                .stockQuantity(row.getStockQuantity())
                .unit(row.getUnit())
                .farmer(farmer)
                .isActive(true)
                .sku(row.getSku())
                .barcode(row.getBarcode())
                .status(ProductStatus.DRAFT)
                .minOrderQuantity(row.getMinOrderQuantity() != null ? row.getMinOrderQuantity() : 1)
                .viewsCount(0)
                .ordersCount(0)
                .slug(slugUtil.toUniqueSlug(baseTitle))
                .additionalInfo("{}")
                .build();

        if (row.getCategoryIds() != null && !row.getCategoryIds().isEmpty()) {
            List<Category> categories = categoryRepository.findAllById(row.getCategoryIds());
            product.setCategories(categories);
        }

        return product;
    }
}
