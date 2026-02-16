package com.internal.agro.controller;

import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.CartDeliveryInfoResponse;
import com.internal.agro.response.order.FarmerOrderStatsResponse;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.OrderStatsResponse;
import com.internal.agro.response.order.SubOrderResponse;
import com.internal.agro.service.OrderService;
import com.internal.agro.service.implementations.DeliveryCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final DeliveryCalculationService deliveryCalculationService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/delivery-options")
    public ResponseEntity<List<CartDeliveryInfoResponse>> getDeliveryOptions(
            @RequestParam Long addressId) {
        return ResponseEntity.ok(deliveryCalculationService.calculateDeliveryOptions(addressId));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/from-cart")
    public ResponseEntity<OrderResponse> createOrderFromCart(
            @RequestBody OrderRequest orderRequest) {
        return ResponseEntity.ok(orderService.createOrderWithSubOrders(orderRequest));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders() {
        return ResponseEntity.ok(orderService.getMyOrders());
    }

    @PreAuthorize("hasRole('FARMER')")
    @GetMapping("/farmers")
    public ResponseEntity<List<SubOrderResponse>> getFarmerOrders() {
        return ResponseEntity.ok(orderService.getFarmerOrders());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PreAuthorize("hasRole('FARMER')")
    @PutMapping("/sub-orders/{id}/status")
    public ResponseEntity<Void> updateSubOrderStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String comment) {
        orderService.updateSubOrderStatus(id, status, comment);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('FARMER')")
    @PostMapping("/sub-orders/{id}/complete")
    public ResponseEntity<Void> completeSubOrder(@PathVariable Long id) {
        orderService.completeSubOrder(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('FARMER')")
    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String comment) {
        orderService.updateOrderStatus(id, status, comment);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('FARMER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/stats")
    public ResponseEntity<OrderStatsResponse> getOrderStats() {
        return ResponseEntity.ok(orderService.getOrderStats());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/has-ordered/{productId}")
    public ResponseEntity<Boolean> hasOrdered(@PathVariable Long productId) {
        boolean result = orderService.hasOrderedProduct(productId);
        return ResponseEntity.ok(result);
    }

    @PreAuthorize("hasRole('FARMER')")
    @GetMapping("/farmers/stats")
    public ResponseEntity<FarmerOrderStatsResponse> getFarmerOrderStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(orderService.getFarmerOrderStats(startDate, endDate));
    }
}

