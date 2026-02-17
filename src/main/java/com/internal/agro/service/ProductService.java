package com.internal.agro.service;

import com.internal.agro.dto.CategoryProductsDto;
import com.internal.agro.entity.product.Product;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.ProductListDto;
import com.internal.agro.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {

    Page<ProductResponse> getAllProducts(Pageable pageable);

    Product getProductBySlug(String slug);

    Product getProductById(Long id);

    ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> files);

    ProductResponse updateProduct(Long id, UpdateProductRequest request, List<MultipartFile> files);

    Page<ProductListDto> getPublishedProducts(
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
    );

    Page<ProductListDto> searchProducts(String query, Pageable pageable);
    List<ProductListDto> searchFarmerProducts(String query);

    void deleteProductById(Long id);

    void restoreProduct(Long id, Integer quantity);

    List<CategoryProductsDto> getTopCategoriesWithProducts();
}
