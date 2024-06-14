package com.bottleup.backend.entities;

import com.bottleup.backend.dto.earn.TaskType;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "earns", indexes = {
        @Index(name = "id_index_earns", columnList = "id")
})

@Entity
public class Earn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String title;

    @Column
    private double reward;

    @Enumerated(EnumType.STRING)
    @Column
    private TaskType taskType;

    private String platform;

    @Column
    private Integer requiredCount; // Количество друзей для задания "пригласить друзей"

    @Column(name = "follow_link")
    private String followLink;

    @Column(name = "channel_id")
    private String channelId;

    @Column(name = "task_completion_time")
    private Date taskCompletionTime;
}
