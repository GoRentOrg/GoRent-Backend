package com.gorent.gorent.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gorent.gorent.entity.CityDetails;
import com.gorent.gorent.entity.StreetDetails;
import com.gorent.gorent.repository.CityRepository;
import com.gorent.gorent.repository.StreetRepository;

@Service 
public class LocationService {
    private final StreetRepository streetRepo;
    private final CityRepository cityRepo;
    public LocationService(StreetRepository streetRepo, CityRepository cityRepo) {
        this.streetRepo = streetRepo;
        this.cityRepo = cityRepo;
    }

    public List<StreetDetails> getStreets(){
        return streetRepo.findAllDetails();
    }

    public List<CityDetails> getCities(){
        return cityRepo.findAllDetails();
    }
}
