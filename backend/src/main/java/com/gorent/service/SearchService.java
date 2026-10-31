package com.gorent.service;

import com.gorent.model.Vehicle;

import java.util.List;

/**
 * Browsing and searching rentable vehicles (SRS 3.1.4.1, 3.1.4.2).
 *
 * <p>Skeleton: abstract methods only. Both operations only ever surface
 * rentable vehicles.</p>
 */
public interface SearchService {

    /** Browse rentable vehicles, optionally narrowed by type or location (SRS 3.1.4.1). */
    List<Vehicle> browse(String type, String location, int page, int size);

    /** Search rentable vehicles by required and extra attributes (SRS 3.1.4.2). */
    List<Vehicle> search(SearchCriteria criteria);
}
