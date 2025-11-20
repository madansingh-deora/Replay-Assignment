package com.madansingh.assignment.replay.entity.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReplayRequestDto {
    private List<EventDto> events;
}
