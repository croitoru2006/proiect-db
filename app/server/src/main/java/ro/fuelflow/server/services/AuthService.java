package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.fuelflow.server.dto.auth.LoginRequest;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.mappers.AuthMapper;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.repositories.AngajatRepository;
import ro.fuelflow.server.security.JwtService;

import java.nio.charset.StandardCharsets;

// Verifica autentificarea; citirea SQL, semnarea JWT si raspunsul HTTP raman in clasele lor.
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AngajatRepository angajatRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthMapper authMapper;

    // Spring injecteaza repository-ul, verificarea BCrypt, serviciul JWT si mapperul DTO.
    public AuthService(AngajatRepository angajatRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthMapper authMapper) {

        this.angajatRepository = angajatRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authMapper = authMapper;
    }

    // Returneaza datele sesiunii catre AuthController; null inseamna autentificare refuzata.
    public LoginResponse login(LoginRequest request) {
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            logger.warn("Login refuzat: parola depaseste limita BCrypt");
            return null;
        }

        Angajat angajat = angajatRepository.findByUsername(request.getUsername().strip()).orElse(null);

        if (angajat == null) {
            logger.warn("Login refuzat: cont inexistent, inactiv sau statie inactiva");
            return null;
        }

        boolean validPassword = passwordEncoder.matches(request.getPassword(), angajat.getParolaHash());

        if (!validPassword || !angajat.isActiv()) {
            logger.warn("Login refuzat: parola incorecta sau cont inactiv");
            return null;
        }

        String token = jwtService.generateToken(angajat);
        logger.info("Login reusit: angajat {}, rol {}, statie {}",
                angajat.getIdAngajat(), angajat.getFunctie(), angajat.getIdStatie());

        return authMapper.toLoginResponse(angajat, token);
    }
}
