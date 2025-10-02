package com.internal.agro.service.implementations;

import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.factory.ProductFactory;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.repository.CategoryRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ProductService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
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

        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        Product product = productFactory.fromRequest(request, farmer);

        if (!files.isEmpty()) {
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
        }

        product = productRepository.save(product);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request, List<MultipartFile> files) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Продукт не найден"));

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

        // Обновление изображений, если пришли новые
        if (files != null && !files.isEmpty()) {
            product.getImages().clear();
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
        }

        Product updated = productRepository.save(product);
        return productMapper.toResponse(updated);
    }
}
