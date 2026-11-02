package com.gorent.gorent.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * REST controller — shows GET / POST / DELETE against an in-memory store.
 *
 * <p>There is <strong>no database</strong>: items live in a {@link Map} in
 * memory and reset when the server restarts. This is only to demonstrate the
 * request cycle (create, list, remove) end to end.</p>
 *
 * <ul>
 *   <li>GET {@code /api/messages} — list all</li>
 *   <li>POST {@code /api/messages} with {@code {"text":"hello"}} — add one</li>
 *   <li>DELETE {@code /api/messages/{id}} — remove one</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    /** A message. A small record used only for JSON responses, not a domain model. */
    public record Message(long id, String text) {
    }

    private final Map<Long, Message> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @GetMapping
    public List<Message> list() {
        return List.copyOf(store.values());
    }

    @PostMapping
    public Message add(@RequestBody Map<String, String> body) {
        long id = nextId.getAndIncrement();
        Message message = new Message(id, body.getOrDefault("text", ""));
        store.put(id, message);
        return message;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return store.remove(id) != null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
