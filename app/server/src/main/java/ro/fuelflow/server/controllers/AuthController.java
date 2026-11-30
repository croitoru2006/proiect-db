package ro.fuelflow.server.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import ro.fuelflow.server.dto.auth.LoginRequest;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.services.AuthService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        logger.info("Cerere de login primita");

        // Controllerul primeste JSON-ul; serviciul verifica datele si parola.
        LoginResponse response = authService.login(request);

        return response;
    }
}
