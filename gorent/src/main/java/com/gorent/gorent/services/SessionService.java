package com.gorent.gorent.services;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private final SecurityContextRepository repository;
    private final FindByIndexNameSessionRepository<? extends Session> sessions;

    public SessionService(SecurityContextRepository repository,
            FindByIndexNameSessionRepository<? extends Session> sessions) {
        this.repository = repository;
        this.sessions = sessions;
    }

    public void createSession(String username, String role,
            HttpServletRequest request, HttpServletResponse response) {

        Authentication previous = SecurityContextHolder.getContext().getAuthentication();
        HttpSession existing = request.getSession(false);

        if (existing != null
                && previous != null
                && !(previous instanceof AnonymousAuthenticationToken)
                && !previous.getName().equals(username)) {
            existing.invalidate(); // a different user: discard their data
        }
        // 1. Describe who the user is and what they may access
        var auth = UsernamePasswordAuthenticationToken.authenticated(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);

        // 2. Get this browser's session, creating it if needed
        String currentId = request.getSession().getId();

        // 3. Delete this user's other sessions
        sessions.findByPrincipalName(username).keySet().stream()
                .filter(id -> !id.equals(currentId))
                .forEach(sessions::deleteById);

        // 4. Give the current session a new ID
        request.changeSessionId();

        // 5. Apply the identity now and save it for later requests
        SecurityContextHolder.setContext(context);
        repository.saveContext(context, request, response);
    }
}