package com.internal.agro.mapper;

import com.internal.agro.dto.CustomerInfoDto;
import com.internal.agro.dto.FarmerInfoDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.response.order.SubOrderResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface SubOrderMapper {

    @Mapping(target = "orderCreatedAt", source = "order.createdAt")
    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "farmer", source = "farmer")
    @Mapping(target = "items", source = "items")
    SubOrderResponse toResponse(SubOrder subOrder);

    List<SubOrderResponse> toResponseList(List<SubOrder> subOrders);

    default FarmerInfoDto mapFarmer(FarmerProfile farmer) {
        if (farmer == null) {
            return null;
        }
        return FarmerInfoDto.builder()
                .id(farmer.getId())
                .farmName(farmer.getFarmName())
                .officialContactFio(farmer.getOfficialContactFio())
                .contactEmail(farmer.getContactEmail())
                .contactPhone(farmer.getContactPhone())
                .build();
    }

    @AfterMapping
    default void setCustomerInfo(SubOrder subOrder, @MappingTarget SubOrderResponse response) {
        if (subOrder.getOrder() != null && subOrder.getOrder().getCustomer() != null) {
            response.setCustomer(mapCustomerProfile(subOrder.getOrder().getCustomer()));
        }
    }

    default CustomerInfoDto mapCustomerProfile(CustomerProfile customer) {
        if (customer == null) {
            return null;
        }
        return new CustomerInfoDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhone(),
                customer.getAvatarUrl()
        );
    }
}
