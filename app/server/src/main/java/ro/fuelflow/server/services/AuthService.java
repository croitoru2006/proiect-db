package ro.fuelflow.server.services;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.fuelflow.server.dto.auth.LoginRequest;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.mappers.AuthMapper;
import ro.fuelflow.server.repositories.AngajatRepository;
import ro.fuelflow.server.security.JwtService;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AngajatRepository angajatRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthMapper authMapper;

    public AuthService(AngajatRepository angajatRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthMapper authMapper) {

        this.angajatRepository = angajatRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authMapper = authMapper;
    }

    public LoginResponse login(LoginRequest request) {

        logger.debug("Verificare date de autentificare");

        // Validam datele primite
        if (request == null || request.getUsername() == null ||
                request.getUsername().isBlank() ||
                request.getPassword() == null ||
                request.getPassword().isEmpty() ||
                request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Date de autentificare incorecte.");
        }

        // Cautam angajatul in baza de date
        Angajat angajat = angajatRepository
                .findByUsername(request.getUsername().trim())
                .orElseThrow(() ->
                        new BadCredentialsException("Date de autentificare incorecte."));

        // Verificam daca parola corespunde hash-ului din baza de date
        boolean validPassword = passwordEncoder.matches(
                request.getPassword(),
                angajat.getParolaHash()
        );

        // Verificam parola si daca angajatul este activ
        if (!validPassword || !angajat.isActiv()) {
            throw new BadCredentialsException("Date de autentificare incorecte.");
        }

        // Generam tokenul JWT
        String token = jwtService.generateToken(angajat);

        // Construim raspunsul pentru client
        LoginResponse response = authMapper.toLoginResponse(angajat, token);

        logger.info("Autentificare reusita");

        return response;
    }
}
