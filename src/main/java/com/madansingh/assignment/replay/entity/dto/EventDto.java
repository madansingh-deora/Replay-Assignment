package com.madansingh.assignment.replay.entity.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventDto {
    private String eventId;
    private Long sequence;
    private String timestamp;
    private String type;
    private Map<String,Object> payload;
}
