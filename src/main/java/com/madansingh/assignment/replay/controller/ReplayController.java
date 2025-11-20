package com.madansingh.assignment.replay.controller;

import com.madansingh.assignment.replay.entity.dto.EventDto;
import com.madansingh.assignment.replay.entity.dto.ReplayRequestDto;
import com.madansingh.assignment.replay.entity.dto.ReplayResponseDto;
import com.madansingh.assignment.replay.service.ReplayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ReplayController {
    private final ReplayService replayService;


    public ReplayController(ReplayService replayService) {
        this.replayService = replayService;
    }

    @PostMapping("/replay")
    public ResponseEntity<ReplayResponseDto> replay(@RequestBody ReplayRequestDto request){
        List<EventDto> events = Optional.ofNullable(request.getEvents()).orElse(Collections.emptyList());

        Map<String,Object> dummyOut = new TreeMap<>();
        replayService.replayAndCompute(dummyOut,events);

        String[] checksumHolder = new String[1];
        Map<String,Object> summary = replayService.buildSummaryFromDbAndChecksum(checksumHolder);

        ReplayResponseDto response = ReplayResponseDto.builder()
                .summary(summary)
                .checksum(checksumHolder[0])
                .build();

        return ResponseEntity.ok(response);
    }
}
