package com.bottleup.backend.mappers;

import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.entities.Earn;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel="spring")
public interface EarnMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    EarnDto toEarnDto(Earn earn);
}
