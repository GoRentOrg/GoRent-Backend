package com.gorent.gorent.controllers.REST_API;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.services.SessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@Profile("dev")
@RequestMapping("/api/dev")
public class DevAPI {
    private final SessionService sessionService;
    private final UserRepository userRepository;

    public DevAPI(SessionService sessionService, UserRepository userRepository) {
        this.sessionService = sessionService;
        this.userRepository = userRepository;
    }

    @PostMapping({ "/login-into-user/{id}", "/login-into-user/{username}" })
    public ResponseEntity<Void> loginIntoUser(@PathVariable(name = "username", required = false) String usersUsername,
            @PathVariable(name = "id", required = false) @PositiveOrZero Long userId, HttpServletRequest req,
            HttpServletResponse res) {
        if (usersUsername != null || userId != null) {
            if (usersUsername != null) {
                if (userRepository.existsByUsername(usersUsername)) {
                    sessionService.createSession(
                            String.valueOf(userRepository.getReferenceByUsername(usersUsername).getId()),
                            req, res,
                            Constants.Session.Roles.BASIC_USER);
                } else {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                }
            } else {
                if (userRepository.existsById(userId)) {
                    sessionService.createSession(
                            String.valueOf(userId),
                            req, res,
                            Constants.Session.Roles.BASIC_USER);
                } else {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                }
            }
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok().build();
    }
}
