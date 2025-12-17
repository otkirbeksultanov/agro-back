package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.FarmerDeliveryOptions;
import com.internal.agro.entity.farmer.FarmerFinanceSettings;
import com.internal.agro.entity.farmer.FarmerNotificationSettings;
import com.internal.agro.entity.farmer.FarmerSettings;
import com.internal.agro.request.farmer.FarmerDeliveryOptionsRequest;
import com.internal.agro.request.farmer.FarmerFinanceSettingsRequest;
import com.internal.agro.request.farmer.FarmerNotificationSettingsRequest;
import com.internal.agro.response.farmer.FarmerDeliveryOptionsResponse;
import com.internal.agro.response.farmer.FarmerFinanceSettingsResponse;
import com.internal.agro.response.farmer.FarmerNotificationSettingsResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FarmerSettingsMapper {

    FarmerDeliveryOptionsResponse toDeliveryResponse(FarmerDeliveryOptions entity);

    FarmerNotificationSettingsResponse toNotificationResponse(FarmerNotificationSettings entity);

    FarmerFinanceSettingsResponse toFinanceResponse(FarmerFinanceSettings entity);

    void updateDeliveryFromRequest(FarmerDeliveryOptionsRequest req, @MappingTarget FarmerDeliveryOptions entity);

    void updateNotificationFromRequest(FarmerNotificationSettingsRequest req, @MappingTarget FarmerNotificationSettings entity);

    void updateFinanceFromRequest(FarmerFinanceSettingsRequest req, @MappingTarget FarmerFinanceSettings entity);
}
