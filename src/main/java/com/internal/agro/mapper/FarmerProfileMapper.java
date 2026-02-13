package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mapper(componentModel = "spring", uses = {FarmerAddressMapper.class})
public interface FarmerProfileMapper {

    @Mapping(target = "qualityDocsPath", source = "qualityDocsPath", qualifiedByName = "stringToList")
    @Mapping(target = "gallery", source = "gallery", qualifiedByName = "stringToList")
    @Mapping(target = "memberSince", source = "createdAt", dateFormat = "dd.MM.yyyy")
    FarmerProfileDto toDto(FarmerProfile entity);

    @Mapping(target = "qualityDocsPath", source = "qualityDocsPath", qualifiedByName = "listToString")
    @Mapping(target = "gallery", source = "gallery", qualifiedByName = "listToString")
    @Mapping(target = "createdAt", ignore = true)
    FarmerProfile toEntity(FarmerProfileDto dto);

    List<FarmerProfileDto> toDtoList(List<FarmerProfile> entities);

    @Named("stringToList")
    default List<String> stringToList(String str) {
        if (str == null || str.isEmpty())
            return new ArrayList<>();
        return Arrays.asList(str.split(","));
    }

    @Named("listToString")
    default String listToString(List<String> list) {
        if (list == null || list.isEmpty())
            return "";
        return String.join(",", list);
    }
}
