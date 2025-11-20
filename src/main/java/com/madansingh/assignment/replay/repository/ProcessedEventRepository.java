package com.madansingh.assignment.replay.repository;

import com.madansingh.assignment.replay.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent,String> {

}
