package com.internal.agro.service.implementations;

import com.internal.agro.dto.ListingTypeDTO;
import com.internal.agro.repository.ListingTypeRepository;
import com.internal.agro.service.ListingTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ListingTypeServiceImpl implements ListingTypeService {

    private final ListingTypeRepository listingTypeRepository;

    @Override
    public List<ListingTypeDTO> getAll() {
        return listingTypeRepository.findAll().stream()
                .map(lt -> ListingTypeDTO.builder()
                        .id(lt.getId())
                        .code(lt.getCode())
                        .name(lt.getName())
                        .build())
                .collect(Collectors.toList());
    }
}
