package com.internal.agro.service.implementations;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerAddress;
import com.internal.agro.entity.farmer.FarmerDeliveryOptions;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.AddressRepository;
import com.internal.agro.repository.CartRepository;
import com.internal.agro.response.order.CartDeliveryInfoResponse;
import com.internal.agro.response.order.DeliveryOptionResponse;
import com.internal.agro.util.DistanceUtils;
import com.internal.agro.util.FarmerSettingsFacade;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryCalculationService {

    private static final double LOCAL_DELIVERY_PRICE = 500.0;
    private static final double EXPRESS_DELIVERY_PRICE = 800.0;
    private static final double INTERCITY_DELIVERY_PRICE = 1500.0;
    private static final double FARMER_DELIVERY_THRESHOLD_KM = 30.0;

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final SecurityUtils securityUtils;
    private final FarmerSettingsFacade farmerSettingsFacade;

    @Transactional(readOnly = true)
    public List<CartDeliveryInfoResponse> calculateDeliveryOptions(Long addressId) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        Cart cart = cartRepository.findByCustomerAndStatus(customer, CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Active cart not found"));

        Address address = addressRepository.findById(addressId)
                .filter(a -> a.getCustomerProfile().equals(customer))
                .orElseThrow(() -> new RuntimeException("Invalid address"));

        // Group cart items by farmer
        Map<FarmerProfile, List<CartItem>> itemsByFarmer = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getFarmer()));

        List<CartDeliveryInfoResponse> result = new ArrayList<>();

        for (Map.Entry<FarmerProfile, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            FarmerProfile farmer = entry.getKey();
            List<CartItem> items = entry.getValue();

            boolean hasPerishable = items.stream()
                    .anyMatch(i -> Boolean.TRUE.equals(i.getProduct().getIsPerishable()));

            FarmerAddress farmerAddress = farmer.getAddress();
            Double distanceKm = null;

            // Calculate distance
            if (farmerAddress != null && farmerAddress.getLatitude() != null && farmerAddress.getLongitude() != null
                    && address.getLatitude() != null && address.getLongitude() != null) {
                distanceKm = DistanceUtils.calculateDistance(
                        farmerAddress.getLatitude(), farmerAddress.getLongitude(),
                        Double.parseDouble(address.getLatitude()),
                        Double.parseDouble(address.getLongitude()));
            }

            String farmerCity = farmerAddress != null ? farmerAddress.getCity() : null;
            String customerCity = address.getCity();
            boolean isSameCity = farmerCity != null && customerCity != null
                    && farmerCity.trim().equalsIgnoreCase(customerCity.trim());

            FarmerDeliveryOptions farmerDelivery = farmerSettingsFacade.delivery(farmer.getId());

            List<DeliveryOptionResponse> options = new ArrayList<>();
            List<String> warnings = new ArrayList<>();

            // 1. Pickup from farmer
            if (Boolean.TRUE.equals(farmerDelivery.getPickupFromFarm())) {
                options.add(DeliveryOptionResponse.builder()
                        .type("PICKUP")
                        .label("Самовывоз с фермы")
                        .description("Заберите товар самостоятельно")
                        .price(0.0)
                        .available(true)
                        .build());
            }

            // 2. Farmer's own delivery (local courier)
            if (Boolean.TRUE.equals(farmerDelivery.getLocalCourier())) {
                double maxDist = farmerDelivery.getMaxDeliveryDistanceKm() != null
                        ? farmerDelivery.getMaxDeliveryDistanceKm() : FARMER_DELIVERY_THRESHOLD_KM;
                boolean withinRange = distanceKm != null && distanceKm <= maxDist;

                options.add(DeliveryOptionResponse.builder()
                        .type("LOCAL")
                        .label("Доставка от фермера")
                        .description(withinRange
                                ? String.format("Фермер доставит к вам (%.1f км)", distanceKm)
                                : String.format("Вне зоны доставки фермера (%.1f км / макс %.0f км)", distanceKm != null ? distanceKm : 0, maxDist))
                        .price(LOCAL_DELIVERY_PRICE)
                        .available(withinRange)
                        .build());
            }

            // 3. Sorting center (EXPRESS / hub delivery)
            if (Boolean.TRUE.equals(farmerDelivery.getHubDelivery())) {
                options.add(DeliveryOptionResponse.builder()
                        .type("EXPRESS")
                        .label("Сортировочный центр")
                        .description("Доставка через сортировочный центр маркетплейса")
                        .price(EXPRESS_DELIVERY_PRICE)
                        .available(true)
                        .build());
            }

            // 4. Intercity
            if (Boolean.TRUE.equals(farmerDelivery.getIntercity()) && !hasPerishable) {
                options.add(DeliveryOptionResponse.builder()
                        .type("INTERCITY")
                        .label("Межгородская доставка")
                        .description(!isSameCity ? "Доставка в ваш город" : "Доступна, но вы в том же городе")
                        .price(INTERCITY_DELIVERY_PRICE)
                        .available(!isSameCity || true) // available even same city
                        .build());
            }

            // Perishable warnings
            if (hasPerishable && !isSameCity) {
                List<String> perishableNames = items.stream()
                        .filter(i -> Boolean.TRUE.equals(i.getProduct().getIsPerishable()))
                        .map(i -> i.getProduct().getTitle())
                        .collect(Collectors.toList());

                warnings.add(String.format(
                        "Скоропортящиеся товары (%s) не могут быть доставлены в г. %s. " +
                        "Пожалуйста, удалите их из корзины или выберите адрес в г. %s.",
                        String.join(", ", perishableNames),
                        customerCity != null ? customerCity : "другой город",
                        farmerCity != null ? farmerCity : "фермера"));
            }

            result.add(CartDeliveryInfoResponse.builder()
                    .farmerId(farmer.getId())
                    .farmerName(farmer.getFarmName())
                    .farmerCity(farmerCity)
                    .distanceKm(distanceKm)
                    .hasPerishable(hasPerishable)
                    .deliveryOptions(options)
                    .perishableWarnings(warnings)
                    .build());
        }

        return result;
    }
}
