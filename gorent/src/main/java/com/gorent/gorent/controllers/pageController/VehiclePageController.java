package com.gorent.gorent.controllers.pageController;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.configurations.VehicleCategoryConstants;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.services.VehicleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@Controller
public class VehiclePageController {
    private final VehicleService vehicleService;
    private final VehicleCategoryConstants vcc;

    public VehiclePageController(VehicleService vehicleService, VehicleCategoryConstants vcc) {
        this.vehicleService = vehicleService;
        this.vcc = vcc;
    }

    @GetMapping({ "/browse", "/browse/{page}" })
    public String browsePage(@PathVariable(name = "page", required = false) @Positive Integer page, Model model) {
        model.addAttribute("vehicles",
                new PagedModel<>(
                        vehicleService.getVehicleSummaries(page != null ? page : 1,
                                List.of(Vehicle.VehicleStatus.RENTABLE))));
        return "browse";
    }

    @GetMapping({ "/search", "/search/{page}" })
    public String searchPage(
            @PathVariable(name = "page", required = false) @Positive Integer page,
            @Valid @ModelAttribute("conditions") VehicleSearchCondition conditions,
            BindingResult bindingResult,
            Model model) {

        int currentPage = (page == null) ? 1 : page;
        model.addAttribute("page", currentPage);

        if (bindingResult.hasErrors()) {
            return "search";
        }

        model.addAttribute("vehicles", new PagedModel<>(
                vehicleService.searchVehicles(
                        page != null ? page : 1,
                        conditions)));
        return "search";
    }

    @GetMapping("/vehicle/{id}")
    public String vehiclePage(@PathVariable("id") Long vehicleId, Model model, Authentication auth) {
        model.addAttribute("vehicle", vehicleService.getVehicle(vehicleId));
        model.addAttribute("viewer", new Object() {
            private boolean authenticated = auth != null;
            public boolean isAuthenticated() {
                return authenticated;
            }
            public void setAuthenticated(boolean authenticated) {
                this.authenticated = authenticated;
            }
            private Long userId = auth != null ? Long.parseLong(auth.getName()) : null;
            public Long getUserId() {
                return userId;
            }
            public void setUserId(Long userId) {
                this.userId = userId;
            }
        });
        return "vehicle";
    }

    @GetMapping("/vehicle/add")
    public String vehicleAddPage(Model model) {
        model.addAttribute("categories", vcc.all());
        return "addVehicle";
    }
}
