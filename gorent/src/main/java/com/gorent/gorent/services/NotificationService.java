package com.gorent.gorent.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.entity.Notification;
import com.gorent.gorent.repository.NotificationRepository;
import com.gorent.gorent.repository.UserRepository;

/** Saves in-app notifications and also e-mails them (best effort, never breaks the action that caused them). */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public record Item(Long id, String message, String link, java.time.Instant createdAt, boolean read) {
    }

    public record Summary(long unread, List<Item> items) {
    }

    private final NotificationRepository repo;
    private final UserRepository users;
    private final EmailService email;
    private final String baseUrl;

    public NotificationService(NotificationRepository repo, UserRepository users, EmailService email,
            @Value("${APP_BASE_URL:https://gorentksa.xyz}") String baseUrl) {
        this.repo = repo;
        this.users = users;
        this.email = email;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Transactional
    public void notify(Long userId, String message, String link) {
        if (userId == null) return;
        try {
            repo.save(new Notification(userId, message.length() > 300 ? message.substring(0, 297) + "..." : message, link));
            users.findById(userId).ifPresent(u -> {
                if (u.getEmail() != null && !u.getEmail().isBlank()) {
                    email.sendHtml(u.getEmail(), "GoRent: " + message, "email/notification",
                            Map.of("message", message, "link", baseUrl + (link == null ? "" : link)));
                }
            });
        } catch (RuntimeException e) {
            log.warn("Could not create notification for user {}: {}", userId, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Summary summary(Long userId) {
        List<Item> items = repo.findTop30ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new Item(n.getId(), n.getMessage(), n.getLink(),
                        n.getCreatedAt() == null ? null : n.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(), n.getReadAt() != null))
                .toList();
        return new Summary(repo.countByUserIdAndReadAtIsNull(userId), items);
    }

    @Transactional
    public void markAllRead(Long userId) {
        repo.markAllRead(userId, LocalDateTime.now());
    }

    @Transactional
    public void markRead(Long userId, Long id) {
        repo.findById(id).filter(n -> n.getUserId().equals(userId)).ifPresent(n -> {
            if (n.getReadAt() == null) n.setReadAt(LocalDateTime.now());
            repo.save(n);
        });
    }
}
