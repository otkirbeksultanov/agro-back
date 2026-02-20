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
        // Common start
        addTransition(OrderStatus.CREATED, OrderStatus.PROCESSING, Role.FARMER);
        addTransition(OrderStatus.CREATED, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN, Role.CUSTOMER);

        // WAITING_FOR_HARVEST (Pre-order flow)
        addTransition(OrderStatus.WAITING_FOR_HARVEST, OrderStatus.CREATED, Role.FARMER);
        addTransition(OrderStatus.WAITING_FOR_HARVEST, OrderStatus.PROCESSING, Role.FARMER);
        addTransition(OrderStatus.WAITING_FOR_HARVEST, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN, Role.CUSTOMER);

        // PROCESSING → SHIPPED (HUB Delivery)
        addTransition(OrderStatus.PROCESSING, OrderStatus.SHIPPED, Role.FARMER);
        // PROCESSING → IN_TRANSIT (LOCAL Delivery - Farmer is courier)
        addTransition(OrderStatus.PROCESSING, OrderStatus.IN_TRANSIT, Role.FARMER);
        // PROCESSING → READY_FOR_PICKUP (PICKUP Delivery)
        addTransition(OrderStatus.PROCESSING, OrderStatus.READY_FOR_PICKUP, Role.FARMER);
        addTransition(OrderStatus.PROCESSING, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN);

        // SHIPPED → IN_SORTING_CENTER (HUB Delivery - Admin/System accepts)
        addTransition(OrderStatus.SHIPPED, OrderStatus.IN_SORTING_CENTER, Role.ADMIN, Role.SYSTEM);
        addTransition(OrderStatus.SHIPPED, OrderStatus.CANCELLED, Role.ADMIN, Role.FARMER);

        // READY_FOR_PICKUP → DELIVERED (PICKUP Delivery - Client came and took it)
        addTransition(OrderStatus.READY_FOR_PICKUP, OrderStatus.DELIVERED, Role.FARMER, Role.ADMIN);
        addTransition(OrderStatus.READY_FOR_PICKUP, OrderStatus.CANCELLED, Role.FARMER, Role.ADMIN);

        // IN_SORTING_CENTER → IN_TRANSIT (HUB Delivery - Courier accepts)
        addTransition(OrderStatus.IN_SORTING_CENTER, OrderStatus.IN_TRANSIT, Role.COURIER);
        addTransition(OrderStatus.IN_SORTING_CENTER, OrderStatus.CANCELLED, Role.ADMIN);

        // IN_TRANSIT → DELIVERED (Courier or Farmer delivering)
        addTransition(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED, Role.COURIER, Role.FARMER);
        addTransition(OrderStatus.IN_TRANSIT, OrderStatus.CANCELLED, Role.ADMIN);

        // DELIVERED → COMPLETED
        addTransition(OrderStatus.DELIVERED, OrderStatus.COMPLETED, Role.SYSTEM, Role.ADMIN, Role.FARMER);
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
     * Check if ANY of the user's roles can transition from one status to another.
     * This allows users with multiple roles (e.g., FARMER+ADMIN+CUSTOMER) to use
     * any of their roles' permissions.
     */
    public static boolean canTransitionWithAnyRole(OrderStatus from, OrderStatus to, Set<Role> roles) {
        for (Role role : roles) {
            if (canTransition(from, to, role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get ALL roles from Spring Security authorities.
     * Returns a set of all roles the user has.
     */
    public static Set<Role> getRolesFromAuthorities(Collection<String> authorities) {
        Set<Role> roles = new HashSet<>();

        for (String auth : authorities) {
            if (auth.equals("ROLE_ADMIN") || auth.equals("ROLE_SUPER_ADMIN") || auth.equals("ROLE_MANAGER")) {
                roles.add(Role.ADMIN);
            }
            if (auth.equals("ROLE_DELIVER") || auth.equals("ROLE_COURIER")) {
                roles.add(Role.COURIER);
            }
            if (auth.equals("ROLE_FARMER")) {
                roles.add(Role.FARMER);
            }
            if (auth.equals("ROLE_CUSTOMER")) {
                roles.add(Role.CUSTOMER);
            }
        }

        return roles;
    }

    /**
     * @deprecated Use getRolesFromAuthorities instead
     *             Kept for backwards compatibility, returns first matching role.
     */
    @Deprecated
    public static Role getRoleFromAuthorities(Collection<String> authorities) {
        Set<Role> roles = getRolesFromAuthorities(authorities);
        // Return in priority order for backwards compat
        if (roles.contains(Role.ADMIN))
            return Role.ADMIN;
        if (roles.contains(Role.COURIER))
            return Role.COURIER;
        if (roles.contains(Role.FARMER))
            return Role.FARMER;
        if (roles.contains(Role.CUSTOMER))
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
