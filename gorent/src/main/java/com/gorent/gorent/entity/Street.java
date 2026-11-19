package com.gorent.gorent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Street")
public class Street {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "streetID")
    private Long streetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cityID", nullable = false)
    private City city;

    @Column(name = "streetName", nullable = false)
    private String streetName;

    public Street() {
    }

    public Long getStreetId() { return streetId; }
    public void setStreetId(Long streetId) { this.streetId = streetId; }

    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }

    public String getStreetName() { return streetName; }
    public void setStreetName(String streetName) { this.streetName = streetName; }
}