package com.internal.agro.scheduler;

import com.internal.agro.entity.order.OrderStatus;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.repository.SubOrderRepository;
import com.internal.agro.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled task to auto-complete orders after dispute window (24 hours).
 * When orders are DELIVERED for more than 24 hours and no disputes,
 * they automatically transition to COMPLETED and trigger payout.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCompletionScheduler {

    private final SubOrderRepository subOrderRepository;
    private final OrderService orderService;

    // Dispute window in hours
    private static final int DISPUTE_WINDOW_HOURS = 24;

    /**
     * Run every hour to check for orders ready to complete.
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void autoCompleteDeliveredOrders() {
        log.info("Running auto-complete scheduler for delivered orders...");

        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(DISPUTE_WINDOW_HOURS);

        // Find all suborders that are DELIVERED and delivered more than 24h ago
        List<SubOrder> deliveredSubOrders = subOrderRepository.findByStatus(OrderStatus.DELIVERED);

        int completedCount = 0;
        for (SubOrder subOrder : deliveredSubOrders) {
            // Check if updatedAt is older than dispute window
            LocalDateTime deliveredAt = subOrder.getUpdatedAt();
            if (deliveredAt == null) {
                deliveredAt = subOrder.getCreatedAt();
            }

            if (deliveredAt != null && deliveredAt.isBefore(cutoffTime)) {
                try {
                    // Use SYSTEM role through direct completion
                    completeSubOrderAsSystem(subOrder);
                    completedCount++;
                    log.info("Auto-completed suborder {} after dispute window", subOrder.getId());
                } catch (Exception e) {
                    log.error("Failed to auto-complete suborder {}: {}", subOrder.getId(), e.getMessage());
                }
            }
        }

        if (completedCount > 0) {
            log.info("Auto-completed {} orders after dispute window", completedCount);
        }
    }

    /**
     * Complete suborder as SYSTEM (bypasses role check).
     */
    private void completeSubOrderAsSystem(SubOrder subOrder) {
        // Directly call the internal completion method
        orderService.completeSubOrder(subOrder.getId());
    }
}
