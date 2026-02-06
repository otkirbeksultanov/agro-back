package com.internal.agro.service.implementations;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.repository.ProductRatingRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.repository.SubOrderRepository;
import com.internal.agro.response.AnalyticsOverviewResponse;
import com.internal.agro.service.AnalyticsService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    @Value("${analytics.url}")
    private String analyticsUrl;

    private final RestTemplate restTemplate;
    private final SubOrderRepository subOrderRepository;
    private final ProductRepository productRepository;
    private final ProductRatingRepository productRatingRepository;
    private final SecurityUtils securityUtils;

    public List<Object> getTopProducts(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/top?farmer_id=" + farmerId;
        ResponseEntity<List<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Object>>() {}
        );
        return response.getBody();
    }

    public List<Object> getTrendingProducts(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/trending?farmer_id=" + farmerId;
        ResponseEntity<List<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Object>>() {}
        );
        return response.getBody();
    }

    public byte[] getTopProductsChart(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/top-chart?farmer_id=" + farmerId;
        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                byte[].class
        );
        return response.getBody();
    }

    public byte[] getTrendingProductsChart(Long farmerId) {
        String url = analyticsUrl + "/analytics/products/trending-chart?farmer_id=" + farmerId;
        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                byte[].class
        );
        return response.getBody();
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsOverviewResponse getAnalyticsOverview() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        Long farmerId = farmer.getId();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
        LocalDateTime startOfPreviousMonth = startOfMonth.minusMonths(1);
        LocalDateTime endOfPreviousMonth = startOfMonth.minusSeconds(1);

        // Get orders for current and previous month
        List<SubOrder> currentMonthOrders = subOrderRepository.findByFarmerIdAndCreatedAtBetween(
                farmerId, startOfMonth, now);
        List<SubOrder> previousMonthOrders = subOrderRepository.findByFarmerIdAndCreatedAtBetween(
                farmerId, startOfPreviousMonth, endOfPreviousMonth);

        // Calculate current month stats
        long totalOrders = currentMonthOrders.size();
        double totalRevenue = currentMonthOrders.stream()
                .mapToDouble(so -> so.getTotalAmount() != null ? so.getTotalAmount() : 0)
                .sum();
        double avgOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0;

        // Previous month stats for comparison
        long prevOrders = previousMonthOrders.size();
        double prevRevenue = previousMonthOrders.stream()
                .mapToDouble(so -> so.getTotalAmount() != null ? so.getTotalAmount() : 0)
                .sum();

        // Calculate changes
        double ordersChange = prevOrders > 0 ? ((double)(totalOrders - prevOrders) / prevOrders) * 100 : 0;
        double revenueChange = prevRevenue > 0 ? ((totalRevenue - prevRevenue) / prevRevenue) * 100 : 0;

        // Total views (sum of product views)
        long totalViews = productRepository.findAllByFarmer(farmer, PageRequest.of(0, 1000))
                .stream()
                .mapToLong(p -> p.getViewsCount() != null ? p.getViewsCount() : 0L)
                .sum();

        // Conversion rate (orders / views * 100)
        double conversionRate = totalViews > 0 ? ((double) totalOrders / totalViews) * 100 : 0;

        // Unique customers
        long uniqueCustomers = subOrderRepository.countUniqueCustomersByFarmerAndPeriod(
                farmerId, startOfMonth, now);
        long prevUniqueCustomers = subOrderRepository.countUniqueCustomersByFarmerAndPeriod(
                farmerId, startOfPreviousMonth, endOfPreviousMonth);
        
        // Return customer rate
        long totalUniqueCustomers = subOrderRepository.countTotalUniqueCustomers(farmerId);
        Set<Long> returningCustomersSet = new HashSet<>();
        Map<Long, Integer> customerOrderCount = new HashMap<>();
        
        for (SubOrder order : subOrderRepository.findAllByFarmer(farmer)) {
            Long customerId = order.getOrder().getCustomer().getId();
            customerOrderCount.merge(customerId, 1, Integer::sum);
        }
        
        long returningCustomers = customerOrderCount.values().stream().filter(c -> c > 1).count();
        double returnCustomerRate = totalUniqueCustomers > 0 
                ? ((double) returningCustomers / totalUniqueCustomers) * 100 : 0;

        // Top trending products
        List<AnalyticsOverviewResponse.TrendingProduct> trendingProducts = buildTrendingProducts(
                currentMonthOrders, previousMonthOrders);

        // Category stats
        List<AnalyticsOverviewResponse.CategoryStat> categoryStats = buildCategoryStats(currentMonthOrders);

        // Peak hours (orders by hour)
        Map<Integer, Long> peakHours = buildPeakHours(currentMonthOrders);

        // Peak days (orders by day of week)
        Map<String, Long> peakDays = buildPeakDays(currentMonthOrders);

        // Average rating
        Double avgRating = productRatingRepository.getAverageRatingByFarmerId(farmerId);

        return AnalyticsOverviewResponse.builder()
                .totalViews(totalViews)
                .viewsChange(revenueChange) // Using revenue change as proxy
                .conversionRate(Math.round(conversionRate * 10.0) / 10.0)
                .conversionChange(ordersChange)
                .averageOrderValue((long) avgOrderValue)
                .aovChange(revenueChange > 0 ? revenueChange / 2 : revenueChange) // Approximation
                .returnCustomerRate(Math.round(returnCustomerRate * 10.0) / 10.0)
                .returnChange(prevUniqueCustomers > 0 
                        ? ((double)(uniqueCustomers - prevUniqueCustomers) / prevUniqueCustomers) * 100 : 0)
                .trendingProducts(trendingProducts)
                .categoryStats(categoryStats)
                .peakHours(peakHours)
                .peakDays(peakDays)
                .build();
    }

    private List<AnalyticsOverviewResponse.TrendingProduct> buildTrendingProducts(
            List<SubOrder> currentOrders, List<SubOrder> previousOrders) {
        
        // Aggregate product sales from current month
        Map<Long, ProductStats> productStatsMap = new HashMap<>();
        
        for (SubOrder order : currentOrders) {
            if (order.getItems() == null) continue;
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                if (product == null) continue;
                
                productStatsMap.computeIfAbsent(product.getId(), k -> new ProductStats(product))
                        .addSale(item.getQuantity(), item.getSubtotal() != null ? item.getSubtotal().longValue() : 0L);
            }
        }

        // Calculate previous month stats for trend
        Map<Long, Long> prevProductRevenue = new HashMap<>();
        for (SubOrder order : previousOrders) {
            if (order.getItems() == null) continue;
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() == null) continue;
                prevProductRevenue.merge(item.getProduct().getId(), 
                        item.getSubtotal() != null ? item.getSubtotal().longValue() : 0L, Long::sum);
            }
        }

        // Sort by orders count and take top 5
        return productStatsMap.values().stream()
                .sorted((a, b) -> Long.compare(b.orders, a.orders))
                .limit(5)
                .map(stats -> {
                    Long prevRev = prevProductRevenue.getOrDefault(stats.product.getId(), 0L);
                    double trend = prevRev > 0 ? ((double)(stats.revenue - prevRev) / prevRev) * 100 : 0;
                    
                    String imageUrl = null;
                    if (stats.product.getImages() != null && !stats.product.getImages().isEmpty()) {
                        imageUrl = stats.product.getImages().stream()
                                .filter(ProductImage::getIsPrimary)
                                .findFirst()
                                .map(ProductImage::getUrl)
                                .orElse(stats.product.getImages().get(0).getUrl());
                    }
                    
                    return AnalyticsOverviewResponse.TrendingProduct.builder()
                            .id(stats.product.getId())
                            .title(stats.product.getTitle())
                            .slug(stats.product.getSlug())
                            .image(imageUrl)
                            .views(stats.product.getViewsCount() != null ? stats.product.getViewsCount().longValue() : 0L)
                            .orders(stats.orders)
                            .revenue(stats.revenue)
                            .trend(Math.round(trend * 10.0) / 10.0)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<AnalyticsOverviewResponse.CategoryStat> buildCategoryStats(List<SubOrder> orders) {
        Map<Long, CategoryStats> categoryStatsMap = new HashMap<>();
        double totalRevenue = 0;

        for (SubOrder order : orders) {
            if (order.getItems() == null) continue;
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                if (product == null || product.getCategories() == null || product.getCategories().isEmpty()) continue;
                
                // Take first category
                var category = product.getCategories().iterator().next();
                long itemRevenue = item.getSubtotal() != null ? item.getSubtotal().longValue() : 0L;
                totalRevenue += itemRevenue;
                
                categoryStatsMap.computeIfAbsent(category.getId(), 
                        k -> new CategoryStats(category.getId(), category.getName()))
                        .addOrder(product.getId(), itemRevenue);
            }
        }

        final double finalTotalRevenue = totalRevenue;
        
        return categoryStatsMap.values().stream()
                .sorted((a, b) -> Long.compare(b.revenue, a.revenue))
                .limit(5)
                .map(stats -> AnalyticsOverviewResponse.CategoryStat.builder()
                        .categoryId(stats.categoryId)
                        .categoryName(stats.categoryName)
                        .productCount(stats.products.size())
                        .orderCount(stats.orderCount)
                        .revenue(stats.revenue)
                        .percentage(finalTotalRevenue > 0 
                                ? Math.round((stats.revenue / finalTotalRevenue) * 1000.0) / 10.0 : 0)
                        .build())
                .collect(Collectors.toList());
    }

    private Map<Integer, Long> buildPeakHours(List<SubOrder> orders) {
        Map<Integer, Long> hourCounts = new HashMap<>();
        for (int i = 8; i <= 22; i++) {
            hourCounts.put(i, 0L);
        }
        
        for (SubOrder order : orders) {
            if (order.getCreatedAt() != null) {
                int hour = order.getCreatedAt().getHour();
                if (hour >= 8 && hour <= 22) {
                    hourCounts.merge(hour, 1L, Long::sum);
                }
            }
        }
        
        return hourCounts;
    }

    private Map<String, Long> buildPeakDays(List<SubOrder> orders) {
        Map<DayOfWeek, Long> dayCounts = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            dayCounts.put(day, 0L);
        }
        
        for (SubOrder order : orders) {
            if (order.getCreatedAt() != null) {
                DayOfWeek day = order.getCreatedAt().getDayOfWeek();
                dayCounts.merge(day, 1L, Long::sum);
            }
        }
        
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("Пн", dayCounts.get(DayOfWeek.MONDAY));
        result.put("Вт", dayCounts.get(DayOfWeek.TUESDAY));
        result.put("Ср", dayCounts.get(DayOfWeek.WEDNESDAY));
        result.put("Чт", dayCounts.get(DayOfWeek.THURSDAY));
        result.put("Пт", dayCounts.get(DayOfWeek.FRIDAY));
        result.put("Сб", dayCounts.get(DayOfWeek.SATURDAY));
        result.put("Вс", dayCounts.get(DayOfWeek.SUNDAY));
        
        return result;
    }

    // Helper class for product stats aggregation
    private static class ProductStats {
        Product product;
        long orders = 0;
        long revenue = 0;

        ProductStats(Product product) {
            this.product = product;
        }

        void addSale(int quantity, long amount) {
            this.orders += quantity;
            this.revenue += amount;
        }
    }

    // Helper class for category stats aggregation
    private static class CategoryStats {
        Long categoryId;
        String categoryName;
        Set<Long> products = new HashSet<>();
        long orderCount = 0;
        long revenue = 0;

        CategoryStats(Long categoryId, String categoryName) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
        }

        void addOrder(Long productId, long amount) {
            products.add(productId);
            orderCount++;
            revenue += amount;
        }
    }
}
