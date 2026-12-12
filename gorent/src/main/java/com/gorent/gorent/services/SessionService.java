package com.gorent.gorent.services;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {

        private final SecurityContextRepository repository;
        private final FindByIndexNameSessionRepository<? extends Session> sessions;

        public SessionService(SecurityContextRepository repository,
                        FindByIndexNameSessionRepository<? extends Session> sessions) {
                this.repository = repository;
                this.sessions = sessions;
        }

        public void createSession(String username, HttpServletRequest request,
                        HttpServletResponse response, String... roles) {

                Authentication previous = SecurityContextHolder.getContext().getAuthentication();
                HttpSession existing = request.getSession(false);

                if (existing != null
                                && previous != null
                                && !(previous instanceof AnonymousAuthenticationToken)
                                && !previous.getName().equals(username)) {
                        existing.invalidate(); // a different user: discard their data
                }
                // 1. Describe who the user is and what they may access
                List<GrantedAuthority> authorities = Arrays.stream(roles)
                                .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                .toList();

                var auth = UsernamePasswordAuthenticationToken.authenticated(username, null, authorities);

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

        public void updateRoles(Authentication current, Collection<String> add, Collection<String> remove,
                        HttpServletRequest request, HttpServletResponse response) {

                Set<GrantedAuthority> authorities = new HashSet<>(current.getAuthorities());
                remove.forEach(r -> authorities.remove(new SimpleGrantedAuthority("ROLE_" + r)));
                add.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));

                var auth = UsernamePasswordAuthenticationToken.authenticated(
                                current.getPrincipal(), null, authorities);

                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(auth);

                request.changeSessionId();
                SecurityContextHolder.setContext(context);
                repository.saveContext(context, request, response);
        }

        public void endSession(HttpServletRequest request, HttpServletResponse response) {
                new SecurityContextLogoutHandler().logout(request, response,
                                SecurityContextHolder.getContext().getAuthentication());
        }

        public boolean hasRole(String role) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                return auth != null
                                && auth.isAuthenticated()
                                && auth.getAuthorities().stream()
                                                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
        }

}