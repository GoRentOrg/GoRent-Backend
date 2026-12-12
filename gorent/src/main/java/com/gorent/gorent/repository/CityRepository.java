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
            c.id, c.name, r.id)
        FROM City c LEFT JOIN c.region r
        """)
    List<CityDetails> findAllDetails();

    @Query("""
        SELECT new com.gorent.gorent.entity.CityDetails(
            c.id, c.name, r.id)
        FROM City c LEFT JOIN c.region r
        ORDER BY c.name ASC
        """)
    List<CityDetails> findAllByOrderByNameAsc();
}