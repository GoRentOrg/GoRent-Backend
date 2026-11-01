package com.gorent.gorent.model;

import java.util.List;
import java.util.Map;

/**
 * A vehicle that an owner has listed on GoRent so other users can rent it.
 *
 * <p>The data splits into three parts, which matters because each is treated
 * differently by the rules:</p>
 * <ul>
 *   <li><b>Required, immutable fields</b> ({@link #manufacturer},
 *       {@link #model}, {@link #vehicleClass}, {@link #vin},
 *       {@link #yearOfOwnership}, {@link #registrationInfo}). These identify
 *       <em>what the vehicle is</em> and cannot be changed after creation — an
 *       owner must not be able to turn a car listing into a boat by editing it
 *       (SRS §3.1.3.3).</li>
 *   <li><b>Optional / advanced attributes</b> ({@link #extraAttributes}). A free
 *       set of describing properties (top speed, transmission, horsepower, …).
 *       They are hidden behind an "advanced" toggle in the UI so casual users
 *       aren't overwhelmed, but power users can filter on them in search
 *       (SRS §3.1.3.1, §3.1.4.2). Stored as a map so new attributes don't need a
 *       schema change.</li>
 *   <li><b>Status &amp; media</b> — the {@link VehicleStatus} and 1–5 images.</li>
 * </ul>
 *
 * <p><b>How it's used:</b> created via the owner's "add vehicle" flow starting at
 * {@link VehicleStatus#NOT_RENTABLE}; surfaced to renters through browse/search
 * only while {@link VehicleStatus#RENTABLE}; and only its mutable parts (images,
 * extra attributes, rentable flag) may be changed later, and never while rented.</p>
 *
 * <p><b>Privacy:</b> sensitive legal documents (ownership papers, licences) are
 * verified elsewhere and must <em>not</em> be persisted on this entity
 * (SRS §3.1.3.1). Skeleton — add JPA mapping and accessors when implementing.</p>
 */
public class Vehicle {

    /** Database identity, assigned on save; used to reference the vehicle in URLs/requests. */
    private Long id;

    /** The {@link User} who owns and listed this vehicle. */
    private Long ownerId;

    // --- Required fields: set once at creation, immutable afterwards ---------

    /** Maker / brand, e.g. "Toyota". */
    private String manufacturer;

    /** Model name, e.g. "Corolla". */
    private String model;

    /** Category/type, e.g. "Sedan"; also used as a primary browse/search facet. */
    private String vehicleClass;

    /** Vehicle identification / series number — a stable unique identifier. */
    private String vin;

    /** Year the current owner acquired the vehicle. */
    private int yearOfOwnership;

    /** Registration and licensing reference for the vehicle. */
    private String registrationInfo;

    // --- Status -------------------------------------------------------------

    /** Current rentable state. Starts {@code NOT_RENTABLE} on creation. */
    private VehicleStatus status = VehicleStatus.NOT_RENTABLE;

    // --- Media --------------------------------------------------------------

    /** Image URLs: at least one is required, at most five (SRS §3.1.3.2). */
    private List<String> imageUrls;

    // --- Optional / advanced attributes -------------------------------------

    /**
     * Free-form descriptive attributes, hidden by default in the UI and used for
     * advanced search. Example: {@code {"topSpeedKmh": "250",
     * "transmission": "automatic", "seats": "5"}}. Keys should be stable so
     * search filters can target them.
     */
    private Map<String, String> extraAttributes;

    // TODO: JPA annotations, accessors, equals/hashCode.
}
