package com.internal.agro.controller;

import com.internal.agro.dto.ListingTypeDTO;
import com.internal.agro.service.ListingTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/listing-types")
@RequiredArgsConstructor
public class ListingTypeController {

    private final ListingTypeService listingTypeService;

    @GetMapping
    public List<ListingTypeDTO> getAll() {
        return listingTypeService.getAll();
    }
}
