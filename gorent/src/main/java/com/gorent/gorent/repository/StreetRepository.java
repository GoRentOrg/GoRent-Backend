package com.gorent.gorent.repository;

import com.gorent.gorent.entity.Street;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {

    List<Street> findByCity_CityId(Long cityId);

    boolean existsByCity_CityIdAndStreetName(Long cityId, String streetName);
}