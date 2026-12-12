package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleCategory;
import com.gorent.gorent.entity.VehicleCategoryView;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleCategoryRepository
        extends JpaRepository<VehicleCategory, Long> {
    @Query("""
           select new com.gorent.gorent.entity.VehicleCategoryView(c.categoryId, c.name, c.description)
           from VehicleCategory c
           order by c.name
           """)
    List<VehicleCategoryView> findAllViews();
}