package com.internal.agro.mapper;

import com.internal.agro.entity.product.ProductLogistics;
import com.internal.agro.request.ProductLogisticsRequest;
import com.internal.agro.response.ProductLogisticsResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ProductLogisticsMapper {

    ProductLogisticsMapper INSTANCE = Mappers.getMapper(ProductLogisticsMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductLogistics toEntity(ProductLogisticsRequest request);

    ProductLogisticsResponse toResponse(ProductLogistics entity);
}

