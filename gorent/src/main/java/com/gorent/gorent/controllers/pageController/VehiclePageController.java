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
    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.AvatarService avatarService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.CommentService commentService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.ReviewService reviewService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.RegionRepository regionRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.UserRepository users;
    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.StreetRepository streets;

    private final VehicleService vehicleService;
    private final VehicleCategoryConstants vcc;
    private final com.gorent.gorent.services.RentNReturnService rentService;

    private final com.gorent.gorent.configurations.CityConstants cityConstants;

    public VehiclePageController(VehicleService vehicleService, VehicleCategoryConstants vcc,
            com.gorent.gorent.services.RentNReturnService rentService,
            com.gorent.gorent.configurations.CityConstants cityConstants) {
        this.cityConstants = cityConstants;
        this.rentService = rentService;
        this.vehicleService = vehicleService;
        this.vcc = vcc;
    }

    /** One page for finding vehicles: search box, filters, sorting. (The old Search page now redirects here.) */
    @GetMapping("/browse")
    public String browsePage(Model model) {
        model.addAttribute("categories", vcc.all());
        model.addAttribute("cities", cityConstants.all());
        model.addAttribute("regions", regionRepository.findAllByOrderByNameAsc());
        return "browse";
    }

    @GetMapping("/browse/{page}")
    public String browsePageOld(@PathVariable("page") Integer page) {
        return "redirect:/browse?page=" + (page == null || page < 1 ? 1 : page);
    }

    @GetMapping({ "/search", "/search/{page}" })
    public String searchRedirect(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String owner,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String brand,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String model,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Long category,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String minBaseDailyPrice,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String maxBaseDailyPrice) {
        var ub = org.springframework.web.util.UriComponentsBuilder.fromPath("/browse");
        String q = String.join(" ", java.util.stream.Stream.of(owner, brand, model)
                .filter(x -> x != null && !x.isBlank()).toList());
        if (!q.isBlank()) ub.queryParam("q", q);
        if (category != null) ub.queryParam("category", category);
        if (minBaseDailyPrice != null && !minBaseDailyPrice.isBlank()) ub.queryParam("minPrice", minBaseDailyPrice);
        if (maxBaseDailyPrice != null && !maxBaseDailyPrice.isBlank()) ub.queryParam("maxPrice", maxBaseDailyPrice);
        return "redirect:" + ub.build().encode().toUriString();
    }

    @GetMapping("/map")
    public String mapPage() {
        return "map";
    }

    @GetMapping("/vehicle/{id}")
    public String vehiclePage(@PathVariable("id") Long vehicleId, Model model, Authentication auth) {
        var vehicle = vehicleService.getVehicle(vehicleId);
        Long userId = auth != null ? Long.parseLong(auth.getName()) : null;
        model.addAttribute("vehicle", vehicle);
        model.addAttribute("imageUrls", vehicleService.getImageUrls(vehicleId));
        model.addAttribute("vehicleAttributes", vehicleService.getVehicleAttributes(vehicleId));
        model.addAttribute("viewer", rentService.viewerInfo(userId, vehicleId));
        model.addAttribute("isAdmin", vehicleService.isAdmin(userId));
        model.addAttribute("ownerAvatarUrl", vehicle.userId() == null ? null : avatarService.url(vehicle.userId()));
        model.addAttribute("ownerDisplay", vehicle.userId() == null ? vehicle.username() : vehicleService.displayName(vehicle.userId(), vehicle.username()));
        String ownerUn = vehicle.username() == null ? "" : vehicle.username();
        model.addAttribute("ownerInitials", ownerUn.length() >= 2 ? ownerUn.substring(0, 2).toUpperCase() : ownerUn.toUpperCase());
        model.addAttribute("comments", commentService.list(vehicleId, userId));
        if (vehicle.userId() != null) model.addAttribute("ownerRating", reviewService.ownerRating(vehicle.userId()));
        model.addAttribute("serverNowMillis", System.currentTimeMillis());
        model.addAttribute("categories", vcc.all());
        addLocationLists(model);
        Long rentRequestId = rentService.currentRentalRequestId(vehicleId);
        if (rentRequestId != null)
            model.addAttribute("rental", new RentalRef(rentRequestId));
        var unavailable = vehicleService.getUnavailable(vehicleId);
        if (unavailable != null && vehicle.vehicleStatus() == Vehicle.VehicleStatus.NOT_RENTABLE)
            model.addAttribute("unavailable", unavailable);
        return "vehicle";
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.configurations.StreetConstants streetConstants;

    private void addLocationLists(Model model) {
        model.addAttribute("regions", regionRepository.findAllByOrderByNameAsc());
        model.addAttribute("cities", cityConstants.all());
        model.addAttribute("streets", streetConstants.all());
    }

    public record RentalRef(Long rentRequestId) {
    }

    @GetMapping("/vehicle/add")
    public String vehicleAddPage(Model model, org.springframework.security.core.Authentication auth) {
        model.addAttribute("categories", vcc.all());
        // a vehicle is shown in its owner's city: tell the owner which one that is (or that none is set yet)
        String ownerCity = null;
        var u = users.findById(Long.parseLong(auth.getName())).orElse(null);
        if (u != null && u.getStreet() != null) {
            var sd = streets.findDetailsById(u.getStreet().getId()).orElse(null);
            if (sd != null && !"Not specified".equals(sd.name()))
                ownerCity = cityConstants.all().stream().filter(c -> c.id().equals(sd.cityId()))
                        .map(c -> c.name()).findFirst().orElse(null);
        }
        model.addAttribute("ownerCity", ownerCity);
        return "addVehicle";
    }
}
