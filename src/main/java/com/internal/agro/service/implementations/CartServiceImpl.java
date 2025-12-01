package com.internal.agro.service.implementations;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.mapper.CartMapper;
import com.internal.agro.repository.CartItemRepository;
import com.internal.agro.repository.CartRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.AddToCartRequest;
import com.internal.agro.request.UpdateCartItemRequest;
import com.internal.agro.response.CartResponse;
import com.internal.agro.service.CampaignService;
import com.internal.agro.service.CartService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CampaignService campaignService;
    private final SecurityUtils securityUtils;
    private final CartMapper cartMapper;

    @Override
    public CartResponse addToCart(AddToCartRequest request) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .customer(customer)
                            .status(CartStatus.ACTIVE)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        Double discount = campaignService.getActiveDiscountForProduct(product);
        Double effectivePrice = discount > 0
                ? product.getPrice() * (1 - discount / 100)
                : product.getPrice();

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product).orElse(null);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .priceAtAddition(Math.round(effectivePrice * 100.0) / 100.0)
                    .build();
            cart.getItems().add(cartItem);
        }

        cartItemRepository.save(cartItem);
        cartRepository.save(cart);

        return cartMapper.toCartResponse(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getMyCart() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElse(null);

        if (cart == null) return null;

        boolean hasOutOfStock = false;

        for (CartItem item : cart.getItems()) {
            int available = item.getProduct().getStockQuantity();
            if (available == 0) {
                item.setQuantity(0);
                hasOutOfStock = true;
            } else if (item.getQuantity() > available) {
                hasOutOfStock = true;
                item.setQuantity(available);
            }
        }

        CartResponse response = cartMapper.toCartResponse(cart);
        response.setHasOutOfStock(hasOutOfStock);

        return response;
    }

    @Override
    public CartResponse updateQuantity(UpdateCartItemRequest request) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Активная корзина не найдена"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Товар отсутствует в корзине"));

        if (request.getQuantity() <= 0) {
            cartItemRepository.delete(cartItem);
        } else {
            cartItem.setQuantity(request.getQuantity());
            cartItemRepository.save(cartItem);
        }

        return cartMapper.toCartResponse(cart);
    }

    @Override
    public CartResponse removeItem(Long productId) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Активная корзина не найдена"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Товар отсутствует в корзине"));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        return cartMapper.toCartResponse(cart);
    }

    @Override
    public CartResponse clearCart() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Активная корзина не найдена"));

        cart.getItems().clear();
        cartItemRepository.deleteAllByCart(cart);

        return cartMapper.toCartResponse(cart);
    }

    @Override
    public boolean isInCart(Long productId) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return cartItemRepository.existsByCustomerAndProductId(customer, productId);
    }

    @Override
    public int getCartItemCount() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return cartItemRepository.countByCart_CustomerAndCart_Status(customer, CartStatus.ACTIVE);
    }
}
