package com.internal.agro.controller;

import com.internal.agro.dto.CustomerRatingDto;
import com.internal.agro.dto.ProductRatingDto;
import com.internal.agro.entity.product.ProductRating;
import com.internal.agro.mapper.ProductRatingMapper;
import com.internal.agro.request.CreateProductRatingRequest;
import com.internal.agro.service.ProductRatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rating")
@RequiredArgsConstructor
public class ProductRatingController {

    private final ProductRatingService productRatingService;

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    public ResponseEntity<Page<ProductRatingDto>> getProductRatings(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ProductRatingDto> ratings = productRatingService.getProductRatings(id, page, size);
        return ResponseEntity.ok(ratings);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{id}/count")
    public ResponseEntity<Integer> getProductRatingsCount(@PathVariable Long id) {
        int count = productRatingService.getProductRatingsCount(id);
        return ResponseEntity.ok(count);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ProductRatingDto> createProductRating(
            @RequestPart("createProductRatingRequest") CreateProductRatingRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {
        ProductRatingDto saved = productRatingService.createRating(request, files);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<CustomerRatingDto>> getCustomerRatings(@RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "10") int size) {
        Page<CustomerRatingDto> ratings = productRatingService.getCustomerRatings(page, size);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/has-rated/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Boolean> hasRated(@PathVariable Long productId) {
        boolean rated = productRatingService.hasRated(productId);
        return ResponseEntity.ok(rated);
    }
}
