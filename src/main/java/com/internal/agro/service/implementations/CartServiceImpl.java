package com.internal.agro.service.implementations;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.mapper.CartMapper;
import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.AddressRepository;
import com.internal.agro.repository.CartItemRepository;
import com.internal.agro.repository.CartRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.AddToCartRequest;
import com.internal.agro.request.UpdateCartItemRequest;
import com.internal.agro.response.CartItemResponse;
import com.internal.agro.response.CartResponse;
import com.internal.agro.service.CampaignService;
import com.internal.agro.service.CartService;
import com.internal.agro.util.DistanceUtils;
import com.internal.agro.util.FarmerSettingsFacade;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
    private final AddressRepository addressRepository;
    private final FarmerSettingsFacade farmerSettingsFacade;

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

        CartResponse response = cartMapper.toCartResponse(cart);
        response.setDeliveryPrice(calculateDeliveryPrice(cart, customer));
        populateResponsePrices(response);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getMyCart() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElse(null);

        if (cart == null)
            return null;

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
        response.setDeliveryPrice(calculateDeliveryPrice(cart, customer));
        populateResponsePrices(response);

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

        CartResponse response = cartMapper.toCartResponse(cart);
        response.setDeliveryPrice(calculateDeliveryPrice(cart, customer));
        populateResponsePrices(response);
        return response;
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

        CartResponse response = cartMapper.toCartResponse(cart);
        response.setDeliveryPrice(calculateDeliveryPrice(cart, customer));
        populateResponsePrices(response);
        return response;
    }

    private void populateResponsePrices(CartResponse response) {
        if (response == null || response.getItems() == null) return;
        
        double totalBasePrice = 0.0;
        double totalDiscount = 0.0;
        
        for (CartItemResponse item : response.getItems()) {
            totalBasePrice += (item.getBasePrice() != null ? item.getBasePrice() : item.getPriceAtAddition()) * item.getQuantity();
            if (item.getBasePrice() != null && item.getBasePrice() > item.getPriceAtAddition()) {
                totalDiscount += (item.getBasePrice() - item.getPriceAtAddition()) * item.getQuantity();
            }
        }
        
        response.setTotalBasePrice(Math.round(totalBasePrice * 100.0) / 100.0);
        response.setTotalDiscount(Math.round(totalDiscount * 100.0) / 100.0);
    }

    @Override
    public CartResponse clearCart() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Активная корзина не найдена"));

        cart.getItems().clear();
        cartItemRepository.deleteAllByCart(cart);

        CartResponse response = cartMapper.toCartResponse(cart);
        populateResponsePrices(response);
        return response;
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

    private Double calculateDeliveryPrice(Cart cart, CustomerProfile customer) {
        if (cart == null || cart.getItems().isEmpty())
            return 0.0;

        List<Address> addresses = addressRepository.findAllByCustomerProfile(customer);
        if (addresses.isEmpty())
            return 0.0; // No address, can't calculate distance

        Address customerAddress = addresses.get(0); // Use first address for estimation

        Map<FarmerProfile, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getFarmer()));

        double totalDeliveryPrice = 0.0;

        for (Map.Entry<FarmerProfile, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            FarmerProfile farmer = entry.getKey();
            List<CartItem> farmerItems = entry.getValue();

            boolean hasPerishable = farmerItems.stream()
                    .anyMatch(i -> Boolean.TRUE.equals(i.getProduct().getIsPerishable()));

            boolean isHubDelivery = false;

            if (hasPerishable) {
                if (farmer.getAddress() != null && 
                    customerAddress.getLatitude() != null && !customerAddress.getLatitude().isEmpty() &&
                    customerAddress.getLongitude() != null && !customerAddress.getLongitude().isEmpty() &&
                    farmer.getAddress().getLatitude() != null && !farmer.getAddress().getLatitude().isEmpty() &&
                    farmer.getAddress().getLongitude() != null && !farmer.getAddress().getLongitude().isEmpty()) {

                    try {
                        double dist = DistanceUtils.calculateDistance(
                                Double.parseDouble(farmer.getAddress().getLatitude()),
                                Double.parseDouble(farmer.getAddress().getLongitude()),
                                Double.parseDouble(customerAddress.getLatitude()),
                                Double.parseDouble(customerAddress.getLongitude()));

                        if (dist > 30.0) {
                            isHubDelivery = true;
                        }
                    } catch (NumberFormatException e) {
                        isHubDelivery = true; // Fallback to hub delivery if coords are invalid
                    }
                } else {
                    isHubDelivery = true;
                }
            } else {
                isHubDelivery = farmerSettingsFacade.canDeliverViaHub(farmer.getId());
            }

            if (isHubDelivery) {
                totalDeliveryPrice += 1500.0;
            } else if (hasPerishable) {
                totalDeliveryPrice += 800.0;
            } else {
                totalDeliveryPrice += 500.0;
            }
        }

        return totalDeliveryPrice;
    }
}
