package com.internal.agro.mapper;

import com.internal.agro.dto.OrderShortDto;
import com.internal.agro.dto.ReturnRequestDto;
import com.internal.agro.entity.order.ReturnRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CustomerProfileMapper.class})
public interface ReturnRequestMapper {

    ReturnRequestDto toDto(ReturnRequest entity);

    List<ReturnRequestDto> toDtoList(List<ReturnRequest> entities);

    default OrderShortDto mapOrder(com.internal.agro.entity.order.Order order) {
        if (order == null) return null;
        return OrderShortDto.builder().id(order.getId()).build();
    }
}
