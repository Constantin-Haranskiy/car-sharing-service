package com.car.service.core.mapper;

import com.car.service.core.config.MapperConfig;
import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UserDetailedDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.model.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(config = MapperConfig.class)
public interface UserMapper {

    UserDto toDto(User user);

    @Mapping(source = "role.name", target = "role")
    UserDetailedDto toDetailedDto(User user);

    User toModel(RegisterUserRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(UpdateUserInfoRequestDto requestDto, @MappingTarget User user);
}
