package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleCategoryRepository
        extends JpaRepository<VehicleCategory, Long> {
    // findAll() inherited — that is the whole dropdown use-case
}