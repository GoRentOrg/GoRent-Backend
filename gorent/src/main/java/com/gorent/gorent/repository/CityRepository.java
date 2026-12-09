package com.gorent.gorent.repository;

import com.gorent.gorent.entity.City;
import com.gorent.gorent.entity.CityDetails;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {

    @Query("""
        SELECT new com.gorent.gorent.entity.CityDetails(
            c.id, c.name)
        FROM City c
        """)
    List<CityDetails> findAllDetails();

    List<CityDetails> findAllByOrderByNameAsc();
}