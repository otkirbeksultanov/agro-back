package com.internal.agro.service.implementations;

import com.internal.agro.dto.CustomerRatingDto;
import com.internal.agro.dto.ProductRatingDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductRating;
import com.internal.agro.entity.product.ProductRatingImage;
import com.internal.agro.mapper.ProductRatingMapper;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.ProductRatingRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.CreateProductRatingRequest;
import com.internal.agro.service.ProductRatingService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import com.internal.agro.service.NotificationService;

@Service
@RequiredArgsConstructor
public class ProductRatingServiceImpl implements ProductRatingService {

    private final ProductRatingRepository productRatingRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;
    private final CustomerProfileRepository customerProfileRepository;
    private final MinioService minioService;
    private final ProductRatingMapper productRatingMapper;
    private final NotificationService notificationService;

    public Page<ProductRatingDto> getProductRatings(Long productId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductRating> ratingsPage = productRatingRepository.findByProduct_Id(productId, pageable);

        return ratingsPage.map(productRatingMapper::toDto);
    }

    public Integer getProductRatingsCount(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Продукт не найден"));
        return productRatingRepository.countByProduct(product);
    }

    @Transactional
    public ProductRatingDto createRating(CreateProductRatingRequest request, List<MultipartFile> files) {

        String userId = securityUtils.getCurrentUserId();

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Продукт не найден"));

        CustomerProfile customer = customerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        ProductRating productRating = new ProductRating();
        productRating.setRating(request.getRating());
        productRating.setComment(request.getComment());
        productRating.setProduct(product);
        productRating.setCustomer(customer);

        productRatingRepository.save(productRating);

        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String imageUrl = minioService.uploadFile(file, "reviews");

                ProductRatingImage image = new ProductRatingImage();
                image.setImageUrl(imageUrl);
                image.setRating(productRating);

                productRating.getImages().add(image);
            }
        }

        productRatingRepository.save(productRating);

        // Send notification to farmer
        notificationService.sendNewReviewNotification(product.getFarmer(), product, request.getRating(), request.getComment());

        return productRatingMapper.toDto(productRating);
    }

    public Page<CustomerRatingDto> getCustomerRatings(int page, int size) {
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductRating> ratingsPage = productRatingRepository.getProductRatingByCustomer(customerProfile, pageable);

        return ratingsPage.map(productRatingMapper::toCustomerDto);
    }

    @Override
    public boolean hasRated(Long productId) {
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();
        return productRatingRepository.existsByProductIdAndCustomerId(productId, customerProfile.getId());
    }

}
