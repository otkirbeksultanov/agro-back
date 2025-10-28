package com.internal.agro.service;

import com.internal.agro.entity.product.Product;

import java.util.List;

public interface FavoriteService {

    boolean toggleFavorite(Long productId);
    List<Product> getFavorites();
    long getLikesCount(Long productId);
}
