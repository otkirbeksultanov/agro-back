package com.internal.agro.controller;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.mapper.ProductMapper;
import com.internal.agro.repository.FavoriteRepository;
import com.internal.agro.response.ProductListDto;
import com.internal.agro.service.FavoriteService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final ProductMapper productMapper;
    private final SecurityUtils securityUtils;
    private final FavoriteRepository favoriteRepository;

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/toggle/{productId}")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long productId) {
        boolean isFavorite = favoriteService.toggleFavorite(productId);

        Map<String, Object> response = new HashMap<>();
        response.put("isFavorite", isFavorite);
        response.put("message", "Избранное обновлено");

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getFavoriteCount() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        long count = favoriteRepository.countByCustomer(customer);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public ResponseEntity<List<ProductListDto>> getFavorites() {
        return ResponseEntity.ok(productMapper.toProductListDtoList(favoriteService.getFavorites()));
    }

    @GetMapping("/count/{productId}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> getLikesCount(@PathVariable Long productId) {
        return ResponseEntity.ok(favoriteService.getLikesCount(productId));
    }
}

