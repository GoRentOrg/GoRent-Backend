package com.gorent.model;

import java.util.List;
import java.util.Map;

/**
 * A rentable vehicle listed by its owner (SRS 3.1.3.1).
 *
 * <p>Required fields cannot be changed after creation (SRS 3.1.3.3). Optional /
 * advanced fields are open-ended (engine type, horsepower, transmission, top
 * speed, seating capacity, etc.) and are modelled as a flexible attribute map
 * so search can filter on them (SRS 3.1.3.1, 3.1.4.2).</p>
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors. Sensitive legal
 * documents are NOT stored (SRS 3.1.3.1).</p>
 */
public class Vehicle {

    private Long id;

    /** Owner of the vehicle. */
    private Long ownerId;

    // --- Required fields (immutable after creation, SRS 3.1.3.3) ------------
    private String manufacturer;      // brand
    private String model;
    private String vehicleClass;      // type
    private String vin;               // VIN / series number
    private int yearOfOwnership;
    private String registrationInfo;  // registration and licensing

    // --- Status (SRS 3.1.3.2) ----------------------------------------------
    private VehicleStatus status = VehicleStatus.NOT_RENTABLE;

    // --- Media: 1..5 images (SRS 3.1.3.2) ----------------------------------
    private List<String> imageUrls;

    // --- Optional / advanced attributes, hidden by default (SRS 3.1.3.1) ---
    // e.g. { "topSpeedKmh": "250", "transmission": "automatic", ... }
    private Map<String, String> extraAttributes;

    // TODO: JPA annotations, accessors, equals/hashCode.
}
