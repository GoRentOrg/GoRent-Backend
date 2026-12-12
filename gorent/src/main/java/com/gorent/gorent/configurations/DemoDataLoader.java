package com.gorent.gorent.configurations;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleImage;
import com.gorent.gorent.repository.StreetRepository;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleAttributeRepository;
import com.gorent.gorent.repository.VehicleCategoryRepository;
import com.gorent.gorent.repository.VehicleImageRepository;
import com.gorent.gorent.repository.VehicleRepository;

/**
 * Demo content for the in-memory "mock" database: sample owners in several Saudi cities,
 * a fleet of listed vehicles with attributes, and generated illustration images.
 * Runs only with the "mock" profile and only when the database has no users.
 * Every demo account uses the password {@value #DEMO_PASSWORD}.
 */
@Component
@org.springframework.core.annotation.Order(10)
@Profile({"mock", "cloud"})
public class DemoDataLoader implements ApplicationRunner {

    public static final String DEMO_PASSWORD = "Demo@1234";
    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private record Owner(String username, String first, String last, String email, long streetId) {}

    private record Car(int owner, long category, String make, String model, int year, int price,
                       String description, int seats, String transmission, String fuel, int km, String color) {}

    private final UserRepository users;
    private final StreetRepository streets;
    private final VehicleCategoryRepository categories;
    private final VehicleRepository vehicles;
    private final VehicleImageRepository images;
    private final VehicleAttributeRepository attributes;
    private final PasswordEncoder encoder;
    private final Path imageDir;
    private final javax.sql.DataSource dataSource;

    @Value("${app.seed-demo:true}")
    private boolean seedDemo;

    public DemoDataLoader(UserRepository users, StreetRepository streets, VehicleCategoryRepository categories,
                          VehicleRepository vehicles, VehicleImageRepository images,
                          VehicleAttributeRepository attributes, PasswordEncoder encoder,
                          javax.sql.DataSource dataSource,
                          @Value("${app.upload.dir}") String uploadDir) {
        this.dataSource = dataSource;
        this.users = users;
        this.streets = streets;
        this.categories = categories;
        this.vehicles = vehicles;
        this.images = images;
        this.attributes = attributes;
        this.encoder = encoder;
        this.imageDir = Path.of(uploadDir).resolve("vehicle-images").toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Real database (profile "cloud"): load cities, streets and categories once.
        if (streets.count() == 0) {
            new org.springframework.jdbc.datasource.init.ResourceDatabasePopulator(
                    new org.springframework.core.io.ClassPathResource("init.sql")).execute(dataSource);
            log.info("Loaded reference data (cities, streets, categories) from init.sql");
        }
        restoreMissingImages();
        if (!seedDemo || users.count() > 0) {
            return;
        }
        Files.createDirectories(imageDir);

        List<Owner> owners = List.of(
                new Owner("ahmed_riyadh", "Ahmed", "Al-Qahtani", "ahmed@gorent.demo", 1),   // Riyadh
                new Owner("sara_jeddah", "Sara", "Al-Harbi", "sara@gorent.demo", 2),        // Jeddah
                new Owner("khalid_dammam", "Khalid", "Al-Dossari", "khalid@gorent.demo", 3), // Dammam
                new Owner("noura_madinah", "Noura", "Al-Otaibi", "noura@gorent.demo", 25),   // Madinah
                new Owner("faisal_abha", "Faisal", "Al-Shehri", "faisal@gorent.demo", 31),   // Abha
                new Owner("lama_tabuk", "Lama", "Al-Anazi", "lama@gorent.demo", 34));        // Tabuk

        List<User> saved = new java.util.ArrayList<>();
        String hash = encoder.encode(DEMO_PASSWORD);
        for (Owner o : owners) {
            saved.add(users.save(newUser(o, hash)));
        }
        // a plain renter account with no cars
        users.save(newUser(new Owner("demo_renter", "Omar", "Al-Zahrani", "renter@gorent.demo", 11), hash));

        List<Car> fleet = fleet();

        int n = 0;
        for (Car c : fleet) {
            User owner = saved.get(c.owner());
            Vehicle v = new Vehicle(owner, categories.getReferenceById(c.category()), c.make(), c.model(),
                    c.year(), BigDecimal.valueOf(c.price()), c.description());
            v.setVehicleStatus(Vehicle.VehicleStatus.RENTABLE);
            v = vehicles.save(v);

            attr(v, "Seats", null, c.seats(), null);
            attr(v, "Transmission", c.transmission(), null, null);
            attr(v, "Fuel", c.fuel(), null, null);
            attr(v, "Mileage", null, c.km(), "km");
            attr(v, "Color", c.color(), null, null);

            boolean first = true;
            for (String view : List.of("Exterior", "Details")) {
                String name = UUID.randomUUID() + ".png";
                writeImage(imageDir.resolve(name), c, view, n);
                images.save(new VehicleImage(v, name, first));
                first = false;
            }
            n++;
        }
        log.info("Demo data loaded: {} owners, {} vehicles. Demo password for every account: {}",
                owners.size() + 1, fleet.size(), DEMO_PASSWORD);
    }

