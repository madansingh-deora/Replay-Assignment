package com.madansingh.assignment.replay.repository;

import com.madansingh.assignment.replay.entity.SummaryItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SummaryItemRepository extends JpaRepository<SummaryItem,String> {
}
