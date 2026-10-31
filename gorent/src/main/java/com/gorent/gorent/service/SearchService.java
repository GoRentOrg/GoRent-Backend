package com.gorent.gorent.service;

import com.gorent.gorent.model.Vehicle;

import java.util.List;

/**
 * How renters discover vehicles — the read-only "find something to rent" side of
 * the system. Two entry points, deliberately different in power:
 *
 * <ul>
 *   <li>{@link #browse} is the main landing experience: a light, forgiving way
 *       to look around by broad facets (type, location). It shows a restricted
 *       view (SRS §3.1.4.1).</li>
 *   <li>{@link #search} is the precise tool: it filters on required <em>and</em>
 *       advanced attributes via {@link SearchCriteria}, for users who know what
 *       they want (SRS §3.1.4.2).</li>
 * </ul>
 *
 * <p><b>Invariant for both:</b> only vehicles that are currently
 * {@link com.gorent.gorent.model.VehicleStatus#RENTABLE} may ever be returned — a
 * not-rentable or rented vehicle must never surface here.</p>
 *
 * <p>Contract only (abstract methods, no logic). Provide a Spring
 * {@code @Service} implementation. Reference: SRS §3.1.4.1–2.</p>
 */
public interface SearchService {

    /**
     * Browse rentable vehicles, optionally narrowed by type or location. Pass
     * {@code null} for a facet to leave it unfiltered. Results are paged.
     *
     * @param type     vehicle class/type to filter by, or {@code null} for any
     * @param location city/area to filter by, or {@code null} for anywhere
     * @param page     zero-based page index
     * @param size     page size
     * @return a page of rentable {@link Vehicle}s
     */
    List<Vehicle> browse(String type, String location, int page, int size);

    /**
     * Search rentable vehicles using the full set of filters in
     * {@link SearchCriteria}, including advanced attribute filters.
     *
     * @param criteria the populated filter object (empty fields are ignored)
     * @return a page of rentable {@link Vehicle}s matching the criteria
     */
    List<Vehicle> search(SearchCriteria criteria);
}