    /** Uploads live on a disk that is wiped on every redeploy unless a volume is attached; re-draw missing demo images. */
    private void restoreMissingImages() {
        try {
            Files.createDirectories(imageDir);
            List<Car> fleet = fleet();
            int fixed = 0;
            for (Vehicle v : vehicles.findAll()) {
                int idx = -1;
                for (int i = 0; i < fleet.size(); i++) {
                    if (fleet.get(i).make().equals(v.getMake()) && fleet.get(i).model().equals(v.getModel())) { idx = i; break; }
                }
                for (VehicleImage img : images.findByVehicleIdOrderByThumbnailDesc(v.getId())) {
                    if (idx < 0) {
                        // a user's own photo whose file was lost: drop the dead row so a new upload can become the thumbnail
                        if (!Files.exists(imageDir.resolve(img.getImagePath()))) { images.delete(img); fixed++; }
                        continue;
                    }
                    Path target = imageDir.resolve(img.getImagePath());
                    if (!Files.exists(target)) {
                        writeImage(target, fleet.get(idx), Boolean.TRUE.equals(img.getThumbnail()) ? "Exterior" : "Details", idx);
                        fixed++;
                    }
                }
            }
            if (fixed > 0) log.info("Re-created {} missing demo vehicle images", fixed);
        } catch (Exception e) {
            log.warn("Could not restore demo images: {}", e.getMessage());
        }
    }

    private static List<Car> fleet() {
        return List.of(
                new Car(0, 1, "Toyota", "Camry", 2022, 180, "Comfortable, fuel-efficient sedan. Ideal for city driving and business trips around Riyadh.", 5, "Automatic", "Petrol", 42000, "White"),
                new Car(0, 3, "Yamaha", "MT-07", 2022, 120, "Lightweight naked bike, great for weekend rides. Helmet included.", 2, "Manual", "Petrol", 9000, "Blue"),
                new Car(1, 1, "Nissan", "Patrol", 2023, 450, "Full-size SUV with room for the whole family. Perfect for trips to Makkah and Taif.", 7, "Automatic", "Petrol", 18000, "Black"),
                new Car(1, 1, "Kia", "Sportage", 2022, 220, "Modern compact SUV with a spacious cabin and great mileage.", 5, "Automatic", "Petrol", 31000, "Silver"),
                new Car(2, 2, "Ford", "F-150", 2021, 380, "Powerful pickup for hauling and work sites across the Eastern Province.", 5, "Automatic", "Petrol", 56000, "Grey"),
                new Car(2, 2, "Toyota", "Hilux", 2022, 300, "Reliable double-cab pickup, built for tough roads.", 5, "Manual", "Diesel", 47000, "White"),
                new Car(3, 1, "Honda", "Accord", 2020, 170, "Smooth, quiet sedan, well maintained. Great for visits to Madinah.", 5, "Automatic", "Petrol", 63000, "Red"),
                new Car(3, 1, "Chevrolet", "Tahoe", 2023, 500, "Premium full-size SUV with leather seats and a large cargo area.", 7, "Automatic", "Petrol", 12000, "Black"),
                new Car(4, 1, "Hyundai", "Tucson", 2022, 210, "Compact SUV that handles the mountain roads around Abha with ease.", 5, "Automatic", "Petrol", 27000, "Green"),
                new Car(4, 3, "Honda", "CB500X", 2021, 130, "Adventure touring bike, comfortable on long rides.", 2, "Manual", "Petrol", 15000, "Red"),
                new Car(5, 1, "Mazda", "CX-5", 2021, 200, "Stylish crossover with excellent handling. Great for road trips to NEOM.", 5, "Automatic", "Petrol", 38000, "Blue"),
                new Car(5, 2, "Isuzu", "D-Max", 2022, 280, "Rugged pickup with a large bed, ready for desert work.", 5, "Manual", "Diesel", 52000, "White"));
    }

