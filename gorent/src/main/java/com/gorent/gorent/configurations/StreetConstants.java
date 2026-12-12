package com.gorent.gorent.configurations;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.gorent.gorent.entity.StreetDetails;
import com.gorent.gorent.repository.StreetRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class StreetConstants {

    private final StreetRepository repository;

    private volatile Snapshot snapshot = new Snapshot(List.of(), Map.of());

    public StreetConstants(StreetRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void load(){
        refresh();
    }
    
    public synchronized void refresh() {
        List<StreetDetails> all = repository.findAllDetails().stream().filter(s -> !"Not specified".equals(s.name())).toList();

        Map<Long, List<StreetDetails>> byCityId = all.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(StreetDetails::cityId),
                        m -> m.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                                Map.Entry::getKey,
                                e -> List.copyOf(e.getValue())))));

        snapshot = new Snapshot(all, byCityId);
    }

    public List<StreetDetails> all() {
        return snapshot.all();
    }

    public List<StreetDetails> forCity(Long cityId) {
        return snapshot.byCityId().getOrDefault(cityId, List.of());
    }

    private record Snapshot(List<StreetDetails> all, Map<Long, List<StreetDetails>> byCityId) {}
}