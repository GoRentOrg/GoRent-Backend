package com.gorent.gorent.services;

import com.gorent.gorent.entity.VehicleComment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", java.util.Locale.ENGLISH);
    @PersistenceContext
    private EntityManager em;
    private final VehicleService vehicleService;
    private final AvatarService avatars;

    public CommentService(VehicleService vehicleService, AvatarService avatars) {
        this.vehicleService = vehicleService;
        this.avatars = avatars;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(Long vehicleId, Long viewerId) {
        Long ownerId = em.createQuery("select v.owner.id from Vehicle v where v.id = :id", Long.class)
                .setParameter("id", vehicleId).getResultStream().findFirst().orElse(null);
        boolean admin = vehicleService.isAdmin(viewerId);
        List<Object[]> rows = em.createQuery(
                "select c.id, u.username, c.body, c.createdAt, c.authorId, c.parentId, u.nickname from VehicleComment c, User u "
                        + "where u.id = c.authorId and c.vehicleId = :v order by c.createdAt asc", Object[].class)
                .setParameter("v", vehicleId).getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        Map<Long, Map<String, Object>> top = new java.util.HashMap<>();
        for (Object[] r : rows) {
            Long authorId = (Long) r[4];
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", r[0]);
            m.put("username", r[1]);
            m.put("display", r[6] != null && !String.valueOf(r[6]).isBlank() ? r[6] : r[1]);
            String un = String.valueOf(r[1]);
            m.put("initials", un.length() >= 2 ? un.substring(0, 2).toUpperCase() : un.toUpperCase());
            m.put("avatarUrl", avatars.url(authorId));
            m.put("body", r[2]);
            m.put("when", ((java.time.LocalDateTime) r[3]).format(FMT));
            m.put("isOwner", authorId.equals(ownerId));
            m.put("canDelete", viewerId != null && (admin || viewerId.equals(authorId) || viewerId.equals(ownerId)));
            if (r[5] == null) {
                m.put("replies", new ArrayList<Map<String, Object>>());
                top.put((Long) r[0], m);
                out.add(m);
            } else {
                Map<String, Object> parent = top.get((Long) r[5]);
                if (parent != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> reps = (List<Map<String, Object>>) parent.get("replies");
                    reps.add(m);
                }
            }
        }
        java.util.Collections.reverse(out); // newest top-level comment first, replies stay oldest first
        return out;
    }

    @Transactional
    public void add(Long userId, Long vehicleId, String text, Long parentId) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a comment first");
        if (t.length() > 500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comments are limited to 500 characters");
        boolean exists = !em.createQuery("select v.id from Vehicle v where v.id = :id", Long.class)
                .setParameter("id", vehicleId).getResultList().isEmpty();
        if (!exists) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
        VehicleComment c = new VehicleComment();
        c.setVehicleId(vehicleId);
        c.setAuthorId(userId);
        if (parentId != null) {
            VehicleComment parent = em.find(VehicleComment.class, parentId);
            if (parent == null || !parent.getVehicleId().equals(vehicleId))
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The comment you are replying to no longer exists");
            c.setParentId(parent.getParentId() != null ? parent.getParentId() : parent.getId()); // one level of replies
        }
        c.setBody(t);
        em.persist(c);
    }

    @Transactional
    public void delete(Long userId, Long commentId) {
        VehicleComment c = em.find(VehicleComment.class, commentId);
        if (c == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        Long ownerId = em.createQuery("select v.owner.id from Vehicle v where v.id = :id", Long.class)
                .setParameter("id", c.getVehicleId()).getResultStream().findFirst().orElse(null);
        if (!(userId.equals(c.getAuthorId()) || userId.equals(ownerId) || vehicleService.isAdmin(userId)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot delete this comment");
        em.createQuery("delete from VehicleComment r where r.parentId = :id").setParameter("id", commentId).executeUpdate();
        em.remove(c);
    }
}
