package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.VehicleModificationRequest;
import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleAttributeDetails;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleMapPin;
import com.gorent.gorent.repository.VehicleImageRepository;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.entity.Vehicle.VehicleStatus;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleAttributeRepository;
import com.gorent.gorent.repository.VehicleCategoryRepository;
import com.gorent.gorent.repository.VehicleRepository;

@Service
public class VehicleService {
    private final com.gorent.gorent.repository.StreetRepository streetRepo;
    private final VehicleRepository vehicleRepo;
    private final UserRepository userRepo;
    private final VehicleCategoryRepository vehicleCategoryRepo;
    private final VehicleAttributeRepository vehicleAttrRepo;
    private final VehicleImageRepository vehicleImageRepo;
    private final com.gorent.gorent.repository.VehicleAvailabilityBlockRepository availabilityRepo;

    public VehicleService(VehicleRepository vehicleRepo, UserRepository userRepo,
            VehicleCategoryRepository vehicleCategoryRepo, VehicleAttributeRepository vehicleAttrRepo,
            VehicleImageRepository vehicleImageRepo,
            com.gorent.gorent.repository.VehicleAvailabilityBlockRepository availabilityRepo,
            com.gorent.gorent.repository.StreetRepository streetRepo) {
        this.streetRepo = streetRepo;
        this.availabilityRepo = availabilityRepo;
        this.vehicleRepo = vehicleRepo;
        this.userRepo = userRepo;
        this.vehicleCategoryRepo = vehicleCategoryRepo;
        this.vehicleAttrRepo = vehicleAttrRepo;
        this.vehicleImageRepo = vehicleImageRepo;
    }

    public List<String> getImageUrls(Long vehicleId) {
        return vehicleImageRepo.findByVehicleIdOrderByThumbnailDesc(vehicleId).stream()
                .map(i -> "/vehicle-images/" + i.getImagePath()).toList();
    }

    public com.gorent.gorent.entity.UnavailableInfo getUnavailable(Long vehicleId) {
        return availabilityRepo.findByVehicleId(vehicleId).stream()
                .max(java.util.Comparator.comparing(b -> b.getEndDate()))
                .map(b -> new com.gorent.gorent.entity.UnavailableInfo(b.getReason(), b.getStartDate(), b.getEndDate()))
                .orElse(null);
    }

    public List<VehicleMapPin> getMapPins() {
        return vehicleRepo.findMapPins(List.of(Vehicle.VehicleStatus.RENTABLE));
    }

