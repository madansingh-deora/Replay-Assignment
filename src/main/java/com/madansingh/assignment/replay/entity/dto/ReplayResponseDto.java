package com.madansingh.assignment.replay.entity.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReplayResponseDto {
    private Map<String, Object> summary;
    private String checksum;
}
