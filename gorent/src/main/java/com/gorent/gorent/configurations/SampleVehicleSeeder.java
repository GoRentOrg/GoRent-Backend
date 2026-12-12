package com.gorent.gorent.configurations;

import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleCategory;
import com.gorent.gorent.entity.VehicleImage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

/**
 * Lists five real-photo sample vehicles under the demo owner accounts so the site is never empty.
 * Safe on every start: a vehicle that already exists is left alone (only a missing photo file is restored,
 * since uploads can be wiped when no volume is attached). Turn off with app.seed-sample-vehicles=false.
 */
@Component
@Order(60)
public class SampleVehicleSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SampleVehicleSeeder.class);

    private record Attr(String name, String text, Integer number, String unit) {}
    private record Sample(String owner, String make, String model, int year, int price, String description, String photo, List<Attr> attrs) {}

    private static Attr t(String n, String v) { return new Attr(n, v, null, null); }
    private static Attr n(String n, int v, String unit) { return new Attr(n, null, v, unit); }

    private static final List<Sample> SAMPLES = List.of(
            new Sample("ahmed_riyadh", "Hyundai", "Ioniq 5", 2022, 400,
                    "Fully electric Hyundai Ioniq 5 in excellent condition. Quiet, quick and very comfortable, with a spacious cabin, fast charging and a modern interior. Ideal for city driving and longer trips.",
                    "hyundai-ioniq-5.jpg",
                    List.of(n("Seats", 5, null), t("Transmission", "Automatic"), t("Fuel type", "Electric"), t("Color", "Beige"),
                            n("Doors", 5, null), n("Horsepower", 305, "hp"), n("Mileage", 24000, "km"))),
            new Sample("sara_jeddah", "Kia", "K5", 2022, 170,
                    "2022 Kia K5 sedan in white, one owner and regularly serviced. Smooth ride, strong air conditioning and a roomy cabin, good for family trips and airport runs. Non-smoking.",
                    "kia-k5.jpg",
                    List.of(n("Seats", 5, null), t("Transmission", "Automatic"), t("Fuel type", "Petrol"), t("Color", "White"),
                            n("Doors", 4, null), n("Engine", 2, "L"), n("Horsepower", 191, "hp"), n("Mileage", 38000, "km"))),
            new Sample("khalid_dammam", "SEAT", "Leon", 2012, 85,
                    "SEAT Leon TSI hatchback in white with sporty alloy wheels. Economical, easy to park and fun to drive. A good choice for daily use around town.",
                    "seat-leon.jpg",
                    List.of(n("Seats", 5, null), t("Transmission", "Manual"), t("Fuel type", "Petrol"), t("Color", "White"),
                            n("Doors", 5, null), n("Horsepower", 160, "hp"), n("Mileage", 120000, "km"))),
            new Sample("noura_madinah", "Toyota", "Corolla", 2006, 70,
                    "Reliable Toyota Corolla sedan in silver. Low running costs, comfortable seats and proven dependability. A practical car for everyday errands and longer drives.",
                    "toyota-corolla.jpg",
                    List.of(n("Seats", 5, null), t("Transmission", "Automatic"), t("Fuel type", "Petrol"), t("Color", "Silver"),
                            n("Doors", 4, null), n("Horsepower", 126, "hp"), n("Mileage", 160000, "km"))),
            new Sample("faisal_abha", "Peugeot", "206", 2002, 45,
                    "Compact Peugeot 206 hatchback in green. Small, light and very economical, easy to drive and park in tight streets. A budget-friendly option for short trips.",
                    "peugeot-206.jpg",
                    List.of(n("Seats", 5, null), t("Transmission", "Manual"), t("Fuel type", "Petrol"), t("Color", "Green"),
                            n("Doors", 5, null), n("Horsepower", 75, "hp"), n("Mileage", 150000, "km"))));

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;
    private final Path imageDir;
    @Value("${app.seed-sample-vehicles:true}")
    private boolean enabled;

    public SampleVehicleSeeder(PlatformTransactionManager txManager, @Value("${app.upload.dir}") String uploadDir) {
        this.tx = new TransactionTemplate(txManager);
        this.imageDir = Path.of(uploadDir).resolve("vehicle-images").toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        for (Sample s : SAMPLES) {
            try {
                tx.executeWithoutResult(st -> seed(s));
            } catch (RuntimeException e) {
                log.warn("Could not add sample vehicle {} {}: {}", s.make(), s.model(), e.toString());
            }
        }
    }

    private void seed(Sample s) {
        List<User> owners = em.createQuery("select u from User u where u.username = :n", User.class)
                .setParameter("n", s.owner()).getResultList();
        if (owners.isEmpty()) return; // the demo owner does not exist here
        User owner = owners.get(0);
        List<Vehicle> existing = em.createQuery(
                "select v from Vehicle v where v.owner.id = :o and v.make = :mk and v.model = :md", Vehicle.class)
                .setParameter("o", owner.getId()).setParameter("mk", s.make()).setParameter("md", s.model()).getResultList();
        try {
            Files.createDirectories(imageDir);
            if (!existing.isEmpty()) { // only restore a photo file that went missing
                for (VehicleImage img : em.createQuery("select i from VehicleImage i where i.vehicle.id = :v", VehicleImage.class)
                        .setParameter("v", existing.get(0).getId()).getResultList()) {
                    Path target = imageDir.resolve(img.getImagePath());
                    if (!Files.exists(target)) copy(s.photo(), target);
                }
                return;
            }
            List<VehicleCategory> cats = em.createQuery("select c from VehicleCategory c where lower(c.name) = 'car'", VehicleCategory.class).getResultList();
            if (cats.isEmpty()) return;
            Vehicle v = new Vehicle(owner, cats.get(0), s.make(), s.model(), s.year(), BigDecimal.valueOf(s.price()), s.description());
            v.setVehicleStatus(Vehicle.VehicleStatus.RENTABLE);
            em.persist(v);
            for (Attr a : s.attrs()) {
                VehicleAttribute va = new VehicleAttribute();
                va.setVehicle(v);
                va.setAttributeName(a.name());
                va.setValueText(a.text());
                va.setValueNumber(a.number() == null ? null : BigDecimal.valueOf(a.number()));
                va.setUnit(a.unit());
                em.persist(va);
            }
            String name = UUID.randomUUID() + ".jpg";
            copy(s.photo(), imageDir.resolve(name));
            em.persist(new VehicleImage(v, name, true));
            log.info("Added sample vehicle {} {} for {}", s.make(), s.model(), s.owner());
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private void copy(String photo, Path target) throws java.io.IOException {
        try (InputStream in = new ClassPathResource("sample-vehicles/" + photo).getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
