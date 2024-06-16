package com.bottleup.backend.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Setter
@Getter
@Table(name = "events")
public class Event {

    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("earn_id")
    private Long earnId;

    @Column("created_time")
    private LocalDateTime createdTime;

    @Column("completion_time")
    private LocalDateTime completionTime;
}