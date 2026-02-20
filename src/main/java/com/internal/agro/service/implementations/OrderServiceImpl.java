package com.internal.agro.service.implementations;

import com.internal.agro.entity.MarketplaceBalance;
import com.internal.agro.entity.TransactionLog;
import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.campaign.CampaignType;
import com.internal.agro.entity.campaign.CampaignProduct;
import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerBalance;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.*;
import com.internal.agro.entity.product.DeliveryType;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.listener.OrderEventListener;
import com.internal.agro.mapper.OrderMapper;
import com.internal.agro.mapper.SubOrderMapper;
import com.internal.agro.repository.*;
import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.FarmerOrderStatsResponse;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.OrderStatsResponse;
import com.internal.agro.response.order.SubOrderResponse;
import com.internal.agro.service.NotificationService;
import com.internal.agro.service.OrderService;
import com.internal.agro.util.DistanceUtils;
import com.internal.agro.util.FarmerSettingsFacade;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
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
    private final SubOrderRepository subOrderRepository;
    private final SubOrderMapper subOrderMapper;
    private final FarmerSettingsFacade farmerSettingsFacade;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public OrderResponse createOrderWithSubOrders(OrderRequest request) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException("Active cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot create order from empty cart");
        }

        Address address = addressRepository.findById(request.getAddressId())
                .filter(a -> a.getCustomerProfile().equals(customer))
                .orElseThrow(() -> new BusinessException("Invalid address"));

        Order order = Order.builder()
                .customer(customer)
                .shippingAddress(address)
                .paymentMethod(request.getPaymentMethod())
                .status(OrderStatus.CREATED)
                .paymentStatus(PaymentStatus.ESCROWED) // Money held in marketplace
                .comment(request.getComment())
                .build();
        orderRepository.save(order);

        Map<FarmerProfile, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getFarmer()));

        double orderTotal = 0.0;
        List<SubOrder> subOrdersList = new ArrayList<>();

        for (Map.Entry<FarmerProfile, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            FarmerProfile farmer = entry.getKey();
            List<CartItem> farmerItems = entry.getValue();

            // Group items from the same farmer by availableFrom date
            // Items are grouped together if their availableFrom dates are within 7 days
            Map<LocalDate, List<CartItem>> groupedByDate = new HashMap<>();
            for (CartItem item : farmerItems) {
                LocalDate date = item.getProduct().getAvailableFrom();
                if (date == null) date = LocalDate.now(); // Treatment for RETAIL items

                boolean added = false;
                for (LocalDate existingDate : groupedByDate.keySet()) {
                    if (Math.abs(ChronoUnit.DAYS.between(date, existingDate)) <= 7) {
                        groupedByDate.get(existingDate).add(item);
                        added = true;
                        break;
                    }
                }
                if (!added) {
                    List<CartItem> newGroup = new ArrayList<>();
                    newGroup.add(item);
                    groupedByDate.put(date, newGroup);
                }
            }

            for (List<CartItem> group : groupedByDate.values()) {
                boolean hasPerishable = group.stream()
                        .anyMatch(i -> Boolean.TRUE.equals(i.getProduct().getIsPerishable()));

                boolean isHubDelivery = false;
                // ... (hub delivery logic remains same)
                if (hasPerishable) {
                    if (farmer.getAddress() != null && address.getLatitude() != null && address.getLongitude() != null
                            && farmer.getAddress().getLatitude() != null && farmer.getAddress().getLongitude() != null) {
                        double dist = DistanceUtils.calculateDistance(
                                farmer.getAddress().getLatitude(),
                                farmer.getAddress().getLongitude(),
                                Double.parseDouble(address.getLatitude()),
                                Double.parseDouble(address.getLongitude()));
                        if (dist > 30.0) isHubDelivery = true;
                    } else { isHubDelivery = true; }
                } else {
                    isHubDelivery = farmerSettingsFacade.canDeliverViaHub(farmer.getId());
                }

                DeliveryType deliveryType = null;
                double deliveryPrice = 0.0;

                // Priority 1: User selection from request
                if (request.getDeliverySelections() != null && request.getDeliverySelections().containsKey(farmer.getId())) {
                    deliveryType = request.getDeliverySelections().get(farmer.getId());
                    // Assign default prices for the selected type
                    if (deliveryType == DeliveryType.PICKUP) deliveryPrice = 0.0;
                    else if (deliveryType == DeliveryType.LOCAL) deliveryPrice = 500.0;
                    else if (deliveryType == DeliveryType.EXPRESS) deliveryPrice = 800.0;
                    else if (deliveryType == DeliveryType.INTERCITY) deliveryPrice = 1500.0;
                }

                // Priority 2: Automated fallback logic if no selection or invalid
                if (deliveryType == null) {
                    if (isHubDelivery) { deliveryType = DeliveryType.INTERCITY; deliveryPrice = 1500.0; }
                    else if (hasPerishable) { deliveryType = DeliveryType.EXPRESS; deliveryPrice = 800.0; }
                    else { deliveryType = DeliveryType.LOCAL; deliveryPrice = 500.0; }
                }

                boolean isHubFlow = (deliveryType == DeliveryType.INTERCITY || deliveryType == DeliveryType.EXPRESS);


                boolean hasPreorder = group.stream()
                        .anyMatch(i -> i.getProduct().getListingType() != null && "PREORDER".equals(i.getProduct().getListingType().getCode()));

                SubOrder subOrder = SubOrder.builder()
                        .order(order)
                        .farmer(farmer)
                        .status(hasPreorder ? OrderStatus.WAITING_FOR_HARVEST : OrderStatus.CREATED)
                        .deliveryType(deliveryType)
                        .deliveryPrice(deliveryPrice)
                        .isHubDelivery(isHubFlow)
                        .items(new ArrayList<>())
                        .build();

                double subTotal = 0.0;
                for (CartItem cartItem : group) {
                    Product product = cartItem.getProduct();
                    int remainingStock = product.getStockQuantity() - cartItem.getQuantity();
                    if (remainingStock < 0) {
                        throw new BusinessException("Not enough stock for product: " + product.getTitle());
                    }
                    product.setStockQuantity(remainingStock);
                    product.setOrdersCount(product.getOrdersCount() + 1);
                    // REQ: Don't archive automatically when stock reaches 0
                    
                    Campaign activeCampaign = getActiveCampaignForProduct(product);
                    boolean isPreorder = product.getListingType() != null && "PREORDER".equals(product.getListingType().getCode());

                    OrderItem orderItem = OrderItem.builder()
                            .subOrder(subOrder)
                            .product(product)
                            .quantity(cartItem.getQuantity())
                            .priceAtOrder(cartItem.getPriceAtAddition())
                            .originalPriceAtOrder(product.getPrice())
                            .campaign(activeCampaign)
                            .isPreorder(isPreorder)
                            .estimatedDelivery(product.getAvailableFrom())
                            .subtotal(cartItem.getSubtotal())
                            .build();

                    subOrder.getItems().add(orderItem);
                    subTotal += cartItem.getSubtotal();
                }

                subOrder.setTotalAmount(subTotal + deliveryPrice);
                subOrderRepository.save(subOrder);
                orderTotal += subTotal + deliveryPrice;
                subOrdersList.add(subOrder);

                try {
                    // Trigger New Order Notification
                    notificationService.sendNewOrderNotification(farmer, subOrder.getId(), subOrder.getTotalAmount());
                    
                    // Check for Low Stock for each product
                    for (OrderItem item : subOrder.getItems()) {
                        Product product = item.getProduct();
                        if (product.getStockQuantity() <= 5) { // Threshold for low stock
                            notificationService.sendLowStockNotification(farmer, product);
                        }
                    }
                } catch (Exception e) {
                    // Log error but don't fail the order creation
                    System.err.println("Failed to send email notification for order " + order.getId() + ": " + e.getMessage());
                }
            }
        }

        // Finalize main order status
        boolean anyPreorder = subOrdersList.stream().anyMatch(so -> so.getStatus() == OrderStatus.WAITING_FOR_HARVEST);
        if (anyPreorder) {
            order.setStatus(OrderStatus.WAITING_FOR_HARVEST);
        }

        if (request.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            order.setPaymentStatus(PaymentStatus.PENDING);
        } else {
            order.setPaymentStatus(PaymentStatus.ESCROWED); // Money held in marketplace
            
            // Record Marketplace Income only if already paid online
            MarketplaceBalance mb = marketplaceBalanceRepository.findById(1L)
                    .orElseGet(() -> marketplaceBalanceRepository.save(MarketplaceBalance.builder().balance(0.0).build()));
            mb.setBalance(mb.getBalance() + orderTotal);
            marketplaceBalanceRepository.save(mb);

            transactionLogRepository.save(TransactionLog.builder()
                    .amount(orderTotal)
                    .type("CUSTOMER_DEPOSIT")
                    .orderId(order.getId())
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        order.setTotalAmount(orderTotal);
        orderRepository.save(order);

        orderEventListeners.forEach(listener -> listener.onOrderCreated(order));

        cart.setStatus(CartStatus.ORDERED);
        cartRepository.save(cart);

        OrderResponse response = orderMapper.toResponse(order);
        response.setSubOrders(
                subOrdersList.stream()
                        .map(orderMapper::toSubOrderResponse)
                        .collect(Collectors.toList()));

        return response;
    }

    private FarmerBalance getOrCreateBalance(FarmerProfile farmer) {
        return farmerBalanceRepository.findByFarmer(farmer)
                .orElseGet(() -> {
                    FarmerBalance fb = FarmerBalance.builder()
                            .farmer(farmer)
                            .balance(0.0)
                            .build();
                    return farmerBalanceRepository.save(fb);
                });
    }

    private double processCommission(double orderAmount) {
        double rate = 0.1;
        double commission = orderAmount * rate;

        MarketplaceBalance mp = marketplaceBalanceRepository.findById(1L)
                .orElseThrow();
        mp.setBalance(mp.getBalance() + commission);
        marketplaceBalanceRepository.save(mp);

        return commission;
    }

    private void depositToFarmer(FarmerProfile farmer, double amount) {
        FarmerBalance fb = getOrCreateBalance(farmer);
        fb.setBalance(fb.getBalance() + amount);
        farmerBalanceRepository.save(fb);
    }

    private void autoTransfer(FarmerProfile farmer, double amount, String card) {
        System.out.println("Auto-transfer " + amount + " to card " + card);
    }

    @Override
    @Transactional
    public void completeSubOrder(Long subOrderId) {
        SubOrder subOrder = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new BusinessException("Sub-order not found"));

        if (subOrder.getStatus() == OrderStatus.COMPLETED) {
            throw new BusinessException("Order already completed");
        }

        subOrder.setStatus(OrderStatus.COMPLETED);
        subOrderRepository.save(subOrder);

        triggerPayoutForSubOrder(subOrder);

        checkAndUpdateMainOrderStatus(subOrder.getOrder());
    }

    @Transactional
    public void completeOrder(Long orderId) {
        // Main order completion if needed, but we focus on suborders
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return orderMapper.toResponseList(orderRepository.findAllByCustomerId(customer.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubOrderResponse> getFarmerOrders() {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();

        List<SubOrder> subOrders = subOrderRepository.findAllByFarmer(farmerProfile);

        return subOrderMapper.toResponseList(subOrders);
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
    public void updateSubOrderStatus(Long subOrderId, String status, String comment) {
        SubOrder subOrder = subOrderRepository.findById(subOrderId)
                .orElseThrow(() -> new BusinessException("Sub order not found"));

        Order order = subOrder.getOrder();
        OrderStatus currentStatus = subOrder.getStatus();
        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());

        // Don't allow changes to final statuses
        if (OrderStatusTransition.isFinalStatus(currentStatus)) {
            throw new BusinessException("Cannot change status of completed or cancelled order");
        }

        // Determine current user's roles (ALL of them)
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

        Collection<String> authorities = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toSet());

        Set<OrderStatusTransition.Role> roles = OrderStatusTransition.getRolesFromAuthorities(authorities);

        // If user has FARMER role and this is farmer's order, verify ownership
        if (roles.contains(OrderStatusTransition.Role.FARMER)) {
            FarmerProfile currentFarmer = null;
            try {
                currentFarmer = securityUtils.getCurrentFarmer();
            } catch (Exception ignored) {
            }

            // Only enforce ownership check if user is trying to use FARMER role
            // (transition that requires FARMER permission)
            boolean transitionNeedsFarmer = OrderStatusTransition.canTransition(currentStatus, newStatus,
                    OrderStatusTransition.Role.FARMER);
            if (transitionNeedsFarmer && (currentFarmer == null || !subOrder.getFarmer().equals(currentFarmer))) {
                throw new BusinessException("Not authorized to update this order - not the farmer owner");
            }
        }

        // Validate the transition with ANY role
        if (roles.isEmpty()) {
            throw new BusinessException("Unknown role, cannot update status");
        }

        if (!OrderStatusTransition.canTransitionWithAnyRole(currentStatus, newStatus, roles)) {
            throw new BusinessException(
                    String.format("Your roles %s cannot transition from %s to %s", roles, currentStatus, newStatus));
        }

        // For hub delivery: verify farmer cannot change after SHIPPED
        if (Boolean.TRUE.equals(subOrder.getIsHubDelivery())) {
            // New restriction: Farmer cannot mark HUB as COMPLETED ever
            if (newStatus == OrderStatus.COMPLETED && 
                roles.contains(OrderStatusTransition.Role.FARMER) && 
                !roles.contains(OrderStatusTransition.Role.ADMIN)) {
                throw new BusinessException("Hub orders are completed automatically by the Marketplace system");
            }

            if (roles.contains(OrderStatusTransition.Role.FARMER) &&
                    !roles.contains(OrderStatusTransition.Role.ADMIN) && // Admin can always override
                    (currentStatus == OrderStatus.IN_SORTING_CENTER ||
                            currentStatus == OrderStatus.IN_TRANSIT ||
                            currentStatus == OrderStatus.DELIVERED)) {
                throw new BusinessException("Order is managed by Marketplace sorting center now");
            }
            // In HUB flow, Farmer should move to SHIPPED, not IN_TRANSIT or READY_FOR_PICKUP
            if (roles.contains(OrderStatusTransition.Role.FARMER) && 
                (newStatus == OrderStatus.IN_TRANSIT || newStatus == OrderStatus.READY_FOR_PICKUP)) {
                throw new BusinessException("Standard delivery orders must be SHIPPED to Sorting Center first");
            }
        } else {
            // NON-HUB DELIVERY (LOCAL or PICKUP)
            
            // New restriction: Farmer can only COMPLETED if Payment is CASH
            if (newStatus == OrderStatus.COMPLETED && 
                roles.contains(OrderStatusTransition.Role.FARMER) && 
                !roles.contains(OrderStatusTransition.Role.ADMIN)) {
                
                if (order.getPaymentMethod() != com.internal.agro.entity.order.PaymentMethod.CASH_ON_DELIVERY) {
                    throw new BusinessException("Online payments must be completed through the Marketplace system");
                }
            }

            // Farmer is allowed to manage until COMPLETED
            
            // Enforce specific flows
            if (subOrder.getDeliveryType() == com.internal.agro.entity.product.DeliveryType.PICKUP) {
                if (newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.IN_SORTING_CENTER || newStatus == OrderStatus.IN_TRANSIT) {
                    throw new BusinessException("Pickup orders should move from PROCESSING to READY_FOR_PICKUP");
                }
            } else if (subOrder.getDeliveryType() == com.internal.agro.entity.product.DeliveryType.LOCAL) {
                 if (newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.IN_SORTING_CENTER || newStatus == OrderStatus.READY_FOR_PICKUP) {
                    throw new BusinessException("Local delivery orders should move from PROCESSING to IN_TRANSIT");
                }
            }
        }

        // Apply the status change
        subOrder.setStatus(newStatus);
        subOrderRepository.save(subOrder);

        // Trigger payout if transitioning to COMPLETED
        // Also handle CASH collection by Farmer here
        if (newStatus == OrderStatus.COMPLETED && subOrder.getOrder().getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY &&
            !Boolean.TRUE.equals(subOrder.getIsHubDelivery())) {
             handleFarmerCashCollection(subOrder);
        } else if (OrderStatusTransition.shouldTriggerPayout(currentStatus, newStatus)) {
            triggerPayoutForSubOrder(subOrder);
        }

        // Update main order status if needed
        checkAndUpdateMainOrderStatus(subOrder.getOrder());
    }

    private void handleFarmerCashCollection(SubOrder subOrder) {
        FarmerProfile farmer = subOrder.getFarmer();
        double totalCollected = subOrder.getTotalAmount();
        
        // 1. Log that farmer collected cash
        transactionLogRepository.save(TransactionLog.builder()
                .farmer(farmer)
                .amount(totalCollected)
                .type("CASH_COLLECTED_BY_FARMER")
                .orderId(subOrder.getOrder().getId())
                .createdAt(LocalDateTime.now())
                .build());

        // 2. Calculate marketplace commission (10%)
        double commission = 0.0;
        for (OrderItem item : subOrder.getItems()) {
             if (item.getCampaign() == null || item.getCampaign().getType() != CampaignType.MARKETPLACE) {
                 commission += (item.getPriceAtOrder() * item.getQuantity()) * 0.10;
             }
        }
        
        // 3. Deduct commission from Farmer Balance
        FarmerBalance fb = getOrCreateBalance(farmer);
        fb.setBalance(fb.getBalance() - commission);
        farmerBalanceRepository.save(fb);

        // 4. Add commission to Marketplace Balance
        MarketplaceBalance mb = marketplaceBalanceRepository.findById(1L).orElseThrow();
        mb.setBalance(mb.getBalance() + commission);
        marketplaceBalanceRepository.save(mb);

        // 5. Log commission deduction
        transactionLogRepository.save(TransactionLog.builder()
                .farmer(farmer)
                .amount(-commission) // Negative amount for deduction
                .commission(commission)
                .type("COMMISSION_DEDUCTION")
                .orderId(subOrder.getOrder().getId())
                .createdAt(LocalDateTime.now())
                .build());
        
        // 6. Mark payment as complete locally for this suborder context (if we tracked per suborder)
        // Since main order payment status is shared, we check if all are paid.
        // For now, let's assume if it completes, it's paid.
    }

    /**
     * Trigger payout to farmer when order is completed.
     */
    private void triggerPayoutForSubOrder(SubOrder subOrder) {
        FarmerProfile farmer = subOrder.getFarmer();
        double totalToFarmer = 0.0;
        double totalMarketplaceCommission = 0.0;

        for (OrderItem item : subOrder.getItems()) {
            double itemTotal;
            double commission;
            
            // Check if this item had a Marketplace campaign
            if (item.getCampaign() != null && item.getCampaign().getType() == CampaignType.MARKETPLACE) {
                // If marketplace campaign, farmer gets 100% of ORIGINAL price, no commission
                itemTotal = item.getOriginalPriceAtOrder() * item.getQuantity();
                commission = 0.0;
            } else {
                // Normal case: farmer gets (discounted price - 10% commission)
                double itemRevenue = item.getPriceAtOrder() * item.getQuantity();
                commission = itemRevenue * 0.10;
                itemTotal = itemRevenue - commission;
            }
            
            totalToFarmer += itemTotal;
            totalMarketplaceCommission += commission;
        }

        // Add delivery price (commission-free for farmer usually, but here marketplace holds it)
        // Adjusting based on existing logic: 'amount' was subOrder.getTotalAmount() which includes delivery
        // If delivery is included, we should add it to totalToFarmer.
        if (subOrder.getDeliveryPrice() != null) {
            totalToFarmer += subOrder.getDeliveryPrice();
        }

        // Move money from Marketplace to Farmer
        MarketplaceBalance mb = marketplaceBalanceRepository.findById(1L).orElseThrow();
        mb.setBalance(mb.getBalance() - totalToFarmer);
        marketplaceBalanceRepository.save(mb);

        depositToFarmer(farmer, totalToFarmer);

        transactionLogRepository.save(TransactionLog.builder()
                .farmer(farmer)
                .amount(totalToFarmer)
                .commission(totalMarketplaceCommission)
                .type("PAYMENT_TO_FARMER")
                .orderId(subOrder.getOrder().getId())
                .createdAt(LocalDateTime.now())
                .build());

        // Update payment status on main order if all suborders are completed
        Order order = subOrder.getOrder();
        List<SubOrder> allSubOrders = subOrderRepository.findAllByOrder(order);
        boolean allCompleted = allSubOrders.stream()
                .allMatch(so -> so.getStatus() == OrderStatus.COMPLETED);

        if (allCompleted) {
            order.setPaymentStatus(PaymentStatus.RELEASED_TO_FARMER);
            orderRepository.save(order);
        }
    }

    private void checkAndUpdateMainOrderStatus(Order order) {
        List<SubOrder> allSubOrders = subOrderRepository.findAllByOrder(order);
        if (allSubOrders.isEmpty())
            return;

        // If only one suborder, sync status exactly
        if (allSubOrders.size() == 1 && order.getStatus() != OrderStatus.CANCELLED) {
            OrderStatus subStatus = allSubOrders.get(0).getStatus();
            if (order.getStatus() != subStatus) {
                order.setStatus(subStatus);
                orderRepository.save(order);
            }
            return;
        }

        // Logic for multiple suborders
        boolean allDeliveredOrCompleted = allSubOrders.stream()
                .allMatch(so -> so.getStatus() == OrderStatus.DELIVERED || so.getStatus() == OrderStatus.COMPLETED
                        || so.getStatus() == OrderStatus.CANCELLED);

        // Count active suborders (not cancelled)
        long activeCount = allSubOrders.stream().filter(so -> so.getStatus() != OrderStatus.CANCELLED).count();
        if (activeCount == 0 && order.getStatus() != OrderStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            return;
        }

        if (allDeliveredOrCompleted && order.getStatus() != OrderStatus.DELIVERED
                && order.getStatus() != OrderStatus.COMPLETED) {
            order.setStatus(OrderStatus.DELIVERED);
            orderRepository.save(order);
        } else if (order.getStatus() == OrderStatus.CREATED) {
            // If any suborder started processing, move main order to PROCESSING
            boolean anyProcessing = allSubOrders.stream()
                    .anyMatch(so -> so.getStatus() == OrderStatus.PROCESSING ||
                            so.getStatus() == OrderStatus.SHIPPED ||
                            so.getStatus() == OrderStatus.IN_SORTING_CENTER ||
                            so.getStatus() == OrderStatus.IN_TRANSIT);
            if (anyProcessing) {
                order.setStatus(OrderStatus.PROCESSING);
                orderRepository.save(order);
            }
        }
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

    @Override
    @Transactional(readOnly = true)
    public FarmerOrderStatsResponse getFarmerOrderStats(LocalDate startDate, LocalDate endDate) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        Long farmerId = farmer.getId();
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        // Calculate previous period for comparison
        long daysDiff = ChronoUnit.DAYS.between(startDate, endDate);
        LocalDateTime prevStart = startDate.minusDays(daysDiff + 1).atStartOfDay();
        LocalDateTime prevEnd = startDate.minusDays(1).atTime(23, 59, 59);
        
        // Get orders for current period
        List<SubOrder> orders = subOrderRepository.findByFarmerIdAndCreatedAtBetween(farmerId, start, end);
        
        // Status counts
        long pending = orders.stream().filter(o -> o.getStatus() == OrderStatus.CREATED).count();
        long processing = orders.stream().filter(o -> o.getStatus() == OrderStatus.PROCESSING).count();
        long shipped = orders.stream().filter(o -> o.getStatus() == OrderStatus.SHIPPED || o.getStatus() == OrderStatus.IN_TRANSIT).count();
        long delivered = orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.COMPLETED).count();
        long cancelled = orders.stream().filter(o -> o.getStatus() == OrderStatus.CANCELLED).count();
        
        // Financial metrics
        Double revenue = subOrderRepository.getSalesAmountByPeriod(farmerId, start, end);
        Double prevRevenue = subOrderRepository.getSalesAmountByPeriod(farmerId, prevStart, prevEnd);
        Double avgOrderValue = orders.isEmpty() ? 0.0 : revenue / orders.size();
        
        // Revenue change percentage
        double revenueChange = 0.0;
        if (prevRevenue != null && prevRevenue > 0) {
            revenueChange = ((revenue - prevRevenue) / prevRevenue) * 100;
        }
        
        // Orders change
        Long prevOrdersCount = subOrderRepository.countOrdersByPeriod(farmerId, prevStart, prevEnd);
        long ordersChange = orders.size() - prevOrdersCount;
        
        // Customer metrics
        Long uniqueCustomers = subOrderRepository.countUniqueCustomersByFarmerAndPeriod(farmerId, start, end);
        Long totalItems = subOrderRepository.sumOrderedItemsByFarmerAndPeriod(farmerId, start, end);
        
        // Build sales chart data
        List<FarmerOrderStatsResponse.SalesDataPoint> salesChart = buildSalesChart(orders, startDate, endDate);
        
        // Top products
        List<FarmerOrderStatsResponse.TopProductStat> topProducts = buildTopProducts(orders);
        
        // Status distribution for pie chart
        Map<String, Long> statusDistribution = new LinkedHashMap<>();
        statusDistribution.put("CREATED", pending);
        statusDistribution.put("PROCESSING", processing);
        statusDistribution.put("SHIPPED", shipped);
        statusDistribution.put("DELIVERED", delivered);
        statusDistribution.put("CANCELLED", cancelled);
        
        return FarmerOrderStatsResponse.builder()
                .totalOrders((long) orders.size())
                .pendingOrders(pending)
                .processingOrders(processing)
                .shippedOrders(shipped)
                .deliveredOrders(delivered)
                .cancelledOrders(cancelled)
                .totalRevenue(revenue != null ? revenue : 0.0)
                .averageOrderValue(avgOrderValue)
                .uniqueCustomers(uniqueCustomers != null ? uniqueCustomers : 0L)
                .totalItemsSold(totalItems != null ? totalItems : 0L)
                .revenueChange(revenueChange)
                .ordersChange(ordersChange)
                .salesChart(salesChart)
                .topProducts(topProducts)
                .statusDistribution(statusDistribution)
                .build();
    }
    
    private List<FarmerOrderStatsResponse.SalesDataPoint> buildSalesChart(List<SubOrder> orders, LocalDate start, LocalDate end) {
        Map<String, FarmerOrderStatsResponse.SalesDataPoint> dataMap = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM");
        
        // Initialize all dates in range
        LocalDate current = start;
        while (!current.isAfter(end)) {
            String label = current.format(formatter);
            dataMap.put(label, FarmerOrderStatsResponse.SalesDataPoint.builder()
                    .label(label)
                    .revenue(0.0)
                    .orders(0L)
                    .build());
            current = current.plusDays(1);
        }
        
        // Fill with actual data
        for (SubOrder order : orders) {
            String label = order.getCreatedAt().toLocalDate().format(formatter);
            FarmerOrderStatsResponse.SalesDataPoint point = dataMap.get(label);
            if (point != null) {
                point.setRevenue(point.getRevenue() + (order.getTotalAmount() != null ? order.getTotalAmount() : 0));
                point.setOrders(point.getOrders() + 1);
            }
        }
        
        return new ArrayList<>(dataMap.values());
    }
    
    private List<FarmerOrderStatsResponse.TopProductStat> buildTopProducts(List<SubOrder> orders) {
        Map<Long, FarmerOrderStatsResponse.TopProductStat> productStats = new HashMap<>();
        
        for (SubOrder order : orders) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                Long productId = product.getId();
                
                FarmerOrderStatsResponse.TopProductStat stat = productStats.computeIfAbsent(productId,
                        k -> FarmerOrderStatsResponse.TopProductStat.builder()
                                .productId(productId)
                                .productTitle(product.getTitle())
                                .imageUrl(product.getImages() != null && !product.getImages().isEmpty() 
                                        ? product.getImages().get(0).getUrl() : null)
                                .quantitySold(0L)
                                .revenue(0.0)
                                .build());
                
                stat.setQuantitySold(stat.getQuantitySold() + item.getQuantity());
                stat.setRevenue(stat.getRevenue() + (item.getSubtotal() != null ? item.getSubtotal() : 0));
            }
        }
        
        return productStats.values().stream()
                .sorted((a, b) -> Double.compare(b.getRevenue(), a.getRevenue()))
                .limit(5)
                .collect(Collectors.toList());
    }

    private Campaign getActiveCampaignForProduct(Product product) {
        LocalDateTime now = LocalDateTime.now();
        if (product.getCampaignProducts() == null) return null;
        
        return product.getCampaignProducts().stream()
                .filter(cp -> {
                    Campaign c = cp.getCampaign();
                    return c.getActive() && Boolean.TRUE.equals(cp.getApproved()) &&
                            !c.getStartDate().isAfter(now) && !c.getEndDate().isBefore(now);
                })
                .map(CampaignProduct::getCampaign)
                .findFirst()
                .orElse(null);
    }
}