    private User newUser(Owner o, String hash) {
        User u = new User(o.username(), o.email(), o.first(), o.last(), hash,
                streets.getReferenceById(o.streetId()), LocalDate.of(1990, 1, 15));
        u.setNickname(o.first());
        u.setTwoFactorEnabled(false);
        u.setShowLocation(true);
        u.setShowPhone(true);
        u.setPhone("+9665" + String.format("%08d", Math.abs(o.username().hashCode()) % 100000000)); // demo number
        return u;
    }

    private void attr(Vehicle v, String name, String text, Integer number, String unit) {
        VehicleAttribute a = new VehicleAttribute();
        a.setVehicle(v);
        a.setAttributeName(name);
        a.setValueText(text);
        a.setValueNumber(number == null ? null : BigDecimal.valueOf(number));
        a.setUnit(unit);
        attributes.save(a);
    }

    // ---------- generated illustration (not a photograph) ----------

    private static final Color[][] PALETTES = {
            {new Color(0x1E3A8A), new Color(0x3B82F6)}, {new Color(0x0F766E), new Color(0x2DD4BF)},
            {new Color(0x7C2D12), new Color(0xF59E0B)}, {new Color(0x4C1D95), new Color(0xA78BFA)},
            {new Color(0x831843), new Color(0xF472B6)}, {new Color(0x1F2937), new Color(0x6B7280)}};

