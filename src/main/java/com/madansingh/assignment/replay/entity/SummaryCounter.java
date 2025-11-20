package com.madansingh.assignment.replay.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="summary_counter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryCounter {

    @Id
    @Column(name = "counter_name", length = 128)
    private String counterName;

    private Long value;
}
