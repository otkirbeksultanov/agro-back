package com.internal.agro.service.implementations;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderHistory;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.entity.order.OrderStatus;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.listener.OrderEventListener;
import com.internal.agro.mapper.OrderMapper;
import com.internal.agro.repository.CartRepository;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.OrderRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.OrderStatsResponse;
import com.internal.agro.service.OrderService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;
    private final OrderMapper orderMapper;
    private final CartRepository cartRepository;
    private final List<OrderEventListener> orderEventListeners;

    @Override
    @Transactional
    public List<OrderResponse> createOrdersFromCart(String comment) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        if (!customer.isProfileCompleted()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Пожалуйста, заполните профиль перед оформлением заказа"
            );
        }

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Active cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot create order from empty cart");
        }

        Map<FarmerProfile, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getFarmer()));

        List<OrderResponse> orderResponses = new ArrayList<>();

        for (Map.Entry<FarmerProfile, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            FarmerProfile farmer = entry.getKey();
            List<CartItem> farmerItems = entry.getValue();

            Order order = new Order();
            order.setCustomer(customer);
            order.setFarmer(farmer);
            order.setStatus(OrderStatus.CREATED);

            double totalAmount = farmerItems.stream()
                    .mapToDouble(CartItem::getSubtotal)
                    .sum();
            order.setTotalAmount(totalAmount);

            for (CartItem cartItem : farmerItems) {
                Product product = cartItem.getProduct();
                int newStock = product.getStockQuantity() - cartItem.getQuantity();

                if (newStock < 0) {
                    throw new RuntimeException("Not enough stock for product: " + product.getTitle());
                }

                product.setStockQuantity(newStock);
                product.setOrdersCount(product.getOrdersCount() + 1);

                if (newStock == 0) {
                    product.setStatus(ProductStatus.ARCHIVED);
                }

                OrderItem item = OrderItem.builder()
                        .order(order)
                        .product(product)
                        .farmer(farmer)
                        .quantity(cartItem.getQuantity())
                        .priceAtOrder(cartItem.getPriceAtAddition())
                        .subtotal(cartItem.getSubtotal())
                        .build();

                order.getItems().add(item);
            }

            OrderHistory history = OrderHistory.builder()
                    .order(order)
                    .status(OrderStatus.CREATED)
                    .comment(comment != null ? comment : "Order created from cart")
                    .build();

            order.getHistory().add(history);
            orderRepository.save(order);

            orderEventListeners.forEach(listener -> listener.onOrderCreated(order));

            orderResponses.add(orderMapper.toResponse(order));
        }

        cart.setStatus(CartStatus.ORDERED);
        cartRepository.save(cart);

        return orderResponses;
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Order order = orderMapper.toEntity(request);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);

        double total = 0.0;
        for (var itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getProductId()));

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .farmer(product.getFarmer())
                    .quantity(itemReq.getQuantity())
                    .priceAtOrder(product.getFinalPrice())
                    .subtotal(product.getFinalPrice() * itemReq.getQuantity())
                    .build();

            order.getItems().add(item);
            total += item.getSubtotal();
        }

        order.setTotalAmount(total);
        orderRepository.save(order);

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return orderMapper.toResponseList(orderRepository.findAllByCustomerId(customer.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getFarmerOrders() {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        List<Order> orders = orderRepository.findAllByFarmer(farmerProfile);
        return orderMapper.toResponseList(orders);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toResponse(order);
    }

    @Override
    public void updateOrderStatus(Long orderId, String status, String comment) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
        order.setStatus(newStatus);

        OrderHistory history = OrderHistory.builder()
                .order(order)
                .status(newStatus)
                .comment(comment)
                .build();
        order.getHistory().add(history);
        orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderStatsResponse getOrderStats() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Long total = orderRepository.countByCustomer(customer);
        Long active = orderRepository.countByCustomerAndStatusIn(customer,
                List.of(OrderStatus.CREATED, OrderStatus.PROCESSING, OrderStatus.IN_TRANSIT));
        Long delivered = orderRepository.countByCustomerAndStatus(customer, OrderStatus.DELIVERED);
        Long cancelled = orderRepository.countByCustomerAndStatus(customer, OrderStatus.CANCELLED);

        return OrderStatsResponse.builder()
                .total(total)
                .active(active)
                .delivered(delivered)
                .cancelled(cancelled)
                .build();
    }
}
