package com.gorent.gorent.configurations;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.gorent.gorent.entity.VehicleCategoryView;
import com.gorent.gorent.repository.VehicleCategoryRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class VehicleCategoryConstants {

    private final VehicleCategoryRepository repository;

    private volatile List<VehicleCategoryView> all = List.of();
    private volatile Map<Long, VehicleCategoryView> byId = Map.of();

    public VehicleCategoryConstants(VehicleCategoryRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void load(){
        refresh();
    }
    
    public synchronized void refresh() {
        List<VehicleCategoryView> loaded = List.copyOf(repository.findAllViews());
        all = loaded;
        byId = loaded.stream()
                .collect(Collectors.toUnmodifiableMap(VehicleCategoryView::id, Function.identity()));
    }

    public List<VehicleCategoryView> all() {
        return all;
    }

    public Optional<VehicleCategoryView> findById(Long id) {
        return Optional.ofNullable(byId.get(id));
    }
}