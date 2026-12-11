package com.gorent.gorent.configurations;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.gorent.gorent.entity.CityDetails;
import com.gorent.gorent.repository.CityRepository;

import java.util.List;

@Component
public class CityConstants {

    private final CityRepository repository;
    private volatile List<CityDetails> cities = List.of();

    public CityConstants(CityRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void load(){
        refresh();
    }

    public void refresh() {
        cities = List.copyOf(repository.findAllByOrderByNameAsc());
    }

    public List<CityDetails> all() {
        return cities;
    }
}