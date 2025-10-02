package com.internal.agro.service;

import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {

    Page<ProductResponse> getAllProducts(Pageable pageable);

    ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> files);

    ProductResponse updateProduct(Long id, UpdateProductRequest request, List<MultipartFile> files);
}
