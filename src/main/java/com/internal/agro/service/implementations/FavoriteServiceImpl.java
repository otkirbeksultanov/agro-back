package com.internal.agro.service.implementations;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Favorite;
import com.internal.agro.entity.product.Product;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FavoriteRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.service.FavoriteService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final CustomerProfileRepository customerRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;

    @Transactional
    @Override
    public boolean toggleFavorite(Long productId) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        boolean exists = favoriteRepository.existsByCustomerAndProduct(customer, product);

        if (exists) {
            favoriteRepository.deleteByCustomerAndProduct(customer, product);
            return false;
        } else {
            Favorite favorite = Favorite.builder()
                    .customer(customer)
                    .product(product)
                    .build();
            favoriteRepository.save(favorite);
            return true;
        }
    }

    @Override
    public List<Product> getFavorites() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return favoriteRepository.findByCustomer(customer)
                .stream()
                .map(Favorite::getProduct)
                .toList();
    }

    @Override
    public long getLikesCount(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return favoriteRepository.countByProduct(product);
    }
}

