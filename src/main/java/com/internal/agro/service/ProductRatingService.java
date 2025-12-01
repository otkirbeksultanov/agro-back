package com.internal.agro.service;

import com.internal.agro.dto.CustomerRatingDto;
import com.internal.agro.dto.ProductRatingDto;
import com.internal.agro.entity.product.ProductRating;
import com.internal.agro.request.CreateProductRatingRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductRatingService {
    Page<ProductRatingDto> getProductRatings(Long productId, int page, int size);
    ProductRatingDto createRating(CreateProductRatingRequest createProductRatingRequest, List<MultipartFile> files);
    Page<CustomerRatingDto> getCustomerRatings(int page, int size);
    boolean hasRated(Long productId);
    Integer getProductRatingsCount(Long productId);
}
