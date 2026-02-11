package com.internal.agro.service.implementations;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.dto.ProductTypeDTO;
import com.internal.agro.mapper.AttributeDefinitionMapper;
import com.internal.agro.repository.AttributeDefinitionRepository;
import com.internal.agro.repository.ProductTypeRepository;
import com.internal.agro.service.ProductTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductTypeServiceImpl implements ProductTypeService {

    private final ProductTypeRepository productTypeRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final AttributeDefinitionMapper attributeDefinitionMapper;

    @Override
    public List<ProductTypeDTO> getAll() {
        return productTypeRepository.findAll().stream()
                .map(pt -> ProductTypeDTO.builder()
                        .id(pt.getId())
                        .code(pt.getCode())
                        .name(pt.getName())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<AttributeDefinitionDTO> getAttributesByProductTypeId(Long productTypeId) {
        return attributeDefinitionRepository.findByProductTypeId(productTypeId).stream()
                .map(attributeDefinitionMapper::toDTO)
                .collect(Collectors.toList());
    }
}
