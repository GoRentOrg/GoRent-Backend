package com.gorent.gorent.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.entity.VehicleSummary;

public interface VehicleSearchRepository {
    Page<VehicleSummary> search(VehicleSearchCondition condition, Pageable pageable);
}