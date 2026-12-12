package com.gorent.gorent.controllers.pageController;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.services.SessionService;
import com.gorent.gorent.services.UserService;
import com.gorent.gorent.services.VehicleService;

@Controller 
public class UserPageController {
    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.AvatarService avatarService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.ReviewService reviewService;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager em;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.StreetRepository streetRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.RegionRepository regionRepository;

    private final UserService userService;
    private final SessionService sessionService;
    private final VehicleService vehicleService;
    private final com.gorent.gorent.repository.UserRepository userRepository;
    private final com.gorent.gorent.configurations.CityConstants cityConstants;
    private final com.gorent.gorent.configurations.StreetConstants streetConstants;

    public UserPageController(UserService userService, SessionService sessionService, VehicleService vehicleService,
            com.gorent.gorent.repository.UserRepository userRepository,
            com.gorent.gorent.configurations.CityConstants cityConstants,
            com.gorent.gorent.configurations.StreetConstants streetConstants) {
        this.cityConstants = cityConstants;
        this.streetConstants = streetConstants;
        this.userRepository = userRepository;
        this.userService = userService;
        this.sessionService = sessionService;
        this.vehicleService = vehicleService;
    }

    @GetMapping ("/user/{id}")
    public String getUserProfile(@PathVariable ("id") Long id, Model model, Authentication auth){
        return profile(model, auth, userService.getUserDetails(id).username());
    }

    @GetMapping ("/my-profile")
    public String getUsersProfile(Model model, Authentication auth,
            @org.springframework.web.bind.annotation.RequestParam(name = "user", required = false) String other){
        return profile(model, auth, other);
    }

