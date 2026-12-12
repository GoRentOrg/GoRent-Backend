package com.gorent.gorent.configurations;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.gorent.gorent.entity.City;
import com.gorent.gorent.entity.Region;
import com.gorent.gorent.entity.Street;
import com.gorent.gorent.repository.CityRepository;
import com.gorent.gorent.repository.RegionRepository;
import com.gorent.gorent.repository.StreetRepository;

/**
 * Adds the 13 regions of Saudi Arabia and more cities (each with a few streets) and links every city
 * to its region. Safe to run on every start: it only adds what is missing and never deletes or renames
 * anything, so existing users, vehicles and requests keep working. A failure is logged and skipped.
 */
@Component
@Order(20) // after DemoDataLoader has loaded init.sql on an empty database
@Profile({"mock", "cloud"})
public class LocationSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(LocationSeeder.class);

    private final RegionRepository regions;
    private final CityRepository cities;
    private final StreetRepository streets;
    private final TransactionTemplate tx;

    public LocationSeeder(RegionRepository regions, CityRepository cities, StreetRepository streets, TransactionTemplate tx) {
        this.regions = regions;
        this.cities = cities;
        this.streets = streets;
        this.tx = tx;
    }

    /** region -> cities (the first listed street names are used for cities that have none yet) */
    private static Map<String, List<String>> data() {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("Riyadh", List.of("Riyadh", "Al Kharj", "Diriyah", "Dawadmi", "Majmaah", "Wadi ad-Dawasir"));
        m.put("Makkah", List.of("Makkah", "Jeddah", "Taif", "Rabigh", "Al Qunfudhah"));
        m.put("Madinah", List.of("Madinah", "Yanbu", "Al Ula", "Badr"));
        m.put("Eastern Province", List.of("Dammam", "Al Khobar", "Dhahran", "Jubail", "Qatif", "Al Ahsa", "Hafar Al Batin", "Khafji", "Ras Tanura", "Abqaiq"));
        m.put("Al Qassim", List.of("Buraydah", "Unaizah", "Al Rass", "Al Bukayriyah"));
        m.put("Asir", List.of("Abha", "Khamis Mushait", "Bisha", "Al Namas"));
        m.put("Tabuk", List.of("Tabuk", "Duba", "Al Wajh", "Tayma"));
        m.put("Hail", List.of("Hail"));
        m.put("Northern Borders", List.of("Arar", "Rafha", "Turaif"));
        m.put("Jazan", List.of("Jazan", "Sabya", "Abu Arish", "Samtah"));
        m.put("Najran", List.of("Najran", "Sharurah"));
        m.put("Al Baha", List.of("Al Baha", "Baljurashi", "Al Mandaq"));
        m.put("Al Jouf", List.of("Sakaka", "Dumat Al Jandal", "Al Qurayyat"));
        return m;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            int[] added = new int[3];
            tx.executeWithoutResult(s -> {
                Map<String, Region> regionByName = new LinkedHashMap<>();
                for (Region r : regions.findAll()) regionByName.put(r.getName(), r);
                Map<String, City> cityByName = new LinkedHashMap<>();
                for (City c : cities.findAll()) cityByName.putIfAbsent(c.getName().toLowerCase(), c);
                java.util.Set<Long> citiesWithStreets = new java.util.HashSet<>();
                for (Street st : streets.findAll()) citiesWithStreets.add(st.getCity().getId());

                // the hidden place given to accounts that have not chosen a location (an account does not need one)
                City none = cityByName.get("not specified");
                if (none == null) {
                    none = new City();
                    none.setName("Not specified");
                    none = cities.save(none);
                    cityByName.put("not specified", none);
                    added[1]++;
                }
                if (!citiesWithStreets.contains(none.getId())) {
                    Street st = new Street();
                    st.setCity(none);
                    st.setName("Not specified");
                    streets.save(st);
                    citiesWithStreets.add(none.getId());
                    added[2]++;
                }

                for (var entry : data().entrySet()) {
                    Region region = regionByName.get(entry.getKey());
                    if (region == null) { region = regions.save(new Region(entry.getKey())); regionByName.put(entry.getKey(), region); added[0]++; }
                    for (String cityName : entry.getValue()) {
                        City city = cityByName.get(cityName.toLowerCase());
                        if (city == null) {
                            city = new City();
                            city.setName(cityName);
                            city.setRegion(region);
                            city = cities.save(city);
                            cityByName.put(cityName.toLowerCase(), city);
                            added[1]++;
                        } else if (city.getRegion() == null) {
                            city.setRegion(region);
                            cities.save(city);
                        }
                        if (!citiesWithStreets.contains(city.getId())) {
                            for (String street : List.of("King Fahd Road", "King Abdulaziz Road", "Prince Sultan Street")) {
                                Street st = new Street();
                                st.setCity(city);
                                st.setName(street);
                                streets.save(st);
                                added[2]++;
                            }
                            citiesWithStreets.add(city.getId());
                        }
                    }
                }
            });
            if (added[0] + added[1] + added[2] > 0)
                log.info("Locations: added {} regions, {} cities, {} streets", added[0], added[1], added[2]);
        } catch (RuntimeException e) {
            log.warn("Location seeding skipped: {}", e.getMessage());
        }
    }
}
