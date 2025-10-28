package com.internal.agro.mapper;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.entity.product.AttributeDefinition;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface AttributeDefinitionMapper {

    AttributeDefinitionMapper INSTANCE = Mappers.getMapper(AttributeDefinitionMapper.class);

    AttributeDefinitionDTO toDTO(AttributeDefinition entity);

    AttributeDefinition toEntity(AttributeDefinitionDTO dto);

    List<AttributeDefinitionDTO> toDTOList(List<AttributeDefinition> entities);

    List<AttributeDefinition> toEntityList(List<AttributeDefinitionDTO> dtos);

    List<AttributeDefinitionDTO> toDTOListFromSet(Set<AttributeDefinition> entities);
}