    private String profile(Model model, Authentication auth, String otherUsername) {
        Long me = Long.parseLong(auth.getName());
        UserDetails d = userService.getUserDetails(me);
        String full = d.firstName() + " " + d.lastName();
        model.addAttribute("myProfile", new com.gorent.gorent.entity.ProfileViews.MyProfile(full, d.firstName(), d.lastName(),
                d.firstName(), d.username(), d.email(), d.phone(), d.dob(), "VERIFIED", null, d.street(), d.city()));
        model.addAttribute("otherUsers", userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(me))
                .map(u -> new com.gorent.gorent.entity.ProfileViews.UserOption(u.getUsername(),
                        u.getNickname() != null ? u.getNickname() : u.getFirstName()))
                .toList());
        if (otherUsername != null && !otherUsername.isBlank() && !otherUsername.equals(d.username())) {
            UserDetails o = userService.getUserDetails(otherUsername);
            boolean realName = Boolean.TRUE.equals(o.showRealName());
            model.addAttribute("otherProfile", new com.gorent.gorent.entity.ProfileViews.OtherProfile(
                    o.firstName() + " " + o.lastName(), realName, o.firstName(), o.username(),
                    o.email(), Boolean.TRUE.equals(o.showEmail()), o.phone(), Boolean.TRUE.equals(o.showPhone()),
                    o.dob(), false, o.street(), o.city(), Boolean.TRUE.equals(o.showLocation()), "VERIFIED", null));
        }
        return "profile";
    }

    /** A member's public page: shows only what their privacy settings allow (everything, for your own page). */
    @GetMapping("/users/{username}")
    public String publicProfile(@PathVariable("username") String username, Model model, Authentication auth) {
        Long me = Long.parseLong(auth.getName());
        UserDetails d = userService.getUserDetails(username);
        com.gorent.gorent.entity.User u = userRepository.findById(d.id())
                .orElseThrow(() -> new com.gorent.gorent.exceptions.ResourceNotFoundException("User", username));
        boolean own = d.id().equals(me);
        boolean realName = own || Boolean.TRUE.equals(u.getShowRealName());
        String nick = u.getNickname() != null && !u.getNickname().isBlank() ? u.getNickname() : d.username();
        String display = realName ? d.firstName() + " " + d.lastName() : nick;
        java.util.Map<String, Object> p = new java.util.LinkedHashMap<>();
        p.put("own", own);
        p.put("username", d.username());
        p.put("displayName", display);
        p.put("nickname", u.getNickname());
        String un0 = d.username();
        p.put("initials", un0.length() >= 2 ? un0.substring(0, 2).toUpperCase() : un0.toUpperCase());
        p.put("avatarUrl", avatarService.url(u.getId()));
        p.put("phone", d.phone());
        p.put("showPhone", own || Boolean.TRUE.equals(u.getShowPhone()));
        p.put("email", d.email());
        p.put("showEmail", own || Boolean.TRUE.equals(u.getShowEmail()));
        String loc = d.city() == null ? "" : d.city();
        try {
            var rows = em.createQuery("select r.name from User x join x.street st join st.city c join c.region r where x.id = :id", String.class)
                    .setParameter("id", u.getId()).getResultList();
            if (!rows.isEmpty() && rows.get(0) != null && !rows.get(0).isBlank() && !loc.isEmpty())
                loc = loc + ", " + rows.get(0);
        } catch (RuntimeException ignored) { }
        p.put("location", loc);
        var rt = reviewService.ownerRating(u.getId());
        p.put("ratingAvg", rt.get("avg"));
        p.put("ratingCount", rt.get("count"));
        p.put("showLocation", own || Boolean.TRUE.equals(u.getShowLocation()));
        p.put("dob", d.dob());
        p.put("showDob", own || Boolean.TRUE.equals(u.getShowDob()));
        p.put("showRealName", realName);
        p.put("joined", u.getCreatedAt() == null ? null : u.getCreatedAt().toLocalDate());
        String phoneDigits = d.phone() == null ? "" : d.phone().replaceAll("[^0-9]", "");
        p.put("whatsapp", phoneDigits);
        model.addAttribute("pub", p);
        model.addAttribute("pubVehicles", vehicleService.getUserVehicles(d.id(), List.of(Vehicle.VehicleStatus.RENTABLE)));
        return "user-profile";
    }

    @GetMapping ("/settings")
    public String getSettingsPage(Model model, Authentication auth){
        var u = userRepository.findById(Long.parseLong(auth.getName())).orElseThrow();
        java.util.Map<String, Object> me = new java.util.LinkedHashMap<>();
        me.put("firstName", u.getFirstName());
        me.put("lastName", u.getLastName());
        me.put("nickname", u.getNickname());
        me.put("phone", u.getPhone());
        me.put("dob", u.getDob() == null ? "" : u.getDob().toString());
        Long sid = u.getStreet() == null ? null : u.getStreet().getId();
        if (sid != null && streetRepository.findDetailsById(sid).map(sd -> "Not specified".equals(sd.name())).orElse(false)) sid = null;
        me.put("streetId", sid);
        model.addAttribute("me", me);
        model.addAttribute("myAvatarUrl", avatarService.url(u.getId()));
        String myUn = u.getUsername();
        model.addAttribute("myInitials", myUn.length() >= 2 ? myUn.substring(0, 2).toUpperCase() : myUn.toUpperCase());
        model.addAttribute("cities", cityConstants.all());
        model.addAttribute("streets", streetConstants.all());
        model.addAttribute("regions", regionRepository.findAllByOrderByNameAsc());
        return "settings";
    }

    @GetMapping ("/dashboard")
    public String getDashboardPage(Model model, Authentication auth){
        Long userId = Long.parseLong(auth.getName());
        UserDetails user = userService.getUserDetails(userId);
        model.addAttribute("displayName", user.firstName() + " " + user.lastName());
        model.addAttribute("username", user.username());
        model.addAttribute("missingPhone", user.phone() == null || user.phone().isBlank());
        model.addAttribute("rentable", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.RENTABLE)));
        model.addAttribute("rented", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.RENTED)));
        model.addAttribute("not_rentable", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.NOT_RENTABLE)));
        return "dashboard";
    }
}
