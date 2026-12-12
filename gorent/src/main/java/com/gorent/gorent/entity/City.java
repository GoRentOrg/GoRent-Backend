package com.gorent.gorent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "City")
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "city_id")
    private Long id;

    @Column(name = "city_name", length = 50, nullable = false)
    private String name;

    /** Optional on purpose: a city without a region still works everywhere. */
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "region_id")
    private Region region;

    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }

    public City() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}