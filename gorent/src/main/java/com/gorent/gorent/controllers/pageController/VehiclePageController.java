package com.gorent.gorent.controllers.pageController;

import java.util.List;

import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.services.VehicleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@Controller
public class VehiclePageController {
    private final VehicleService vehicleService;

    public VehiclePageController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping({ "/browse", "/browse/{page}" })
    public String browsePage(@Valid  @PathVariable(name = "page", required = false) @Positive Integer page, Model model) {
        model.addAttribute("vehicles",
            new PagedModel<>(
            vehicleService.getVehicleSummaries(page != null? page : 0, List.of(Vehicle.VehicleStatus.RENTABLE)))
        );
        return "browse";
    }

    @GetMapping({ "/search", "/search/{page}/" })
    public String searchPage(@Valid @PathVariable(name = "page", required = false) @Positive Integer page,
            @Valid @RequestBody VehicleSearchCondition searchConditions, Model model ) {
        model.addAttribute("vehicles", new PagedModel<>(
            vehicleService.searchVehicles(
                page != null? page : 0,
                searchConditions)));
        return "search";
    }

    @GetMapping("/vehicle/{id}")
    public String vehiclePage(@PathVariable("id") Long vehicleId, Model model) {
        model.addAttribute("vehicle", vehicleService.getVehicle(vehicleId));
        return "vehicle";
    }

    @GetMapping("/vehicle/add")
    public String vehicleAddPage() {
        return "addVehicle";
    }
}
