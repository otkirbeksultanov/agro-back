package com.internal.agro.entity.order;

import java.util.*;

/**
 * Defines valid order status transitions and which roles can perform them.
 * 
 * Flow:
 * CREATED → PROCESSING (Farmer)
 * PROCESSING → SHIPPED (Farmer)
 * SHIPPED → IN_SORTING_CENTER (Admin/System)
 * IN_SORTING_CENTER → IN_TRANSIT (Courier)
 * IN_TRANSIT → DELIVERED (Courier)
 * DELIVERED → COMPLETED (System auto after 24h)
 * ANY → CANCELLED (Admin, or User before PROCESSING)
 */
public class OrderStatusTransition {

    public enum Role {
        FARMER,
        ADMIN,
        COURIER,
        SYSTEM,
        CUSTOMER
    }

    private static final Map<OrderStatus, Map<OrderStatus, Set<Role>>> TRANSITIONS = new HashMap<>();

    static {
        // CREATED → PROCESSING (Farmer only)
        addTransition(OrderStatus.CREATED, OrderStatus.PROCESSING, Role.FARMER);
        addTransition(OrderStatus.CREATED, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN, Role.CUSTOMER);

        // PROCESSING → SHIPPED (Farmer only)
        addTransition(OrderStatus.PROCESSING, OrderStatus.SHIPPED, Role.FARMER);
        addTransition(OrderStatus.PROCESSING, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN);

        // SHIPPED → IN_SORTING_CENTER (Admin/System for hub delivery)
        addTransition(OrderStatus.SHIPPED, OrderStatus.IN_SORTING_CENTER, Role.ADMIN, Role.SYSTEM);
        addTransition(OrderStatus.SHIPPED, OrderStatus.IN_TRANSIT, Role.FARMER); // Direct delivery by farmer
        addTransition(OrderStatus.SHIPPED, OrderStatus.CANCELLED, Role.ADMIN);

        // IN_SORTING_CENTER → IN_TRANSIT (Courier accepts)
        addTransition(OrderStatus.IN_SORTING_CENTER, OrderStatus.IN_TRANSIT, Role.COURIER);
        addTransition(OrderStatus.IN_SORTING_CENTER, OrderStatus.CANCELLED, Role.ADMIN);

        // IN_TRANSIT → DELIVERED (Courier delivers)
        addTransition(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED, Role.COURIER, Role.FARMER);
        addTransition(OrderStatus.IN_TRANSIT, OrderStatus.CANCELLED, Role.ADMIN);

        // DELIVERED → COMPLETED (System auto after dispute window)
        addTransition(OrderStatus.DELIVERED, OrderStatus.COMPLETED, Role.SYSTEM, Role.ADMIN);

        // COMPLETED is final - no transitions out except admin force
    }

    private static void addTransition(OrderStatus from, OrderStatus to, Role... roles) {
        TRANSITIONS.computeIfAbsent(from, k -> new HashMap<>())
                .computeIfAbsent(to, k -> new HashSet<>())
                .addAll(Arrays.asList(roles));
    }

    /**
     * Check if a role can transition from one status to another.
     */
    public static boolean canTransition(OrderStatus from, OrderStatus to, Role role) {
        Map<OrderStatus, Set<Role>> fromTransitions = TRANSITIONS.get(from);
        if (fromTransitions == null) {
            return false;
        }
        Set<Role> allowedRoles = fromTransitions.get(to);
        if (allowedRoles == null) {
            return false;
        }
        return allowedRoles.contains(role);
    }

    /**
     * Get allowed next statuses for a given role from current status.
     */
    public static Set<OrderStatus> getAllowedTransitions(OrderStatus from, Role role) {
        Set<OrderStatus> allowed = new HashSet<>();
        Map<OrderStatus, Set<Role>> fromTransitions = TRANSITIONS.get(from);
        if (fromTransitions != null) {
            for (Map.Entry<OrderStatus, Set<Role>> entry : fromTransitions.entrySet()) {
                if (entry.getValue().contains(role)) {
                    allowed.add(entry.getKey());
                }
            }
        }
        return allowed;
    }

    /**
     * Determine role from Spring Security authorities.
     * Priority: ADMIN > COURIER > FARMER > CUSTOMER
     * This ensures users with multiple roles get the most privileged role for order
     * management.
     */
    public static Role getRoleFromAuthorities(Collection<String> authorities) {
        boolean isAdmin = false;
        boolean isCourier = false;
        boolean isFarmer = false;
        boolean isCustomer = false;

        for (String auth : authorities) {
            if (auth.equals("ROLE_ADMIN") || auth.equals("ROLE_SUPER_ADMIN") || auth.equals("ROLE_MANAGER")) {
                isAdmin = true;
            }
            if (auth.equals("ROLE_DELIVER") || auth.equals("ROLE_COURIER")) {
                isCourier = true;
            }
            if (auth.equals("ROLE_FARMER")) {
                isFarmer = true;
            }
            if (auth.equals("ROLE_CUSTOMER")) {
                isCustomer = true;
            }
        }

        // Return highest priority role
        if (isAdmin)
            return Role.ADMIN;
        if (isCourier)
            return Role.COURIER;
        if (isFarmer)
            return Role.FARMER;
        if (isCustomer)
            return Role.CUSTOMER;

        return null;
    }

    /**
     * Check if this is a final status (no transitions out).
     */
    public static boolean isFinalStatus(OrderStatus status) {
        return status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED;
    }

    /**
     * Statuses that require payout on transition to COMPLETED.
     */
    public static boolean shouldTriggerPayout(OrderStatus from, OrderStatus to) {
        return from == OrderStatus.DELIVERED && to == OrderStatus.COMPLETED;
    }
}
