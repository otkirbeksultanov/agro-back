package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerSettingsDTO;
import com.internal.agro.entity.farmer.FarmerSettings;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FarmerSettingsMapper {

    FarmerSettingsDTO toDto(FarmerSettings entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(FarmerSettingsDTO dto, @MappingTarget FarmerSettings entity);

    @AfterMapping
    default void handleEmptyCollections(FarmerSettingsDTO dto, @MappingTarget FarmerSettings entity) {
        if (dto.getNotificationEvents() != null) {
            entity.getNotificationEvents().clear();
            entity.getNotificationEvents().addAll(dto.getNotificationEvents());
        }

        if (dto.getNotificationChannels() != null) {
            entity.getNotificationChannels().clear();
            entity.getNotificationChannels().addAll(dto.getNotificationChannels());
        }
    }
}
