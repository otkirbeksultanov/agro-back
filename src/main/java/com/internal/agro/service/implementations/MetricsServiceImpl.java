package com.internal.agro.service.implementations;

import com.internal.agro.dto.MetricsWithChangeDTO;
import com.internal.agro.dto.TotalMetricsDTO;
import com.internal.agro.repository.SubOrderRepository;
import com.internal.agro.service.MetricsService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetricsServiceImpl implements MetricsService {

    private final SubOrderRepository subOrderRepository;
    private final SecurityUtils securityUtils;

    @Override
    public TotalMetricsDTO getTotalMetrics() {
        Long farmerId = securityUtils.getCurrentFarmer().getId();

        Long totalCustomers = subOrderRepository.countTotalUniqueCustomers(farmerId);
        Long totalOrderedItems = subOrderRepository.sumTotalOrderedItems(farmerId);
        Double totalSalesAmount = subOrderRepository.getTotalSalesAmount(farmerId);
        Long totalOrders = subOrderRepository.countTotalOrders(farmerId);

        return new TotalMetricsDTO(
                totalCustomers != null ? totalCustomers : 0,
                totalOrderedItems != null ? totalOrderedItems : 0,
                totalSalesAmount != null ? totalSalesAmount : 0.0,
                totalOrders != null ? totalOrders : 0
        );
    }

    @Override
    public MetricsWithChangeDTO getMetricsWithChange(String periodType) {
        Long farmerId = securityUtils.getCurrentFarmer().getId();

        if (!periodType.equals("weekly") && !periodType.equals("monthly")) {
            throw new IllegalArgumentException("periodType must be 'weekly' or 'monthly'");
        }

        if (periodType.equals("weekly")) {
            return getWeeklyMetricsWithChange(farmerId);
        } else {
            return getMonthlyMetricsWithChange(farmerId);
        }
    }

    private MetricsWithChangeDTO getWeeklyMetricsWithChange(Long farmerId) {
        LocalDate today = LocalDate.now();

        LocalDate startOfCurrentWeek = today.with(DayOfWeek.MONDAY);
        LocalDate endOfCurrentWeek = today.with(DayOfWeek.SUNDAY);

        LocalDate startOfPreviousWeek = startOfCurrentWeek.minusWeeks(1);
        LocalDate endOfPreviousWeek = endOfCurrentWeek.minusWeeks(1);

        PeriodMetrics currentWeek = getPeriodMetrics(
                farmerId,
                startOfCurrentWeek.atStartOfDay(),
                endOfCurrentWeek.atTime(23, 59, 59)
        );

        PeriodMetrics previousWeek = getPeriodMetrics(
                farmerId,
                startOfPreviousWeek.atStartOfDay(),
                endOfPreviousWeek.atTime(23, 59, 59)
        );

        double customersChangePercent = calculateChangePercent(
                currentWeek.customers, previousWeek.customers);
        double itemsChangePercent = calculateChangePercent(
                currentWeek.orderedItems, previousWeek.orderedItems);
        double salesChangePercent = calculateChangePercent(
                currentWeek.salesAmount, previousWeek.salesAmount);
        double ordersChangePercent = calculateChangePercent(
                currentWeek.orders, previousWeek.orders);

        return new MetricsWithChangeDTO(
                currentWeek.customers,
                currentWeek.orderedItems,
                currentWeek.salesAmount,
                currentWeek.orders,
                customersChangePercent,
                itemsChangePercent,
                salesChangePercent,
                ordersChangePercent,
                "weekly"
        );
    }

    private MetricsWithChangeDTO getMonthlyMetricsWithChange(Long farmerId) {
        LocalDate today = LocalDate.now();

        LocalDate startOfCurrentMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfCurrentMonth = today.with(TemporalAdjusters.lastDayOfMonth());

        LocalDate startOfPreviousMonth = startOfCurrentMonth.minusMonths(1);
        LocalDate endOfPreviousMonth = endOfCurrentMonth.minusMonths(1);

        PeriodMetrics currentMonth = getPeriodMetrics(
                farmerId,
                startOfCurrentMonth.atStartOfDay(),
                endOfCurrentMonth.atTime(23, 59, 59)
        );

        PeriodMetrics previousMonth = getPeriodMetrics(
                farmerId,
                startOfPreviousMonth.atStartOfDay(),
                endOfPreviousMonth.atTime(23, 59, 59)
        );

        double customersChangePercent = calculateChangePercent(
                currentMonth.customers, previousMonth.customers);
        double itemsChangePercent = calculateChangePercent(
                currentMonth.orderedItems, previousMonth.orderedItems);
        double salesChangePercent = calculateChangePercent(
                currentMonth.salesAmount, previousMonth.salesAmount);
        double ordersChangePercent = calculateChangePercent(
                currentMonth.orders, previousMonth.orders);

        return new MetricsWithChangeDTO(
                currentMonth.customers,
                currentMonth.orderedItems,
                currentMonth.salesAmount,
                currentMonth.orders,
                customersChangePercent,
                itemsChangePercent,
                salesChangePercent,
                ordersChangePercent,
                "monthly"
        );
    }

    private PeriodMetrics getPeriodMetrics(Long farmerId, LocalDateTime start, LocalDateTime end) {
        Long customers = subOrderRepository.countUniqueCustomersByFarmerAndPeriod(farmerId, start, end);

        Long orderedItems = subOrderRepository.sumOrderedItemsByFarmerAndPeriod(farmerId, start, end);

        Double salesAmount = subOrderRepository.getSalesAmountByPeriod(farmerId, start, end);

        Long orders = subOrderRepository.countOrdersByPeriod(farmerId, start, end);

        return new PeriodMetrics(
                Optional.ofNullable(customers).orElse(0L),
                Optional.ofNullable(orderedItems).orElse(0L),
                Optional.ofNullable(salesAmount).orElse(0.0),
                Optional.ofNullable(orders).orElse(0L)
        );
    }

    private double calculateChangePercent(double current, double previous) {
        if (previous == 0) {
            return current == 0 ? 0 : 100;
        }
        return ((current - previous) / previous) * 100;
    }

    private static class PeriodMetrics {
        long customers;
        long orderedItems;
        double salesAmount;
        long orders;

        PeriodMetrics(long customers, long orderedItems, double salesAmount, long orders) {
            this.customers = customers;
            this.orderedItems = orderedItems;
            this.salesAmount = salesAmount;
            this.orders = orders;
        }
    }
}
