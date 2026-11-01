package com.gorent.gorent.controller;

import com.gorent.gorent.model.Vehicle;
import com.gorent.gorent.service.SearchCriteria;
import com.gorent.gorent.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP endpoints for discovering rentable vehicles — a light browse and a
 * full-criteria search — backed by {@link SearchService} (SRS §3.1.4.1–2).
 *
 * <p>Kept on its own {@code /api/search} base so the browse/search paths never
 * collide with {@code /api/vehicles/{id}}. Both only ever return rentable
 * vehicles.</p>
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /** Browse rentable vehicles, optionally narrowed by type and/or location. */
    @GetMapping("/browse")
    public ResponseEntity<List<Vehicle>> browse(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(searchService.browse(type, location, page, size));
    }

    /** Search rentable vehicles by required and advanced attributes. */
    @PostMapping
    public ResponseEntity<List<Vehicle>> search(@RequestBody SearchCriteria criteria) {
        return ResponseEntity.ok(searchService.search(criteria));
    }
}
