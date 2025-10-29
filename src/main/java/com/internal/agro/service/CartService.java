package com.internal.agro.service;

import com.internal.agro.request.AddToCartRequest;
import com.internal.agro.request.UpdateCartItemRequest;
import com.internal.agro.response.CartResponse;

public interface CartService {
    CartResponse addToCart(AddToCartRequest request);
    CartResponse getMyCart();
    CartResponse updateQuantity(UpdateCartItemRequest request);
    CartResponse removeItem(Long productId);
    CartResponse clearCart();
    boolean isInCart(Long productId);
    int getCartItemCount();
}
