package com.gorent.service;

import java.util.Map;

/**
 * Filter criteria for browsing/searching rentable vehicles (SRS 3.1.4.1,
 * 3.1.4.2). Search may filter on required attributes and the open-ended extra
 * attributes of a vehicle.
 *
 * <p>Skeleton holder. TODO: accessors / builder as needed.</p>
 */
public class SearchCriteria {

    private String type;              // vehicle class/type
    private String location;          // city/area
    private String manufacturer;
    private String model;

    /** Filters on optional/advanced attributes, e.g. { "transmission": "automatic" }. */
    private Map<String, String> attributeFilters;

    private int page;
    private int size;

    // TODO: accessors.
}
