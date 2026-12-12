package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.gorent.gorent.DTOs.RentRequestSubmission;
import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentRequest.RentalStatus;
import com.gorent.gorent.entity.RentRequest.RequestStatus;
import com.gorent.gorent.entity.RentRequestView;
import com.gorent.gorent.entity.RentalTerms;
import com.gorent.gorent.entity.ReturnRequest;
import com.gorent.gorent.entity.ReturnRequest.ReturnRequestStatus;
import com.gorent.gorent.entity.ReturnRequest.ReturnRequestType;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.Vehicle.VehicleStatus;
import com.gorent.gorent.entity.ViewerInfo;
import com.gorent.gorent.repository.RentRequestRepository;
import com.gorent.gorent.repository.RentalTermsRepository;
import com.gorent.gorent.repository.ReturnRequestRepository;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleAvailabilityBlockRepository;
import com.gorent.gorent.repository.VehicleImageRepository;
import com.gorent.gorent.repository.VehicleRepository;

/**
 * The rental workflow:
 * renter sends a request (dates + pickup point) -> owner accepts or declines ->
 * accepted rental is ACTIVE and the vehicle is RENTED -> renter asks to return ->
 * owner confirms the return -> rental COMPLETED and the vehicle is RENTABLE again.
 */
@Service
public class RentNReturnService {

    private static final int MAX_DAYS = 90;
    private static final int COOLDOWN_MINUTES = 10;
    private static final List<RequestStatus> OPEN = List.of(RequestStatus.PENDING, RequestStatus.NEGOTIATING);
    private static final List<RentalStatus> LIVE = List.of(RentalStatus.CONFIRMED, RentalStatus.ACTIVE, RentalStatus.RETURN_PENDING);

    private final RentRequestRepository requests;
    private final ReturnRequestRepository returns;
    private final RentalTermsRepository terms;
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final VehicleAvailabilityBlockRepository blocks;
    private final VehicleImageRepository images;
    private final NotificationService notifications;

    public RentNReturnService(RentRequestRepository requests, ReturnRequestRepository returns,
            RentalTermsRepository terms, VehicleRepository vehicles, UserRepository users,
            VehicleAvailabilityBlockRepository blocks, VehicleImageRepository images,
            NotificationService notifications) {
        this.notifications = notifications;
        this.requests = requests;
        this.returns = returns;
        this.terms = terms;
        this.vehicles = vehicles;
        this.users = users;
        this.blocks = blocks;
        this.images = images;
    }

