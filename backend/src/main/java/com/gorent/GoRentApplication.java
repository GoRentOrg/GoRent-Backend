package com.gorent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the GoRent backend.
 *
 * <p>GoRent is a rental service for vehicles and automobiles. A single user may
 * act both as a <em>renter</em> and a <em>vehicle owner</em> (SRS 2.3).</p>
 *
 * <p>This project is currently a skeleton: the service layer is defined as
 * interfaces (abstract methods only). No business logic is implemented yet.</p>
 */
@SpringBootApplication
public class GoRentApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoRentApplication.class, args);
    }
}
