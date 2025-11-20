package com.madansingh.assignment.replay.repository;

import com.madansingh.assignment.replay.entity.SummaryCounter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SummaryCounterRepository extends JpaRepository<SummaryCounter,String> {
    Optional<SummaryCounter> findByCounterName(String counterName);
}
