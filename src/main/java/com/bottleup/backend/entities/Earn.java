package com.bottleup.backend.entities;

import com.bottleup.backend.dto.earn.TaskType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "earns")
public class Earn {

    @Id
    private Long id;

    @Column
    private String title;

    @Column
    private Float reward;

    @Column
    private TaskType taskType;

    private String platform;

    @Column
    private Integer requiredCount;

    @Column("follow_link")
    private String followLink;

    @Column("channel_id")
    private String channelId;

    @Column("task_completion_time")
    private Date taskCompletionTime;

    @Column
    private String category;

    @Column
    private String description;

    @Column
    private Long priority;
}
