package com.bottleup.backend.mappers;

import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.entities.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel="spring")
public interface UserMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    UserDto toUserDto(User user);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "password", ignore = true)
    User signUpToUser(SignUpDto signUpDto);
}
