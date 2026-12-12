package com.gorent.gorent.controllers.pageController;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gorent.gorent.entity.RentRequestView;
import com.gorent.gorent.services.RentNReturnService;
import com.gorent.gorent.services.VehicleService;

@Controller
public class RentAndReturnPages {
    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.ReviewService reviewService;


    private final RentNReturnService rentService;
    private final VehicleService vehicleService;

    public RentAndReturnPages(RentNReturnService rentService, VehicleService vehicleService) {
        this.rentService = rentService;
        this.vehicleService = vehicleService;
    }

    @GetMapping("/rent/{id}")
    public String rentPage(@PathVariable("id") Long vehicleId, Model model) {
        model.addAttribute("vehicle", vehicleService.getVehicle(vehicleId));
        model.addAttribute("imageUrls", vehicleService.getImageUrls(vehicleId));
        return "rent";
    }

    @GetMapping("/return/{id}")
    public String returnPage(@PathVariable("id") Long rentRequestId, Model model, Authentication auth) {
        RentRequestView view = rentService.getView(Long.parseLong(auth.getName()), rentRequestId);
        model.addAttribute("request", view);
        long diff = view.endDate() == null ? 0
                : java.time.temporal.ChronoUnit.DAYS.between(view.endDate(), java.time.LocalDate.now()); // >0 late, <0 early
        model.addAttribute("returnKind", diff < 0 ? "EARLY" : diff > 0 ? "LATE" : "ON_TIME");
        model.addAttribute("returnLabel", diff < 0 ? "Return early" : diff > 0 ? "Return late" : "Return");
        model.addAttribute("returnDiff", Math.abs(diff));
        model.addAttribute("minExtendDate", view.endDate() == null ? null : view.endDate().plusDays(1));
        return "return";
    }

    @GetMapping({ "/rent-request", "/rent-requests" })
    public String rentRequestsPage() {
        return "rent-requests";
    }

    @GetMapping("/rent-request/{id}")
    public String rentRequestPage(@PathVariable("id") Long rentRequestId, Model model, Authentication auth) {
        RentRequestView view = rentService.getView(Long.parseLong(auth.getName()), rentRequestId);
        model.addAttribute("request", view);
        long diff = view.endDate() == null || view.returnDate() == null ? 0
                : java.time.temporal.ChronoUnit.DAYS.between(view.endDate(), view.returnDate()); // >0 late, <0 early
        model.addAttribute("returnDiff", Math.abs(diff));
        model.addAttribute("review", reviewService.forRequest(rentRequestId));
        model.addAttribute("returnLate", diff > 0);
        model.addAttribute("returnEarly", diff < 0);
        return "rent-request";
    }

    @GetMapping({ "/return-request", "/return-requests" })
    public String returnRequestsPage() {
        return "return-requests";
    }

    @GetMapping("/return-request/{id}")
    public String returnRequestPage(@PathVariable("id") Long rentRequestId) {
        return "redirect:/rent-request/" + rentRequestId;
    }
}
