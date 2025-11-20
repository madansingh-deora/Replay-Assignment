package com.madansingh.assignment.replay.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name="processed_event")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessedEvent {

    @Id
    @Column(name="event_id" , length = 128)
    private String eventId;

    @Column(name="applied_at")
    private OffsetDateTime appliedAt;

    @PrePersist
    public void prePersist(){
        if(appliedAt==null)
            appliedAt=OffsetDateTime.now();
    }
}
