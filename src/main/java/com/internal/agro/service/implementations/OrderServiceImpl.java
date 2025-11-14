package com.internal.agro.service.implementations;

import com.internal.agro.entity.MarketplaceBalance;
import com.internal.agro.entity.TransactionLog;
import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerBalance;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.*;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.listener.OrderEventListener;
import com.internal.agro.mapper.OrderMapper;
import com.internal.agro.repository.*;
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
    private final FarmerBalanceRepository farmerBalanceRepository;
    private final AddressRepository addressRepository;
    private final SecurityUtils securityUtils;
    private final OrderMapper orderMapper;
    private final CartRepository cartRepository;
    private final List<OrderEventListener> orderEventListeners;
    private final MarketplaceBalanceRepository marketplaceBalanceRepository;
    private final TransactionLogRepository transactionLogRepository;

    @Override
    @Transactional
    public List<OrderResponse> createOrdersFromCart(OrderRequest request) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Active cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot create order from empty cart");
        }

        Address address = addressRepository.findById(request.getAddressId())
                .filter(a -> a.getCustomerProfile().equals(customer))
                .orElseThrow(() -> new RuntimeException("Invalid address"));

        Map<FarmerProfile, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getFarmer()));

        List<OrderResponse> orderResponses = new ArrayList<>();

        MarketplaceBalance marketplaceBalance = marketplaceBalanceRepository.findById(1L)
                .orElseGet(() -> MarketplaceBalance.builder().balance(0.0).build());

        double commissionRate = 0.1;

        for (Map.Entry<FarmerProfile, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            FarmerProfile farmer = entry.getKey();
            List<CartItem> farmerItems = entry.getValue();

            Order order = new Order();
            order.setCustomer(customer);
            order.setFarmer(farmer);
            order.setShippingAddress(address);
            order.setPaymentMethod(request.getPaymentMethod());
            order.setStatus(OrderStatus.CREATED);
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setComment(request.getComment());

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
                    .comment(order.getComment())
                    .build();

            order.getHistory().add(history);

            orderRepository.save(order);

            // ---------- Начисление баланса фермеру ----------
            FarmerBalance farmerBalance = farmerBalanceRepository.findByFarmer(farmer)
                    .orElseGet(() -> {
                        FarmerBalance b = new FarmerBalance();
                        b.setFarmer(farmer);
                        b.setBalance(0.0);
                        return farmerBalanceRepository.save(b);
                    });

            double commission = totalAmount * commissionRate;
            double totalForFarmer = totalAmount - commission;

            farmerBalance.setBalance(farmerBalance.getBalance() + totalForFarmer);
            farmerBalanceRepository.save(farmerBalance);

            marketplaceBalance.setBalance(marketplaceBalance.getBalance() + commission);
            marketplaceBalanceRepository.save(marketplaceBalance);

            TransactionLog log = TransactionLog.builder()
                    .farmer(farmer)
                    .amount(totalForFarmer)
                    .commission(commission)
                    .type("SALE")
                    .orderId(order.getId())
                    .build();
            transactionLogRepository.save(log);

            orderEventListeners.forEach(listener -> listener.onOrderCreated(order));
            orderResponses.add(orderMapper.toResponse(order));
        }

        cart.setStatus(CartStatus.ORDERED);
        cartRepository.save(cart);

        return orderResponses;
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

    @Override
    public boolean hasOrderedProduct(Long productId) {
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();
        return orderRepository.existsByCustomerIdAndItemsProductId(customerProfile.getId(), productId);
    }
}
