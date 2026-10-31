package com.gorent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Boots the GoRent backend.
 *
 * <p>GoRent is a peer-to-peer rental service for vehicles and automobiles: users
 * list vehicles they own and rent vehicles from others, all through the same
 * account. This class is the Spring Boot entry point — {@code @SpringBootApplication}
 * turns on component scanning, auto-configuration and the embedded web server,
 * and {@link #main} starts the context.</p>
 *
 * <p>Scanning starts at this package ({@code com.gorent}), so the
 * {@code model}, {@code repository} and {@code service} packages below it are
 * all picked up automatically.</p>
 *
 * <p><b>Project status:</b> skeleton. The {@code service} package defines the
 * backend's contracts as interfaces (abstract methods only); no business logic,
 * REST controllers or security wiring exist yet. See the project documentation
 * for build, layout and contribution notes.</p>
 */
@SpringBootApplication
public class GoRentApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoRentApplication.class, args);
    }
}