    public VehicleDetails getVehicle(Long id) {
        VehicleDetails vehicleInfo = vehicleRepo.findDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public VehicleSummary getVehicleSummary(Long id) {
        VehicleSummary vehicleInfo = vehicleRepo.findSummaryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public Page<VehicleSummary> getVehicleSummaries(Integer page, Collection<Vehicle.VehicleStatus> vehicleStatuses) {
        return vehicleRepo.findSummaries(vehicleStatuses, PageRequest.of(page - 1, 20, Sort.by("id")));
    }

    public Page<VehicleSummary> searchVehicles(Integer page, VehicleSearchCondition vsc) {
        return vehicleRepo.search(vsc, PageRequest.of(page - 1, 20, Sort.by("id")));
    }

    public List<VehicleSummary> getUserVehicles(Long userId, Collection<Vehicle.VehicleStatus> statuses) {
        return vehicleRepo.findSummariesByOwnerIdAndVehicleStatusIn(userId, statuses);
    }

    @Transactional
    public Long createVehicle(Long userId, VehicleSubmissionRequest req) {
        User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
        // a vehicle is shown in its owner's city, so the owner must have one
        if (user.getStreet() == null || "Not specified".equals(user.getStreet().getName()))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "Set your city in Settings before adding a vehicle");
        Vehicle vehicle = new Vehicle(
                user,
                vehicleCategoryRepo.getReferenceById(req.getCategory()),
                req.getMake(),
                req.getModel(),
                req.getOwnershipYear(),
                req.getBaseDailyPrice(),
                req.getDescription());
        vehicle.setVehicleStatus(req.isAvailable() ? Vehicle.VehicleStatus.RENTABLE : Vehicle.VehicleStatus.NOT_RENTABLE);
        vehicle = vehicleRepo.save(vehicle);
        if (req.getVehicleAttributes() != null)
            for (var a : req.getVehicleAttributes())
                saveAttribute(vehicle, a);
        return vehicle.getId();
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private void saveAttribute(Vehicle vehicle, com.gorent.gorent.DTOs.VehicleAttributeDTO dto) {
        com.gorent.gorent.entity.VehicleAttribute a = new com.gorent.gorent.entity.VehicleAttribute();
        a.setVehicle(vehicle);
        a.setAttributeName(dto.getName().trim());
        a.setValueText(dto.getValueText());
        a.setValueNumber(dto.getValueNumber());
        a.setUnit(dto.getUnit());
        vehicleAttrRepo.save(a);
    }

    @Transactional
    public void makeRentable(Long vehicleId) {
        Vehicle v = vehicleRepo.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        if (v.getVehicleStatus() == Vehicle.VehicleStatus.RENTED)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "A rented vehicle cannot be changed");
        v.setVehicleStatus(Vehicle.VehicleStatus.RENTABLE);
        vehicleRepo.save(v);
        availabilityRepo.deleteAll(availabilityRepo.findByVehicleId(vehicleId));
    }

    @Transactional
    public void makeUnavailable(Long vehicleId, boolean temporary, String reason, java.time.LocalDate endDate) {
        Vehicle v = vehicleRepo.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        if (v.getVehicleStatus() == Vehicle.VehicleStatus.RENTED)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "A rented vehicle cannot be changed");
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate end = temporary ? endDate : java.time.LocalDate.of(2099, 12, 31);
        if (temporary && (end == null || end.isBefore(today)))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Choose an end date that is today or later");
        v.setVehicleStatus(Vehicle.VehicleStatus.NOT_RENTABLE);
        vehicleRepo.save(v);
        availabilityRepo.deleteAll(availabilityRepo.findByVehicleId(vehicleId));
        com.gorent.gorent.entity.VehicleAvailabilityBlock b = new com.gorent.gorent.entity.VehicleAvailabilityBlock();
        b.setVehicle(v);
        b.setStartDate(today);
        b.setEndDate(end);
        b.setReason(reason == null || reason.isBlank() ? "Not specified" : reason.trim());
        availabilityRepo.save(b);
    }

    @org.springframework.beans.factory.annotation.Value("${app.admin-emails:husamalibk@gmail.com}")
    private String adminEmails;

    /** Admins (emails listed in app.admin-emails / APP_ADMIN_EMAILS) may delete any vehicle. */
    public boolean isAdmin(Long userId) {
        if (userId == null) return false;
        var rows = em.createQuery("select lower(u.email) from User u where u.id = :id", String.class)
                .setParameter("id", userId).getResultList();
        if (rows.isEmpty()) return false;
        for (String a : adminEmails.split(",")) if (a.trim().toLowerCase().equals(rows.get(0))) return true;
        return false;
    }

    /** The nickname when the member set one, otherwise the username. */
    public String displayName(Long userId, String fallback) {
        var rows = em.createQuery("select u.nickname from User u where u.id = :id", String.class)
                .setParameter("id", userId).getResultList();
        return rows.isEmpty() || rows.get(0) == null || rows.get(0).isBlank() ? fallback : rows.get(0);
    }

    public boolean userOwnsVehicle(Long userId, Long vehicleId) {
        return vehicleRepo.existsByOwnerIdAndId(userId, vehicleId);
    }

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager em;

