package com.internal.agro.service.implementations;

import com.internal.agro.dto.CategoryProductsDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.*;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.factory.ProductFactory;
import com.internal.agro.mapper.ProductLogisticsMapper;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.repository.*;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.ProductListDto;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ProductService;
import com.internal.agro.util.SecurityUtils;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final MinioService minioService;
    private final ProductMapper productMapper;
    private final ProductFactory productFactory;
    private final SecurityUtils securityUtils;
    private final CategoryRepository categoryRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final ProductAttributeRepository productAttributeRepository;
    private final ProductLogisticsMapper productLogisticsMapper;
    private final ProductLogisticsRepository productLogisticsRepository;
    private final com.internal.agro.service.CampaignService campaignService;
    private final ProductTypeRepository productTypeRepository;
    private final ListingTypeRepository listingTypeRepository;

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        return productRepository.findAllByFarmer(farmerProfile, pageable)
                .map(product -> {
                    campaignService.recalculateProductFinalPrice(product);
                    return productMapper.toResponse(product);
                });
    }

    public Product getProductBySlug(String slug) {
        Product product = productRepository.getProductBySlug(slug);
        if (product != null) {
            campaignService.recalculateProductFinalPrice(product);
        }
        return product;
    }

    public Product getProductById(Long id) {
        Product product = productRepository.getProductById(id);
        if (product != null) {
            campaignService.recalculateProductFinalPrice(product);
        }
        return product;
    }

    public Page<ProductListDto> getPublishedProducts(
            int pageNumber,
            int pageSize,
            Double minPrice,
            Double maxPrice,
            List<Long> categoryIds,
            Double minRating,
            String sortBy,
            String sortOrder,
            String search,
            List<Long> farmerIds
    ) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, getSort(sortBy, sortOrder));

        Specification<Product> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), ProductStatus.PUBLISHED),
                cb.greaterThanOrEqualTo(root.get("stockQuantity"), 0)
        );

        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("finalPrice"), minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("finalPrice"), maxPrice));
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            spec = spec.and((root, query, cb) -> {
                // Use a subquery to avoid join-induced duplicates and subsequent SELECT DISTINCT on JSON columns
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<Product> subRoot = subquery.from(Product.class);
                subquery.select(subRoot.get("id"))
                        .where(
                            cb.equal(subRoot.get("id"), root.get("id")),
                            subRoot.join("categories").get("id").in(categoryIds)
                        );
                return cb.exists(subquery);
            });
        }
        if (minRating != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("averageRating"), minRating));
        }
        if (farmerIds != null && !farmerIds.isEmpty()) {
            spec = spec.and((root, query, cb) -> root.get("farmer").get("id").in(farmerIds));
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
        }

        Page<Product> products = productRepository.findAll(spec, pageable);
        products.forEach(campaignService::recalculateProductFinalPrice);
        return products.map(productMapper::toProductListDto);
    }


    private Sort getSort(String sortBy, String sortOrder) {
        Sort.Direction direction = sortOrder.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        return switch (sortBy) {
            case "price" -> Sort.by(direction, "price");
            case "rating" -> Sort.by(direction, "averageRating");
            case "orders" -> Sort.by(direction, "ordersCount");
            default -> Sort.by(direction, "createdAt");
        };
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> files) {

        if (request.getMinOrderQuantity() != null
                && request.getMinOrderQuantity() > request.getStockQuantity()) {
            throw new BusinessException("Минимальное количество не может превышать остаток на складе");
        }

        if (request.getPrice() <= 0) {
            throw new BusinessException("Цена должна быть больше 0");
        }

        if (files == null || files.isEmpty()) {
            throw new BusinessException("Нужно загрузить хотя бы одну фотографию");
        }

        String userId = securityUtils.getCurrentUserId();

        FarmerProfile farmer = farmerProfileRepository.getByUserId(userId);

        // Создаем продукт из запроса
        Product product = productFactory.fromRequest(request, farmer);

        // Загружаем изображения
        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            String url = minioService.uploadFile(file, "products");

            ProductImage image = ProductImage.builder()
                    .filename(file.getOriginalFilename())
                    .url(url)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .isPrimary(i == 0)
                    .product(product)
                    .build();

            product.getImages().add(image);
        }

        final Product savedProduct = productRepository.save(product);

        if (request.getAttributeRequests() != null && !request.getAttributeRequests().isEmpty()) {
            List<ProductAttribute> attributes = request.getAttributeRequests().stream()
                    .map(attr -> ProductAttribute.builder()
                            .product(savedProduct)
                            .attributeDefinition(AttributeDefinition.builder()
                                    .id(attr.getAttributeDefinitionId())
                                    .build())
                            .value(attr.getValue())
                            .build())
                    .toList();

            productAttributeRepository.saveAll(attributes);
        }

        if (request.getLogistics() != null) {
            ProductLogistics logistics = productLogisticsMapper.toEntity(request.getLogistics());
            logistics.setProduct(product);
            productLogisticsRepository.save(logistics);
        }

        ProductResponse response = productMapper.toResponse(product);

        if (request.getLogistics() != null) {
            ProductLogistics savedLogistics = productLogisticsRepository.findByProduct(product);
            if (savedLogistics != null) {
                response.setLogistics(productLogisticsMapper.toResponse(savedLogistics));
            }
        }

        return response;
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request, List<MultipartFile> files) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Продукт не найден"));

        if (!product.getFarmer().getId().equals(farmerProfile.getId())) {
            throw new SecurityException("Вы не можете изменять чужую акцию");
        }

        if (request.getMinOrderQuantity() != null && request.getStockQuantity() != null
                && request.getMinOrderQuantity() > request.getStockQuantity()) {
            throw new BusinessException("Минимальное количество не может превышать остаток на складе");
        }

        if (request.getPrice() != null && request.getPrice() <= 0) {
            throw new BusinessException("Цена должна быть больше 0");
        }

        productMapper.updateProductFromDto(request, product);

        if (request.getCategoryIds() != null) {
            List<Category> categories = categoryRepository.findAllById(request.getCategoryIds());
            if (categories.size() != request.getCategoryIds().size()) {
                throw new BusinessException("Некоторые категории не найдены");
            }
            product.setCategories(categories);
        }

        if (request.getProductTypeId() != null) {
            product.setProductType(productTypeRepository.findById(request.getProductTypeId())
                    .orElseThrow(() -> new BusinessException("Тип продукта не найден")));
        }

        if (request.getListingTypeId() != null) {
            product.setListingType(listingTypeRepository.findById(request.getListingTypeId())
                    .orElseThrow(() -> new BusinessException("Тип листинга не найден")));
        }

        if (request.getExistingImageIds() != null) {
            product.getImages().removeIf(img -> !request.getExistingImageIds().contains(img.getId()));
        } else if (files != null && !files.isEmpty()) {
            product.getImages().clear();
        }

        if (files != null && !files.isEmpty()) {
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                String url = minioService.uploadFile(file, "products");

                ProductImage image = ProductImage.builder()
                        .filename(file.getOriginalFilename())
                        .url(url)
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .isPrimary(product.getImages().isEmpty() && i == 0) // Only if nothing else is primary
                        .product(product)
                        .build();

                product.getImages().add(image);
            }
        }
        
        // Ensure exactly one primary image if images remain
        if (!product.getImages().isEmpty()) {
            boolean hasPrimary = product.getImages().stream().anyMatch(ProductImage::getIsPrimary);
            if (!hasPrimary) {
                product.getImages().get(0).setIsPrimary(true);
            }
        }
        
        if (request.getLogistics() != null) {
            ProductLogistics existingLogistics = productLogisticsRepository.findByProduct(product);
            if (existingLogistics == null) {
                existingLogistics = new ProductLogistics();
                existingLogistics.setProduct(product);
            }
            
            ProductLogistics updatedLogistics = productLogisticsMapper.toEntity(request.getLogistics());
            existingLogistics.setIsPerishable(updatedLogistics.getIsPerishable());
            existingLogistics.setShelfLife(updatedLogistics.getShelfLife());
            existingLogistics.setStorageTemperature(updatedLogistics.getStorageTemperature());
            existingLogistics.setDeliveryTypes(updatedLogistics.getDeliveryTypes());
            existingLogistics.setWeightKg(updatedLogistics.getWeightKg());
            existingLogistics.setVolumeM3(updatedLogistics.getVolumeM3());
            existingLogistics.setRequiresRefrigeration(updatedLogistics.getRequiresRefrigeration());
            
            productLogisticsRepository.save(existingLogistics);
        }

        Product updated = productRepository.save(product);
        return productMapper.toResponse(updated);
    }

    @Override
    public Page<ProductListDto> searchProducts(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return Page.empty(pageable);
        }

        List<Product> products = productRepository.searchByName(query, pageable);
        products.forEach(campaignService::recalculateProductFinalPrice);
        List<ProductListDto> responses = products.stream()
                .map(productMapper::toProductListDto)
                .toList();

        return new PageImpl<>(responses, pageable, responses.size());
    }

    @Override
    public List<ProductListDto> searchFarmerProducts(String query) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        if (query == null || query.trim().isEmpty()) {
            return null;
        }

        List<Product> products = productRepository.searchByName(query, farmerProfile);
        products.forEach(campaignService::recalculateProductFinalPrice);
        List<ProductListDto> responses = products.stream()
                .map(productMapper::toProductListDto)
                .toList();

        return responses;
    }

    @Override
    @Transactional
    public void deleteProductById(Long id) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Продукт не найден"));

        if (!product.getFarmer().getId().equals(farmerProfile.getId())) {
            throw new SecurityException("Вы не можете изменять чужую акцию");
        }

        product.setStatus(ProductStatus.ARCHIVED);
        productRepository.save(product);
    }

    @Override
    public void restoreProduct(Long id, Integer quantity) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        if (!product.getFarmer().getId().equals(farmerProfile.getId())) {
            throw new SecurityException("Вы не можете изменять чужую акцию");
        }

        if (product.getStatus() == ProductStatus.ARCHIVED) {
            if (quantity != null && quantity > 0) {
                product.setStockQuantity(quantity);
            }
            
            product.setStatus(ProductStatus.PUBLISHED);
            productRepository.save(product);
        }
    }

    public List<CategoryProductsDto> getTopCategoriesWithProducts() {

        List<Long> topCategoryIds = productRepository.findTopCategoryIds(PageRequest.of(0, 5));

        List<Category> categories = categoryRepository.findAllById(topCategoryIds);

        return categories.stream()
                .map(cat -> {
                    List<Product> products =
                            productRepository.findTopProductsByCategory(cat.getId(), PageRequest.of(0, 8));
                    products.forEach(campaignService::recalculateProductFinalPrice);

                    return CategoryProductsDto.builder()
                            .categoryId(cat.getId())
                            .categoryName(cat.getName())
                            .products(productMapper.toProductListDtoList(products))
                            .build();
                })
                .toList();
    }
}
