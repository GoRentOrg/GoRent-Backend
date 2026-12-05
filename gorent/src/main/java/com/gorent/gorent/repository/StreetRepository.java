package com.gorent.gorent.repository;

import com.gorent.gorent.entity.Street;
import com.gorent.gorent.entity.StreetDetails;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {
    @Query("""
        SELECT new com.gorent.gorent.entity.StreetDetails(
            s.id, s.name, c.id)
        FROM Street s
        JOIN s.city c
        """)
    List<StreetDetails> findAllDetails();

    @Query("""
        SELECT new com.gorent.gorent.entity.StreetDetails(
            s.id, s.name, c.id)
        FROM Street s
        JOIN s.city c
        WHERE s.id = :id
        """)
    Optional<StreetDetails> findDetailsById(Long id);
}