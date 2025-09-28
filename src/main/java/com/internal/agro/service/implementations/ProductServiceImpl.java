package com.internal.agro.service.implementations;

import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.repository.CategoryRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final MinioService minioService;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> files) {
        Product product = productMapper.toEntity(request);

        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            List<Category> categories = categoryRepository.findAllById(request.getCategoryIds());
            product.setCategories(categories);
        }

        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String url = minioService.uploadFile(file, "products");

                ProductImage image = ProductImage.builder()
                        .filename(file.getOriginalFilename())
                        .url(url)
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .isPrimary(false)
                        .product(product)
                        .build();

                product.getImages().add(image);
            }
        }

        product = productRepository.save(product);

        return productMapper.toResponse(product);
    }
}
