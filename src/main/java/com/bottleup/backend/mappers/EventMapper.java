package com.bottleup.backend.mappers;

import com.bottleup.backend.dto.earn.EventDto;
import com.bottleup.backend.entities.Event;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel="spring")
public interface EventMapper {

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Event toEvent(EventDto eventDto);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    EventDto toEventDto(Event event);
}
