package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.auth.LoginRequest;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.services.AuthService;

// Primeste JSON-ul de login; Spring valideaza DTO-ul si converteste raspunsul in JSON.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    // Spring creeaza controllerul si ii injecteaza serviciul de autentificare.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Returneaza clientului sesiunea HTTP 200 sau HTTP 401 pentru credentale incorecte.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Cerere de autentificare");
        LoginResponse response = authService.login(request);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(response);
    }
}