    public void assertDeletable(Long vehicleId) {
        Vehicle v = vehicleRepo.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        if (v.getVehicleStatus() == Vehicle.VehicleStatus.RENTED)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "This vehicle is currently rented and cannot be deleted until it is returned");
    }

    /** Details (name, description, price, attributes...) are frozen while the vehicle is rented. */
    public void assertEditable(Long vehicleId) {
        Vehicle v = vehicleRepo.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        if (v.getVehicleStatus() == Vehicle.VehicleStatus.RENTED)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "This vehicle is currently rented, so its details cannot be changed until it is returned");
    }

    @Transactional
    public void deleteVehicle(Long vehicleId) {
        String reqIds = "(select r.requestId from RentRequest r where r.vehicle.id = :id)";
        em.createQuery("delete from ReturnRequest x where x.request.requestId in " + reqIds).setParameter("id", vehicleId).executeUpdate();
        em.createQuery("delete from RentalTerms x where x.request.requestId in " + reqIds).setParameter("id", vehicleId).executeUpdate();
        em.createQuery("delete from VehicleReview x where x.request.requestId in " + reqIds).setParameter("id", vehicleId).executeUpdate();
        em.createQuery("delete from RentRequest r where r.vehicle.id = :id").setParameter("id", vehicleId).executeUpdate();
        em.createQuery("delete from VehicleComment c where c.vehicleId = :id").setParameter("id", vehicleId).executeUpdate();
        em.flush();
        em.clear();
        vehicleRepo.deleteById(vehicleId);
    }

    @Transactional
    public void modifyVehicle(VehicleModificationRequest vmr, Vehicle.VehicleStatus vehicleStatus) {
        Vehicle vehicle = vehicleRepo.findById(vmr.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", vmr.getId()));
        boolean modified = false;
        if (vmr != null) {
            if (vmr.getCategory() != null) {
                vehicle.setCategory(vehicleCategoryRepo.getReferenceById(vmr.getCategory()));
                modified = true;
            }
            if (vmr.getOwnershipYear() != null) {
                vehicle.setOwnershipYear(vmr.getOwnershipYear());
                modified = true;
            }
            if (vmr.getDescription() != null) {
                if (vmr.getDescription().isBlank())
                    vehicle.setDescription(null);
                else
                    vehicle.setDescription(vmr.getDescription());
                modified = true;
            }
            if (vmr.getMake() != null) {
                vehicle.setMake(vmr.getMake());
                modified = true;
            }
            if (vmr.getModel() != null) {
                vehicle.setModel(vmr.getModel());
                modified = true;
            }
            if (vmr.getBaseDailyPrice() != null) {
                if (vmr.getBaseDailyPrice().equals(new BigDecimal("0.00")))
                    vehicle.setBaseDailyPrice(null);
                else
                    vehicle.setBaseDailyPrice(vmr.getBaseDailyPrice());
                modified = true;
            }
        }
        if (vehicleStatus != null) {
            vehicle.setVehicleStatus(vehicleStatus);
            modified = true;
        }
        if (vmr.getRemove() != null) {
            for (Long attrId : vmr.getRemove()) {
                vehicleAttrRepo.findById(attrId)
                        .filter(a -> a.getVehicle().getId().equals(vehicle.getId()))
                        .ifPresent(vehicleAttrRepo::delete);
                modified = true;
            }
        }
        if (vmr.getAdd() != null && !vmr.getAdd().isEmpty()) {
            vehicleAttrRepo.flush();
            long current = vehicleAttrRepo.findByVehicleId(vehicle.getId()).size();
            if (current + vmr.getAdd().size() > 10)
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "A vehicle can have at most 10 attributes");
            for (var dto : vmr.getAdd())
                saveAttribute(vehicle, dto);
            modified = true;
        }
        if (modified)
            vehicleRepo.save(vehicle);

    }

    public List<VehicleAttributeDetails> getVehicleAttributes(Long vehicleId){
        return vehicleAttrRepo.findVehicleAttributeDetailsByVehicleId(vehicleId);
    }

    public List<VehicleAttributeDetails> getVehicleAttribute(Long vehicleId, String attributeName){
        return vehicleAttrRepo.findVehicleAttributeDetailsByVehicleIdAndAttributeName(vehicleId, attributeName);
    }

    public Long amountOfRentedVehicleOfUser(Long userId){
        return vehicleRepo.countByOwnerIdAndVehicleStatus(userId, VehicleStatus.RENTED);
    }
}
