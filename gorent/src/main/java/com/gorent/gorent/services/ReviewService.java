package com.gorent.gorent.services;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.VehicleReview;
import com.gorent.gorent.repository.RentRequestRepository;
import com.gorent.gorent.repository.VehicleReviewRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/** Renters rate the owner / vehicle after a completed rental (1-5 stars, one review per rental). */
@Service
public class ReviewService {
    private final RentRequestRepository requests;
    private final VehicleReviewRepository reviews;
    @PersistenceContext
    private EntityManager em;

    public ReviewService(RentRequestRepository requests, VehicleReviewRepository reviews) {
        this.requests = requests;
        this.reviews = reviews;
    }

    @Transactional
    public void submit(Long renterId, Long requestId, Integer rating, String comment) {
        RentRequest r = requests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rental not found"));
        if (!r.getRenter().getId().equals(renterId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the renter can rate this rental");
        if (r.getRentalStatus() != RentRequest.RentalStatus.COMPLETED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You can rate a rental after it is completed");
        if (rating == null || rating < 1 || rating > 5)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1 to 5 stars");
        if (reviews.existsByRequest_RequestId(requestId))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already rated this rental");
        VehicleReview v = new VehicleReview();
        v.setRequest(r);
        v.setRenter(r.getRenter());
        v.setRating(rating);
        String c = comment == null ? null : comment.trim();
        if (c != null && c.length() > 500) c = c.substring(0, 500);
        v.setComment(c == null || c.isEmpty() ? null : c);
        reviews.save(v);
    }

    /** {rating, comment} of the review for this rental, or null. */
    @Transactional(readOnly = true)
    public Map<String, Object> forRequest(Long requestId) {
        var rows = em.createQuery("select r.rating, r.comment from VehicleReview r where r.request.requestId = :id", Object[].class)
                .setParameter("id", requestId).getResultList();
        if (rows.isEmpty()) return null;
        Map<String, Object> m = new java.util.HashMap<>();
        m.put("rating", rows.get(0)[0]);
        m.put("comment", rows.get(0)[1]);
        return m;
    }

    /** {avg, count} over every review of this owner's vehicles; avg is null when none. */
    @Transactional(readOnly = true)
    public Map<String, Object> ownerRating(Long ownerId) {
        Object[] row = em.createQuery("select avg(r.rating), count(r) from VehicleReview r where r.request.vehicle.owner.id = :id", Object[].class)
                .setParameter("id", ownerId).getSingleResult();
        Map<String, Object> m = new java.util.HashMap<>();
        m.put("avg", row[0] == null ? null : Math.round(((Number) row[0]).doubleValue() * 10.0) / 10.0);
        m.put("count", ((Number) row[1]).longValue());
        return m;
    }
}
