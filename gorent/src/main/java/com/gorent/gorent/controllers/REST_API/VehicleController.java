package com.gorent.gorent.controllers.REST_API;

import java.time.Instant;
import java.util.List;

import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.VehicleModificationRequest;
import com.gorent.gorent.DTOs.VehicleSearchConditionApi;
import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleAttributeDetails;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleMapPin;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.services.VehicleService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {
    private final VehicleService vehicleService;

    private final com.gorent.gorent.services.VehicleImageService imageService;

    private final com.gorent.gorent.services.VehicleFinder finder;

    public VehicleController(VehicleService vehicleService, com.gorent.gorent.services.VehicleImageService imageService,
            com.gorent.gorent.services.VehicleFinder finder) {
        this.finder = finder;
        this.vehicleService = vehicleService;
        this.imageService = imageService;
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<VehicleDetails> getVehicle(@Valid @PathVariable("id") @PositiveOrZero Long vehicleId) {
        return ResponseEntity.ok(vehicleService.getVehicle(vehicleId));
    }

    @GetMapping("/get-short/{id}")
    public ResponseEntity<VehicleSummary> getVehicleShort(@Valid @PathVariable("id") @PositiveOrZero Long vehicleId) {
        return ResponseEntity.ok(vehicleService.getVehicleSummary(vehicleId));
    }

    @GetMapping("/get-attributes/{id}")
    public ResponseEntity<List<VehicleAttributeDetails>> getVehicleAttributes(
            @Valid @PathVariable("id") Long vehicleId) {
        return ResponseEntity.ok(vehicleService.getVehicleAttributes(vehicleId));
    }

    @GetMapping("/map")
    public List<VehicleMapPin> mapPins() {
        return vehicleService.getMapPins();
    }

    @GetMapping("/browse")
    public PagedModel<VehicleSummary> browseVehicles(
            @Valid @RequestParam(defaultValue = "1") @PositiveOrZero Integer page) {
        return new PagedModel<>(vehicleService.getVehicleSummaries(page, List.of(Vehicle.VehicleStatus.RENTABLE)));
    }

    /** The Browse page's search: text, category, city, price range, sorting (12 per page). */
    @GetMapping("/find")
    public PagedModel<VehicleSummary> findVehicles(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) Long region,
            @RequestParam(required = false) Long city,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "1") Integer page) {
        if (q != null && q.length() > 60) q = q.substring(0, 60);
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            var t = minPrice; minPrice = maxPrice; maxPrice = t;
        }
        return new PagedModel<>(finder.find(
                new com.gorent.gorent.services.VehicleFinder.Filter(q, category, region, city, minPrice, maxPrice, sort),
                page == null ? 1 : page));
    }

    @GetMapping("/search")
    public PagedModel<VehicleSummary> searchVehicles(
            @Valid @org.springframework.web.bind.annotation.ModelAttribute VehicleSearchConditionApi vehicleSearchCondition) {
        return new PagedModel<>(
                vehicleService.searchVehicles(vehicleSearchCondition.getPage(), vehicleSearchCondition));
    }

    @PostMapping(path = "/add", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<java.util.Map<String, Long>> addVehicle(@Valid @ModelAttribute VehicleSubmissionRequest subReq,
            Authentication auth) {
        Long id = vehicleService.createVehicle(Long.parseLong(auth.getName()), subReq);
        try {
            imageService.store(id, subReq.getImages());
        } catch (RuntimeException e) {
            vehicleService.deleteVehicle(id); // do not leave a vehicle without its photos
            throw e;
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("id", id));
    }

    public record StatusRequest(Long vehicleId, Boolean temporary, String reason, java.time.LocalDate endDate) {
    }

    @PostMapping("/to-rentable")
    public ResponseEntity<Void> toRentable(@RequestBody StatusRequest body, Authentication auth) {
        if (body.vehicleId() == null || !vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), body.vehicleId()))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        vehicleService.makeRentable(body.vehicleId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/to-unavailable")
    public ResponseEntity<Void> toUnavailable(@RequestBody StatusRequest body, Authentication auth) {
        if (body.vehicleId() == null || !vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), body.vehicleId()))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        vehicleService.makeUnavailable(body.vehicleId(), Boolean.TRUE.equals(body.temporary()), body.reason(), body.endDate());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> deleteVehicle(@Valid @RequestBody @PositiveOrZero Long vehicleId, Authentication auth) {
        Long me = Long.parseLong(auth.getName());
        boolean admin = vehicleService.isAdmin(me);
        if (admin || vehicleService.userOwnsVehicle(me, vehicleId)) {
            if (!admin) vehicleService.assertDeletable(vehicleId);
            imageService.deleteFiles(vehicleId);
            vehicleService.deleteVehicle(vehicleId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping("/modify")
    public ResponseEntity<Void> modifyVehicle(@Valid @RequestBody VehicleModificationRequest vehicleModificationRequest,
            Authentication auth) {
        if (vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), vehicleModificationRequest.getId())) {
            vehicleService.assertEditable(vehicleModificationRequest.getId());
            vehicleService.modifyVehicle(vehicleModificationRequest, null);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping(path = "/{id}/images", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addImages(@org.springframework.web.bind.annotation.PathVariable("id") Long id,
            @org.springframework.web.bind.annotation.RequestParam("images") java.util.List<org.springframework.web.multipart.MultipartFile> files,
            Authentication auth) {
        if (!vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), id))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        vehicleService.assertEditable(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(imageService.store(id, files));
    }

    @GetMapping("/{id}/images")
    public java.util.List<com.gorent.gorent.services.VehicleImageService.ImageInfo> listImages(
            @org.springframework.web.bind.annotation.PathVariable("id") Long id) {
        return imageService.list(id);
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@org.springframework.web.bind.annotation.PathVariable("id") Long id,
            @org.springframework.web.bind.annotation.PathVariable("imageId") Long imageId, Authentication auth) {
        if (!vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), id))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        vehicleService.assertEditable(id);
        imageService.delete(id, imageId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images/{imageId}/cover")
    public ResponseEntity<Void> coverImage(@org.springframework.web.bind.annotation.PathVariable("id") Long id,
            @org.springframework.web.bind.annotation.PathVariable("imageId") Long imageId, Authentication auth) {
        if (!vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), id))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        vehicleService.assertEditable(id);
        imageService.makeCover(id, imageId);
        return ResponseEntity.noContent().build();
    }
}
