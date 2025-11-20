package com.madansingh.assignment.replay.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="summary_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryItem {

    @Id
    @Column(name="summary_id" , length = 128)
    private String summaryId;

    private String value;
}
