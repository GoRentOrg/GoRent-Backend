package com.gorent.gorent.controllers.REST_API;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.entity.RentRequestView;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.repository.VehicleAttributeRepository;
import com.gorent.gorent.repository.VehicleImageRepository;
import com.gorent.gorent.repository.VehicleRepository;
import com.gorent.gorent.services.RentNReturnService;

/** Everything the dashboard shows: my vehicles (with photo, details, renter and days left) and what I am renting. */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private static final Set<String> LIVE = Set.of("CONFIRMED", "ACTIVE", "RETURN_PENDING");

    private final VehicleRepository vehicles;
    private final VehicleAttributeRepository attributes;
    private final VehicleImageRepository images;
    private final RentNReturnService rentService;

    public DashboardController(VehicleRepository vehicles, VehicleAttributeRepository attributes,
            VehicleImageRepository images, RentNReturnService rentService) {
        this.vehicles = vehicles;
        this.attributes = attributes;
        this.images = images;
        this.rentService = rentService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(Authentication auth) {
        Long me = Long.parseLong(auth.getName());

        Map<Long, RentRequestView> activeByVehicle = new LinkedHashMap<>();
        for (RentRequestView r : rentService.list(me, "owner", true)) {
            if (r.rentalStatus() != null && LIVE.contains(r.rentalStatus())) activeByVehicle.putIfAbsent(r.vehicleId(), r);
        }

        List<Map<String, Object>> owned = new ArrayList<>();
        for (Vehicle v : vehicles.findByOwnerId(me)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("vehicleId", v.getId());
            m.put("make", v.getMake());
            m.put("model", v.getModel());
            m.put("year", v.getOwnershipYear());
            m.put("dailyPrice", v.getBaseDailyPrice());
            m.put("category", v.getCategory() == null ? null : v.getCategory().getName());
            m.put("vehicleStatus", v.getVehicleStatus().name());
            m.put("thumbnailURL", images.findByVehicleIdAndThumbnail(v.getId(), true)
                    .map(i -> "/vehicle-images/" + i.getImagePath()).orElse(null));
            List<Map<String, Object>> attrs = new ArrayList<>();
            attributes.findByVehicleId(v.getId()).forEach(a -> {
                Map<String, Object> am = new LinkedHashMap<>();
                am.put("name", a.getAttributeName());
                String value = a.getValueText() != null ? a.getValueText()
                        : a.getValueNumber() == null ? "" : a.getValueNumber().stripTrailingZeros().toPlainString();
                am.put("value", a.getUnit() == null || a.getUnit().isBlank() ? value : value + " " + a.getUnit());
                attrs.add(am);
            });
            m.put("attributes", attrs);
            RentRequestView r = activeByVehicle.get(v.getId());
            if (r != null) {
                Map<String, Object> rm = new LinkedHashMap<>();
                rm.put("requestId", r.id());
                rm.put("renterUsername", r.renterUsername());
                rm.put("startDate", r.startDate());
                rm.put("endDate", r.endDate());
                rm.put("daysLeft", r.daysLeft());
                rm.put("rentalStatus", r.rentalStatus());
                rm.put("returnType", r.returnType());
                rm.put("extensionEnd", r.extensionEnd());
                rm.put("cost", r.cost());
                m.put("rental", rm);
            }
            owned.add(m);
        }

        List<Map<String, Object>> renting = new ArrayList<>();
        for (RentRequestView r : rentService.list(me, "renter", true)) {
            if (r.rentalStatus() == null || !LIVE.contains(r.rentalStatus())) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("requestId", r.id());
            m.put("vehicleId", r.vehicleId());
            m.put("vehicleName", r.vehicleName());
            m.put("thumbnailURL", r.thumbnailURL());
            m.put("ownerUsername", r.ownerUsername());
            m.put("startDate", r.startDate());
            m.put("endDate", r.endDate());
            m.put("daysLeft", r.daysLeft());
            m.put("rentalStatus", r.rentalStatus());
            m.put("cost", r.cost());
            renting.add(m);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("owned", owned);
        out.put("renting", renting);
        return out;
    }
}
