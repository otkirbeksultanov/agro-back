package com.internal.agro.mapper;

import com.internal.agro.dto.UserDto;
import com.internal.agro.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Mapping(target = "roles",
            expression = "java(user.getRoles().stream().map(r -> r.getName().name()).collect(java.util.stream.Collectors.toList()))")
    UserDto toDto(User user);
}
