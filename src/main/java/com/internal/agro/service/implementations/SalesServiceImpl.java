package com.internal.agro.service.implementations;
import com.internal.agro.dto.SalesDataDTO;
import com.internal.agro.dto.TotalMetricsDTO;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.repository.SubOrderRepository;
import com.internal.agro.service.SalesService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesServiceImpl implements SalesService {

    private final SubOrderRepository subOrderRepository;
    private final SecurityUtils securityUtils;

    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("HH:00");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("EEE");
    private static final String[] WEEK_DAYS = {"Пон", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
    private static final String[] MONTHS = {"Янв", "Фев", "Мар", "Апр", "Май", "Июн",
            "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек"};

    @Override
    public SalesDataDTO getSalesData(String period) {

        Long farmerId = securityUtils.getCurrentFarmer().getId();

        return switch (period.toLowerCase()) {
            case "daily" -> getDailySales(farmerId);
            case "weekly" -> getWeeklySales(farmerId);
            case "monthly" -> getMonthlySales(farmerId);
            case "yearly" -> getYearlySales(farmerId);
            default -> throw new IllegalArgumentException("Invalid period. Must be: daily, weekly, monthly, yearly");
        };
    }

    private SalesDataDTO getDailySales(Long farmerId) {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        Map<Integer, Double> hourlySales = subOrderRepository
                .findByFarmerIdAndCreatedAtBetween(farmerId, startOfDay, endOfDay)
                .stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().getHour(),
                        Collectors.summingDouble(SubOrder::getTotalAmount)
                ));

        List<Double> data = new ArrayList<>(24);
        List<String> labels = new ArrayList<>(24);

        for (int hour = 0; hour < 24; hour++) {
            labels.add(String.format("%02d:00", hour));
            data.add(hourlySales.getOrDefault(hour, 0.0));
        }

        return new SalesDataDTO(labels, data);
    }

    private SalesDataDTO getWeeklySales(Long farmerId) {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = today.with(DayOfWeek.SUNDAY);

        Map<DayOfWeek, Double> dailySales = subOrderRepository
                .findByFarmerIdAndCreatedAtBetween(
                        farmerId,
                        startOfWeek.atStartOfDay(),
                        endOfWeek.plusDays(1).atStartOfDay()
                )
                .stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().getDayOfWeek(),
                        Collectors.summingDouble(SubOrder::getTotalAmount)
                ));

        List<Double> data = new ArrayList<>(7);
        List<String> labels = Arrays.asList(WEEK_DAYS);

        for (int i = 0; i < 7; i++) {
            DayOfWeek day = DayOfWeek.of(i == 6 ? 1 : i + 2);
            data.add(dailySales.getOrDefault(day, 0.0));
        }

        return new SalesDataDTO(labels, data);
    }

    private SalesDataDTO getMonthlySales(Long farmerId) {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());

        List<SubOrder> orders = subOrderRepository.findByFarmerIdAndCreatedAtBetween(
                farmerId,
                startOfMonth.atStartOfDay(),
                endOfMonth.plusDays(1).atStartOfDay()
        );

        Map<Integer, Double> weeklySales = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> getWeekOfMonth(order.getCreatedAt()),
                        Collectors.summingDouble(SubOrder::getTotalAmount)
                ));

        int weeksInMonth = getWeeksInMonth(startOfMonth, endOfMonth);

        List<Double> data = new ArrayList<>(weeksInMonth);
        List<String> labels = new ArrayList<>(weeksInMonth);

        for (int week = 1; week <= weeksInMonth; week++) {
            labels.add(week + " неделя");
            data.add(weeklySales.getOrDefault(week, 0.0));
        }

        return new SalesDataDTO(labels, data);
    }

    private SalesDataDTO getYearlySales(Long farmerId) {
        LocalDate today = LocalDate.now();
        LocalDate startOfYear = today.with(TemporalAdjusters.firstDayOfYear());
        LocalDate endOfYear = today.with(TemporalAdjusters.lastDayOfYear());

        Map<Integer, Double> monthlySales = subOrderRepository
                .findByFarmerIdAndCreatedAtBetween(
                        farmerId,
                        startOfYear.atStartOfDay(),
                        endOfYear.plusDays(1).atStartOfDay()
                )
                .stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().getMonthValue(),
                        Collectors.summingDouble(SubOrder::getTotalAmount)
                ));

        List<Double> data = new ArrayList<>(12);
        List<String> labels = Arrays.asList(MONTHS);

        for (int month = 1; month <= 12; month++) {
            data.add(monthlySales.getOrDefault(month, 0.0));
        }

        return new SalesDataDTO(labels, data);
    }

    private int getWeekOfMonth(LocalDateTime dateTime) {
        LocalDate date = dateTime.toLocalDate();
        LocalDate firstDayOfMonth = date.with(TemporalAdjusters.firstDayOfMonth());
        DayOfWeek firstDayOfWeek = firstDayOfMonth.getDayOfWeek();

        int dayOfMonth = date.getDayOfMonth();
        int weekOfMonth = (dayOfMonth + firstDayOfWeek.getValue() - 2) / 7 + 1;

        return weekOfMonth;
    }

    private int getWeeksInMonth(LocalDate startOfMonth, LocalDate endOfMonth) {
        int daysInMonth = endOfMonth.getDayOfMonth();
        DayOfWeek firstDayOfWeek = startOfMonth.getDayOfWeek();

        return (int) Math.ceil((daysInMonth + firstDayOfWeek.getValue() - 1) / 7.0);
    }
}
