package com.madansingh.assignment.replay.service;

import com.madansingh.assignment.replay.entity.ProcessedEvent;
import com.madansingh.assignment.replay.entity.SummaryCounter;
import com.madansingh.assignment.replay.entity.SummaryItem;
import com.madansingh.assignment.replay.entity.dto.EventDto;
import com.madansingh.assignment.replay.repository.ProcessedEventRepository;
import com.madansingh.assignment.replay.repository.SummaryCounterRepository;
import com.madansingh.assignment.replay.repository.SummaryItemRepository;
import com.madansingh.assignment.replay.util.ChecksumUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReplayService {
    private final ProcessedEventRepository processedEventRepository;
    private final SummaryItemRepository summaryItemRepository;
    private final SummaryCounterRepository summaryCounterRepository;


    public ReplayService(ProcessedEventRepository processedEventRepository, SummaryItemRepository summaryItemRepository, SummaryCounterRepository summaryCounterRepository) {
        this.processedEventRepository = processedEventRepository;
        this.summaryItemRepository = summaryItemRepository;
        this.summaryCounterRepository = summaryCounterRepository;
    }

    public Map<String,Object> replayAndCompute(Map<String,Object> out , List<EventDto> events){
        List<EventDto> sorted = events.stream()
                .sorted(Comparator
                        .comparing((EventDto e)-> Optional.ofNullable(e.getSequence()).orElse(0L))
                        .thenComparing(e->Optional.ofNullable(e.getTimestamp()).orElse(""))
                        .thenComparing(e->Optional.ofNullable(e.getEventId()).orElse("")))
                .collect(Collectors.toList());

        for(EventDto eventDto : sorted){
            String eId = eventDto.getEventId();
            if(eId==null)
                continue;

            boolean alreadyProcessed = processedEventRepository.existsById(eId);
            if(alreadyProcessed)
                continue;

            try{
                processedEventRepository.save(ProcessedEvent.builder()
                        .eventId(eId)
                        .appliedAt(OffsetDateTime.now()).build());
            } catch (DataIntegrityViolationException ex){
                continue;
            }
            applyEvent(eventDto,out);
        }
        return out;
    }

    private void applyEvent(EventDto ev , Map<String,Object> summary){
        String type = Optional.ofNullable(ev.getType()).orElse("").toLowerCase();
        Map<String,Object> p = Optional.ofNullable(ev.getPayload()).orElse(Collections.emptyMap());

        switch (type){
            case "create"-> {
                String id = String.valueOf(p.get("id"));
                String value = p.get("value") == null ? null : String.valueOf(p.get("value"));
                if (!summaryItemRepository.existsById(id)) {
                    summaryItemRepository.save(SummaryItem.builder()
                            .summaryId(id).value(value).build());
                }
            }
                case "update" -> {
                    String id = String.valueOf(p.get("id"));
                    String value = p.get("value") == null ? null : String.valueOf(p.get("value"));
                    // if exists update, else create (deterministic policy)
                    SummaryItem item = summaryItemRepository.findById(id).orElse(SummaryItem.builder().summaryId(id).value(value).build());
                    item.setValue(value);
                    summaryItemRepository.save(item);
                }
                case "delete" -> {
                    String id = String.valueOf(p.get("id"));
                    summaryItemRepository.findById(id).ifPresent(i -> summaryItemRepository.delete(i));
                }
                case "increment" -> {
                    String counter = String.valueOf(p.get("counter"));
                    long delta = Optional.ofNullable(p.get("delta"))
                            .map(Object::toString)
                            .map(Long::parseLong)
                            .orElse(1L);

                    SummaryCounter sc = summaryCounterRepository.findById(counter)
                            .orElse(SummaryCounter.builder().counterName(counter).value(0L).build());
                    sc.setValue(sc.getValue() + delta);
                    summaryCounterRepository.save(sc);
                }
                default -> {

                }
        }
    }

    public Map<String, Object> buildSummaryFromDbAndChecksum(String[] outChecksum){
        Map<String,Object> summary = new TreeMap<>();
        List<SummaryItem> items = summaryItemRepository.findAll();
        List<SummaryCounter> counters = summaryCounterRepository.findAll();

        Map<String , Object> itemMap = items.stream()
                .sorted(Comparator.comparing(SummaryItem::getSummaryId))
                .collect(Collectors.toMap(SummaryItem::getSummaryId,SummaryItem::getValue,(a,b)->b,TreeMap::new));
        Map<String, Object> counterMap = counters.stream()
                .sorted(Comparator.comparing(SummaryCounter::getCounterName))
                .collect(Collectors.toMap(SummaryCounter::getCounterName, SummaryCounter::getValue, (a,b)->b, TreeMap::new));

        summary.put("items",itemMap);
        summary.put("counters",counterMap);

        String canonical = ChecksumUtil.canonicalJson(summary);
        String checksum = ChecksumUtil.sha256Hex(canonical);
        if(outChecksum!=null && outChecksum.length>0)
            outChecksum[0]=checksum;

        summary.put("_checksum",checksum);
        return summary;
    }
}
