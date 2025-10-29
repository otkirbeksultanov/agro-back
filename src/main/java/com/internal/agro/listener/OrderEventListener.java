package com.internal.agro.listener;

import com.internal.agro.entity.order.Order;

public interface OrderEventListener {
    void onOrderCreated(Order order);
}
