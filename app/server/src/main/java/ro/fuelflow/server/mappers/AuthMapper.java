package ro.fuelflow.server.mappers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.models.Angajat;

import java.util.Locale;

@Component
public class AuthMapper {
    private static final Logger logger = LoggerFactory.getLogger(AuthMapper.class);

    // Pregatim doar datele de autentificare trimise clientului, fara parola_hash.
    public LoginResponse toLoginResponse(Angajat angajat, String token) {
        logger.debug("Mapare angajat -> raspuns de login");
        return new LoginResponse(
                token,
                angajat.getIdAngajat(),
                angajat.getUtilizator(),
                angajat.getFunctie().toUpperCase(Locale.ROOT),
                angajat.getIdStatie()
        );
    }
}