    private static ResponseStatusException fail(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    // ------------------------------------------------------------------ renter

    @Transactional
    public Long sendRequest(Long renterId, RentRequestSubmission in) {
        Vehicle vehicle = vehicles.findById(in.getVehicleId())
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Vehicle not found"));
        if (vehicle.getOwner().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "You cannot rent your own vehicle");
        if (vehicle.getVehicleStatus() != VehicleStatus.RENTABLE
                || vehicle.getOwner().getAccountStatus() == com.gorent.gorent.entity.User.AccountStatus.DELETION_PENDING)
            throw fail(HttpStatus.CONFLICT, "This vehicle is not available for rent right now");

        LocalDate start = in.getStartDate(), end = in.getEndDate();
        if (start.isBefore(LocalDate.now()))
            throw fail(HttpStatus.BAD_REQUEST, "The start date cannot be in the past");
        if (end.isBefore(start))
            throw fail(HttpStatus.BAD_REQUEST, "The end date must be on or after the start date");
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > MAX_DAYS)
            throw fail(HttpStatus.BAD_REQUEST, "A rental can be at most " + MAX_DAYS + " days");

        if (requests.existsOpenFor(renterId, vehicle.getId(), OPEN))
            throw fail(HttpStatus.CONFLICT, "You already have an open request for this vehicle");
        requests.findFirstByRenterIdAndVehicleIdOrderByCreatedAtDesc(renterId, vehicle.getId())
                .filter(r -> r.getRequestStatus() == RequestStatus.DECLINED)
                .filter(r -> r.getExpiresAt() != null && r.getExpiresAt().isAfter(LocalDateTime.now()))
                .ifPresent(r -> { throw fail(HttpStatus.CONFLICT, "The owner declined your last request. Please wait before asking again."); });
        if (!requests.findConflictingRentals(vehicle.getId(), LIVE, start, end).isEmpty()
                || blocks.existsOverlap(vehicle.getId(), start, end))
            throw fail(HttpStatus.CONFLICT, "The vehicle is not available on those dates");

        BigDecimal daily = vehicle.getBaseDailyPrice() == null ? BigDecimal.ZERO : vehicle.getBaseDailyPrice();
        RentRequest req = new RentRequest(vehicle, users.getReferenceById(renterId),
                LocalDateTime.now().plusDays(7), in.getMessage() == null ? null : in.getMessage().trim());
        req = requests.save(req);
        RentalTerms t = new RentalTerms(req, start, end, daily.multiply(BigDecimal.valueOf(days)),
                in.getPickupLat(), in.getPickupLon());
        t.setRenterAcceptAt(LocalDateTime.now());
        terms.save(t);
        String renterName = users.findById(renterId).map(u -> u.getUsername()).orElse("Someone");
        notifications.notify(vehicle.getOwner().getId(),
                "New rent request from " + renterName + " for your " + vehicle.getMake() + " " + vehicle.getModel()
                        + " (" + start + " to " + end + ")",
                "/rent-request/" + req.getRequestId());
        return req.getRequestId();
    }