    private void writeImage(Path target, Car c, String view, int index) throws IOException {
        System.setProperty("java.awt.headless", "true");
        int w = 1200, h = 900;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color[] p = PALETTES[index % PALETTES.length];
            g.setPaint(new GradientPaint(0, 0, p[0], w, h, p[1]));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0, 0, 0, 60));
            g.fillRect(0, 640, w, 260); // road

            if (view.equals("Exterior")) {
                drawVehicle(g, c.category(), 600, 600, bodyColor(c.color()));
            } else {
                drawVehicle(g, c.category(), 600, 600, bodyColor(c.color()).darker());
            }
            text(g, c.make() + " " + c.model(), 70, 130, 72, Color.WHITE);
            text(g, c.year() + "  ·  " + c.transmission() + "  ·  " + c.fuel(), 70, 190, 34, new Color(255, 255, 255, 220));
            text(g, view + "  ·  GoRent demo illustration", 70, 840, 28, new Color(255, 255, 255, 190));
        } finally {
            g.dispose();
        }
        ImageIO.write(img, "png", target.toFile());
    }

    private static void text(Graphics2D g, String s, int x, int y, int size, Color color) {
        try {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
            g.setColor(color);
            g.drawString(s, x, y);
        } catch (Throwable ignored) {
            // no fonts available on this machine: skip the caption
        }
    }

    private static Color bodyColor(String name) {
        return switch (name) {
            case "White" -> new Color(0xF3F4F6);
            case "Black" -> new Color(0x111827);
            case "Silver" -> new Color(0xB8BEC8);
            case "Grey" -> new Color(0x6B7280);
            case "Red" -> new Color(0xDC2626);
            case "Blue" -> new Color(0x2563EB);
            case "Green" -> new Color(0x16A34A);
            default -> new Color(0x9CA3AF);
        };
    }

    private static void drawVehicle(Graphics2D g, long category, int cx, int baseY, Color body) {
        Color glass = new Color(0xBFE3FF);
        Color tyre = new Color(0x0B0B0B);
        if (category == 3) { // motorbike
            g.setColor(tyre);
            g.fillOval(cx - 250, baseY - 150, 180, 180);
            g.fillOval(cx + 70, baseY - 150, 180, 180);
            g.setColor(new Color(0xD1D5DB));
            g.fillOval(cx - 215, baseY - 115, 110, 110);
            g.fillOval(cx + 105, baseY - 115, 110, 110);
            g.setColor(body);
            g.fillRoundRect(cx - 120, baseY - 230, 240, 90, 50, 50);
            g.fillPolygon(new int[]{cx + 40, cx + 150, cx + 120, cx + 20}, new int[]{baseY - 230, baseY - 260, baseY - 170, baseY - 160}, 4);
            g.setColor(new Color(0x1F2937));
            g.fillRoundRect(cx - 190, baseY - 250, 150, 40, 30, 30);
            g.setStroke(new java.awt.BasicStroke(14));
            g.drawLine(cx - 160, baseY - 60, cx - 20, baseY - 140);
            g.drawLine(cx + 160, baseY - 60, cx + 130, baseY - 200);
            g.drawLine(cx + 110, baseY - 215, cx + 190, baseY - 255);
            return;
        }
        boolean truck = category == 2;
        int bodyW = 620, wheelR = 70;
        int x0 = cx - bodyW / 2;
        g.setColor(body);
        if (truck) {
            g.fillRoundRect(x0, baseY - 210, 330, 150, 30, 30);            // cab base
            g.fillRoundRect(x0 + 330, baseY - 150, 290, 90, 20, 20);       // bed
            g.setColor(glass);
            g.fillRoundRect(x0 + 40, baseY - 330, 210, 130, 30, 30);
            g.setColor(body);
            g.fillRoundRect(x0 + 20, baseY - 350, 260, 150, 40, 40);
            g.setColor(glass);
            g.fillRoundRect(x0 + 50, baseY - 325, 200, 105, 25, 25);
        } else {
            g.fillRoundRect(x0, baseY - 200, bodyW, 140, 60, 60);          // body
            g.fillRoundRect(x0 + 110, baseY - 320, 380, 150, 70, 70);      // cabin
            g.setColor(glass);
            g.fillRoundRect(x0 + 140, baseY - 300, 150, 105, 30, 30);
            g.fillRoundRect(x0 + 305, baseY - 300, 155, 105, 30, 30);
        }
        g.setColor(new Color(255, 255, 255, 230));
        g.fillOval(x0 + bodyW - 45, baseY - 175, 30, 22);                 // headlight
        g.setColor(tyre);
        g.fillOval(x0 + 90, baseY - 60 - wheelR + 20, wheelR * 2, wheelR * 2);
        g.fillOval(x0 + bodyW - 90 - wheelR * 2, baseY - 60 - wheelR + 20, wheelR * 2, wheelR * 2);
        g.setColor(new Color(0xD1D5DB));
        g.fillOval(x0 + 125, baseY - 60 - wheelR + 55, wheelR, wheelR);
        g.fillOval(x0 + bodyW - 90 - wheelR * 2 + 35, baseY - 60 - wheelR + 55, wheelR, wheelR);
    }
}
