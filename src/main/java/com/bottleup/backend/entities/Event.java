package com.bottleup.backend.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Setter
@Getter
@Table(name = "events")
public class Event {

    @Id
    private Long id;

    private String userId;

    private String eventName;

    private LocalDateTime createdTime;

    private LocalDateTime completionTime;
}