package com.gorent.gorent.service;

import java.util.Map;

/**
 * The set of filters a user applies when searching for a vehicle to rent.
 *
 * <p>This is a simple parameter object passed into
 * {@link SearchService#search(SearchCriteria)}. It groups the common facets
 * (type, location, manufacturer, model) together with {@link #attributeFilters},
 * which target the open-ended advanced attributes a vehicle can carry (top
 * speed, transmission, …). Any field left null/empty means "don't filter on
 * this", so a mostly-empty criteria behaves like a broad browse.</p>
 *
 * <p><b>How it's used:</b> the controller binds the query parameters into this
 * object; the service translates the populated fields into a query over
 * <em>rentable</em> vehicles only, and {@link #page}/{@link #size} page the
 * results. See {@link com.gorent.gorent.model.Vehicle#getClass() Vehicle}'s extra
 * attributes for what keys {@link #attributeFilters} can use.</p>
 *
 * <p>Reference: SRS §3.1.4.2 (search). Skeleton — add accessors/builder as
 * needed; it holds no logic.</p>
 */
public class SearchCriteria {

    /** Vehicle class/type to match, e.g. "Sedan". Null = any. */
    private String type;

    /** City/area to match. Null = anywhere. */
    private String location;

    /** Manufacturer/brand to match. Null = any. */
    private String manufacturer;

    /** Model to match. Null = any. */
    private String model;

    /**
     * Equality filters over a vehicle's advanced attributes, e.g.
     * {@code {"transmission": "automatic"}}. Keys must match the attribute keys
     * used when the vehicle was listed. Empty = no advanced filtering.
     */
    private Map<String, String> attributeFilters;

    /** Zero-based page index for paging the results. */
    private int page;

    /** Page size for paging the results. */
    private int size;

    // TODO: accessors.
}