    @Transactional
    public void cancelRequest(Long renterId, Long requestId) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your request");
        if (!OPEN.contains(r.getRequestStatus()))
            throw fail(HttpStatus.CONFLICT, "Only open requests can be cancelled");
        r.setRequestStatus(RequestStatus.CANCELLED);
        requests.save(r);
    }

    /** The renter moves the pickup point while the request is open or the rental has not ended. */
    @Transactional
    public void changePickup(Long renterId, Long requestId, BigDecimal lat, BigDecimal lon) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your request");
        boolean open = OPEN.contains(r.getRequestStatus());
        boolean active = r.getRentalStatus() == RentalStatus.ACTIVE || r.getRentalStatus() == RentalStatus.RETURN_PENDING;
        if (!open && !active)
            throw fail(HttpStatus.CONFLICT, "The pickup point can only be changed on an open request or an active rental");
        if (lat == null || lon == null
                || lat.compareTo(new BigDecimal("-90")) < 0 || lat.compareTo(new BigDecimal("90")) > 0
                || lon.compareTo(new BigDecimal("-180")) < 0 || lon.compareTo(new BigDecimal("180")) > 0)
            throw fail(HttpStatus.BAD_REQUEST, "Choose a valid pickup point on the map");
        RentalTerms t = terms.findByRequest_RequestId(requestId)
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Rental terms not found"));
        t.setPickupLat(lat.setScale(6, java.math.RoundingMode.HALF_UP));
        t.setPickupLon(lon.setScale(6, java.math.RoundingMode.HALF_UP));
        terms.save(t);
        notifications.notify(r.getVehicle().getOwner().getId(),
                r.getRenter().getUsername() + " changed the pickup point for your " + carName(r.getVehicle()) + ".",
                "/rent-request/" + requestId);
    }

    /** The renter moves the point where the vehicle will be handed back (separate from the pickup point). */
    @Transactional
    public void changeReturnPoint(Long renterId, Long requestId, BigDecimal lat, BigDecimal lon) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your rental");
        if (lat == null || lon == null
                || lat.compareTo(new BigDecimal("-90")) < 0 || lat.compareTo(new BigDecimal("90")) > 0
                || lon.compareTo(new BigDecimal("-180")) < 0 || lon.compareTo(new BigDecimal("180")) > 0)
            throw fail(HttpStatus.BAD_REQUEST, "Choose a valid return point on the map");
        List<ReturnRequest> rets = returns.findOpenByRequest(requestId,
                List.of(ReturnRequestStatus.PENDING, ReturnRequestStatus.DELAYED));
        ReturnRequest rr = rets.stream().filter(x -> x.getRequestType() != ReturnRequestType.EXTENSION)
                .max(Comparator.comparing(ReturnRequest::getReturnRequestId))
                .orElseThrow(() -> fail(HttpStatus.CONFLICT, "There is no open return request to change"));
        rr.setPickupLat(lat.setScale(6, java.math.RoundingMode.HALF_UP));
        rr.setPickupLon(lon.setScale(6, java.math.RoundingMode.HALF_UP));
        returns.save(rr);
        notifications.notify(r.getVehicle().getOwner().getId(),
                r.getRenter().getUsername() + " changed the return point for your " + carName(r.getVehicle()) + ".",
                "/rent-request/" + requestId);
    }

    // ------------------------------------------------------------------- owner

    @Transactional
    public void acceptRequest(Long ownerId, Long requestId) {
        RentRequest r = find(requestId);
        Vehicle v = r.getVehicle();
        if (!v.getOwner().getId().equals(ownerId))
            throw fail(HttpStatus.FORBIDDEN, "This vehicle is not yours");
        if (!OPEN.contains(r.getRequestStatus()))
            throw fail(HttpStatus.CONFLICT, "This request is no longer open");
        if (v.getVehicleStatus() != VehicleStatus.RENTABLE)
            throw fail(HttpStatus.CONFLICT, "The vehicle is not available for rent");

        r.setRequestStatus(RequestStatus.CONFIRMED);
        r.setRentalStatus(RentalStatus.ACTIVE);
        requests.save(r);
        terms.findByRequest_RequestId(requestId).ifPresent(t -> {
            t.setOwnerAcceptAt(LocalDateTime.now());
            terms.save(t);
        });
        v.setVehicleStatus(VehicleStatus.RENTED);
        vehicles.save(v);

        // other people waiting for this vehicle are told no (without a cooldown)
        for (RentRequest other : requests.findAll()) {
            if (!other.getRequestId().equals(requestId)
                    && other.getVehicle().getId().equals(v.getId())
                    && OPEN.contains(other.getRequestStatus())) {
                other.setRequestStatus(RequestStatus.DECLINED);
                other.setExpiresAt(LocalDateTime.now());
                requests.save(other);
                notifications.notify(other.getRenter().getId(),
                        "Your request for the " + v.getMake() + " " + v.getModel() + " was declined (it was rented to someone else)",
                        "/rent-request/" + other.getRequestId());
            }
        }
        notifications.notify(r.getRenter().getId(),
                "Your request for the " + v.getMake() + " " + v.getModel() + " was accepted. The vehicle is yours for the agreed dates.",
                "/rent-request/" + requestId);
    }

    @Transactional
    public void declineRequest(Long ownerId, Long requestId, String reason) {
        RentRequest r = find(requestId);
        if (!r.getVehicle().getOwner().getId().equals(ownerId))
            throw fail(HttpStatus.FORBIDDEN, "This vehicle is not yours");
        if (!OPEN.contains(r.getRequestStatus()))
            throw fail(HttpStatus.CONFLICT, "This request is no longer open");
        r.setRequestStatus(RequestStatus.DECLINED);
        r.setExpiresAt(LocalDateTime.now().plusMinutes(COOLDOWN_MINUTES)); // end of the renter's cooldown
        String why = reason == null ? "" : reason.trim();
        if (why.length() > 300) why = why.substring(0, 300);
        r.setDeclineReason(why.isEmpty() ? null : why);
        requests.save(r);
        notifications.notify(r.getRenter().getId(),
                "Your request for the " + r.getVehicle().getMake() + " " + r.getVehicle().getModel()
                        + " was declined" + (why.isEmpty() ? "" : " (reason: " + why + ")")
                        + ". You can ask again in " + COOLDOWN_MINUTES + " minutes.",
                "/rent-request/" + requestId);
    }

    // ------------------------------------------------------------------ return

    private Optional<ReturnRequest> pendingExtension(Long requestId) {
        return returns.findOpenByRequest(requestId, List.of(ReturnRequestStatus.PENDING)).stream()
                .filter(x -> x.getRequestType() == ReturnRequestType.EXTENSION)
                .max(Comparator.comparing(ReturnRequest::getReturnRequestId));
    }

    private static String carName(Vehicle v) {
        return v.getMake() + " " + v.getModel();
    }

    /** The renter hands the vehicle back: early (before the end date), on time, or late (after it). */
    @Transactional
    public Long sendReturn(Long renterId, Long requestId,
            java.math.BigDecimal pickupLat, java.math.BigDecimal pickupLon) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your rental");
        if (r.getRentalStatus() != RentalStatus.ACTIVE)
            throw fail(HttpStatus.CONFLICT, "Only an active rental can be returned");

        // a waiting extension request is dropped when the renter decides to return instead
        pendingExtension(requestId).ifPresent(x -> {
            x.setRequestStatus(ReturnRequestStatus.CANCELLED);
            returns.save(x);
        });

        LocalDate today = LocalDate.now();
        LocalDate end = terms.findByRequest_RequestId(requestId).map(RentalTerms::getEndDate).orElse(today);
        ReturnRequest rr = new ReturnRequest();
        rr.setRequest(r);
        rr.setRequestType(today.isBefore(end) ? ReturnRequestType.EARLY
                : today.isAfter(end) ? ReturnRequestType.LATE : ReturnRequestType.ON_TIME);
        rr.setRequestStatus(ReturnRequestStatus.PENDING);
        rr.setProposedReturnDate(today);
        rr.setPickupLat(pickupLat);
        rr.setPickupLon(pickupLon);
        rr.setRenterConfirmAt(LocalDateTime.now());
        rr = returns.save(rr);

        r.setRentalStatus(RentalStatus.RETURN_PENDING);
        requests.save(r);
        String kind = rr.getRequestType() == ReturnRequestType.EARLY ? "an early return"
                : rr.getRequestType() == ReturnRequestType.LATE ? "a late return" : "a return";
        notifications.notify(r.getVehicle().getOwner().getId(),
                r.getRenter().getUsername() + " asked for " + kind + " of your " + carName(r.getVehicle())
                        + ". Confirm it and set any fee.",
                "/rent-request/" + requestId);
        return rr.getReturnRequestId();
    }

    /** The renter asks to keep the vehicle longer; the owner accepts or declines. */
    @Transactional
    public Long requestExtension(Long renterId, Long requestId, LocalDate newEnd) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your rental");
        if (r.getRentalStatus() != RentalStatus.ACTIVE)
            throw fail(HttpStatus.CONFLICT, "Only an active rental can be extended");
        if (pendingExtension(requestId).isPresent())
            throw fail(HttpStatus.CONFLICT, "You already asked for an extension. Wait for the owner or cancel it first.");
        if (newEnd == null)
            throw fail(HttpStatus.BAD_REQUEST, "Choose the new end date");
        RentalTerms t = terms.findByRequest_RequestId(requestId)
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Rental terms not found"));
        LocalDate oldEnd = t.getEndDate();
        if (!newEnd.isAfter(oldEnd))
            throw fail(HttpStatus.BAD_REQUEST, "The new end date must be after the current end date (" + oldEnd + ")");
        if (ChronoUnit.DAYS.between(t.getStartDate(), newEnd) + 1 > MAX_DAYS)
            throw fail(HttpStatus.BAD_REQUEST, "A rental can be at most " + MAX_DAYS + " days");
        Vehicle v = r.getVehicle();
        LocalDate from = oldEnd.plusDays(1);
        if (!requests.findConflictingRentals(v.getId(), LIVE, from, newEnd).isEmpty()
                || blocks.existsOverlap(v.getId(), from, newEnd))
            throw fail(HttpStatus.CONFLICT, "The vehicle is not available until that date");

        BigDecimal daily = v.getBaseDailyPrice() == null ? BigDecimal.ZERO : v.getBaseDailyPrice();
        long extraDays = ChronoUnit.DAYS.between(oldEnd, newEnd);
        ReturnRequest rr = new ReturnRequest();
        rr.setRequest(r);
        rr.setRequestType(ReturnRequestType.EXTENSION);
        rr.setRequestStatus(ReturnRequestStatus.PENDING);
        rr.setExtensionEnd(newEnd);
        rr.setExtraCost(daily.multiply(BigDecimal.valueOf(extraDays)));
        rr.setRenterConfirmAt(LocalDateTime.now());
        rr = returns.save(rr);
        notifications.notify(v.getOwner().getId(),
                r.getRenter().getUsername() + " asked to extend the rental of your " + carName(v) + " until " + newEnd
                        + " (+" + extraDays + (extraDays == 1 ? " day" : " days") + ").",
                "/rent-request/" + requestId);
        return rr.getReturnRequestId();
    }

    @Transactional
    public void respondExtension(Long ownerId, Long requestId, boolean accept) {
        RentRequest r = find(requestId);
        Vehicle v = r.getVehicle();
        if (!v.getOwner().getId().equals(ownerId))
            throw fail(HttpStatus.FORBIDDEN, "This vehicle is not yours");
        ReturnRequest rr = pendingExtension(requestId)
                .orElseThrow(() -> fail(HttpStatus.CONFLICT, "There is no pending extension for this rental"));
        if (accept) {
            RentalTerms t = terms.findByRequest_RequestId(requestId)
                    .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Rental terms not found"));
            LocalDate from = t.getEndDate().plusDays(1);
            if (!requests.findConflictingRentals(v.getId(), LIVE, from, rr.getExtensionEnd()).isEmpty()
                    || blocks.existsOverlap(v.getId(), from, rr.getExtensionEnd()))
                throw fail(HttpStatus.CONFLICT, "The vehicle is no longer free until that date");
            t.setEndDate(rr.getExtensionEnd());
            t.setAgreedCost(t.getAgreedCost().add(rr.getExtraCost() == null ? BigDecimal.ZERO : rr.getExtraCost()));
            terms.save(t);
            rr.setRequestStatus(ReturnRequestStatus.CONFIRMED);
            rr.setOwnerConfirmAt(LocalDateTime.now());
        } else {
            rr.setRequestStatus(ReturnRequestStatus.CANCELLED);
        }
        returns.save(rr);
        notifications.notify(r.getRenter().getId(),
                "Your extension request for the " + carName(v) + " was " + (accept ? "accepted. New end date: " + rr.getExtensionEnd() : "declined."),
                "/rent-request/" + requestId);
    }

    @Transactional
    public void cancelExtension(Long renterId, Long requestId) {
        RentRequest r = find(requestId);
        if (!r.getRenter().getId().equals(renterId))
            throw fail(HttpStatus.FORBIDDEN, "This is not your rental");
        ReturnRequest rr = pendingExtension(requestId)
                .orElseThrow(() -> fail(HttpStatus.CONFLICT, "There is no pending extension for this rental"));
        rr.setRequestStatus(ReturnRequestStatus.CANCELLED);
        returns.save(rr);
    }

    /** The owner confirms the vehicle is back and sets the fee for an early/late return (0 or empty = forgiven). */
    @Transactional
    public void confirmReturn(Long ownerId, Long requestId, BigDecimal fee) {
        RentRequest r = find(requestId);
        Vehicle v = r.getVehicle();
        if (!v.getOwner().getId().equals(ownerId))
            throw fail(HttpStatus.FORBIDDEN, "This vehicle is not yours");
        if (r.getRentalStatus() != RentalStatus.RETURN_PENDING)
            throw fail(HttpStatus.CONFLICT, "There is no pending return for this rental");
        BigDecimal f = fee == null ? BigDecimal.ZERO : fee.setScale(2, java.math.RoundingMode.HALF_UP);
        if (f.signum() < 0 || f.compareTo(new BigDecimal("1000000")) > 0)
            throw fail(HttpStatus.BAD_REQUEST, "The fee must be between 0 and 1,000,000 SAR");

        for (ReturnRequest rr : returns.findOpenByRequest(requestId, List.of(ReturnRequestStatus.PENDING))) {
            if (rr.getRequestType() == ReturnRequestType.EXTENSION) continue;
            rr.setOwnerConfirmAt(LocalDateTime.now());
            rr.setRequestStatus(ReturnRequestStatus.RETURNED);
            rr.setReturnFee(f);
            returns.save(rr);
            if (rr.getRequestType() == ReturnRequestType.EARLY) {
                // early return: the renter pays only for the days actually used (at least one day)
                terms.findByRequest_RequestId(requestId).ifPresent(t -> {
                    long total = Math.max(1, ChronoUnit.DAYS.between(t.getStartDate(), t.getEndDate()) + 1); // days are counted inclusively
                    LocalDate back = rr.getProposedReturnDate() != null ? rr.getProposedReturnDate() : LocalDate.now();
                    long used = Math.min(total, Math.max(1, ChronoUnit.DAYS.between(t.getStartDate(), back) + 1));
                    if (used < total) {
                        t.setAgreedCost(t.getAgreedCost().multiply(BigDecimal.valueOf(used))
                                .divide(BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP));
                        terms.save(t);
                    }
                });
            }
        }
        r.setRentalStatus(RentalStatus.COMPLETED);
        requests.save(r);
        v.setVehicleStatus(VehicleStatus.RENTABLE);
        vehicles.save(v);
        notifications.notify(r.getRenter().getId(),
                "The owner confirmed the return of the " + carName(v) + "."
                        + (f.signum() > 0 ? " Fee set by the owner: SAR " + f.toPlainString() + "." : " No extra fee."),
                "/rent-request/" + requestId);
    }

    // ------------------------------------------------------------------- views

    @Transactional(readOnly = true)
    public RentRequestView getView(Long viewerId, Long requestId) {
        RentRequest r = find(requestId);
        boolean owner = r.getVehicle().getOwner().getId().equals(viewerId);
        boolean renter = r.getRenter().getId().equals(viewerId);
        if (!owner && !renter)
            throw fail(HttpStatus.NOT_FOUND, "Request not found");
        return toView(r, owner, renter);
    }

    /** role = "renter" (my requests), "owner" (requests for my vehicles). */
    @Transactional(readOnly = true)
    public List<RentRequestView> list(Long viewerId, String role, boolean rentalsOnly) {
        List<RentRequestView> out = new ArrayList<>();
        for (RentRequest r : requests.findAll()) {
            boolean owner = r.getVehicle().getOwner().getId().equals(viewerId);
            boolean renter = r.getRenter().getId().equals(viewerId);
            boolean wanted = "owner".equals(role) ? owner : renter;
            if (!wanted) continue;
            if (rentalsOnly && r.getRentalStatus() == null) continue;
            out.add(toView(r, owner, renter));
        }
        out.sort(Comparator.comparing(RentRequestView::createdAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return out;
    }

    @Transactional(readOnly = true)
    public ViewerInfo viewerInfo(Long viewerId, Long vehicleId) {
        if (viewerId == null) return new ViewerInfo(false, null, false, null, null, null);
        boolean renter = requests.existsByVehicleIdAndRenterIdAndRentalStatusIn(vehicleId, viewerId, LIVE);
        Optional<RentRequest> last = requests.findFirstByRenterIdAndVehicleIdOrderByCreatedAtDesc(viewerId, vehicleId);
        String status = last.map(x -> x.getRequestStatus().name()).orElse(null);
        Long id = last.map(RentRequest::getRequestId).orElse(null);
        Long cooldown = last.filter(x -> x.getRequestStatus() == RequestStatus.DECLINED && x.getExpiresAt() != null)
                .map(x -> x.getExpiresAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()).orElse(null);
        return new ViewerInfo(true, viewerId, renter, status, id, cooldown);
    }

    @Transactional(readOnly = true)
    public Long currentRentalRequestId(Long vehicleId) {
        return requests.findByVehicleIdAndRentalStatusIn(vehicleId, LIVE).map(RentRequest::getRequestId).orElse(null);
    }

    public boolean isVehicleRented(Long vehicleId) {
        return vehicleId != null && requests.existsByVehicleIdAndRentalStatusIn(vehicleId, LIVE);
    }

    // ----------------------------------------------------------------- helpers

    private RentRequest find(Long id) {
        return requests.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Request not found"));
    }

    private RentRequestView toView(RentRequest r, boolean viewerIsOwner, boolean viewerIsRenter) {
        Vehicle v = r.getVehicle();
        Optional<RentalTerms> t = terms.findByRequest_RequestId(r.getRequestId());
        String thumb = images.findByVehicleIdAndThumbnail(v.getId(), true)
                .map(i -> "/vehicle-images/" + i.getImagePath()).orElse(null);
        List<ReturnRequest> rets = returns.findOpenByRequest(r.getRequestId(),
                List.of(ReturnRequestStatus.PENDING, ReturnRequestStatus.DELAYED, ReturnRequestStatus.RETURNED));
        Optional<ReturnRequest> ret = rets.stream().filter(x -> x.getRequestType() != ReturnRequestType.EXTENSION)
                .max(Comparator.comparing(ReturnRequest::getReturnRequestId));
        Optional<ReturnRequest> ext = pendingExtension(r.getRequestId());
        LocalDate endDate = t.map(RentalTerms::getEndDate).orElse(null);
        Long daysLeft = endDate != null && r.getRentalStatus() != null
                && (r.getRentalStatus() == RentalStatus.ACTIVE || r.getRentalStatus() == RentalStatus.RETURN_PENDING
                        || r.getRentalStatus() == RentalStatus.CONFIRMED)
                ? ChronoUnit.DAYS.between(LocalDate.now(), endDate) : null;
        return new RentRequestView(
                r.getRequestId(), v.getId(), v.getMake() + " " + v.getModel(), thumb,
                r.getRenter().getUsername(), v.getOwner().getUsername(),
                viewerIsOwner, viewerIsRenter,
                r.getRequestStatus().name(), r.getRentalStatus() == null ? null : r.getRentalStatus().name(),
                t.map(RentalTerms::getStartDate).orElse(null), endDate,
                t.map(RentalTerms::getAgreedCost).orElse(null), r.getContext(),
                t.map(RentalTerms::getPickupLat).orElse(null), t.map(RentalTerms::getPickupLon).orElse(null),
                v.effectiveStreet().getCity().getName(),
                r.getCreatedAt(),
                ret.map(ReturnRequest::getReturnRequestId).orElse(null),
                ret.map(x -> x.getRequestStatus().name()).orElse(null),
                v.getBaseDailyPrice(),
                ret.map(x -> x.getRequestType().name()).orElse(null),
                ret.map(ReturnRequest::getProposedReturnDate).orElse(null),
                ret.map(ReturnRequest::getReturnFee).orElse(null),
                ext.map(ReturnRequest::getExtensionEnd).orElse(null),
                ext.map(ReturnRequest::getExtraCost).orElse(null),
                daysLeft,
                v.getOwner().getId(), r.getRenter().getId(), r.getDeclineReason(),
                ret.map(ReturnRequest::getPickupLat).orElse(null), ret.map(ReturnRequest::getPickupLon).orElse(null));
    }
}
