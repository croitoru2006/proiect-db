package ro.fuelflow.server.mappers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ro.fuelflow.server.dto.auth.LoginResponse;
import ro.fuelflow.server.models.Angajat;

import java.util.Locale;

// Spring creeaza si injecteaza acest mapper in AuthService; el pregateste numai raspunsul de login.
@Component
public class AuthMapper {

    private static final Logger logger = LoggerFactory.getLogger(AuthMapper.class);

    // Returneaza catre AuthService tokenul si identitatea trimise clientului, fara hash-ul parolei.
    public LoginResponse toLoginResponse(Angajat angajat, String token) {
        logger.debug("Mapare angajat -> raspuns de login");
        return new LoginResponse(
                token,
                angajat.getIdAngajat(),
                angajat.getUtilizator(),
                angajat.getFunctie().toUpperCase(Locale.ROOT),
                angajat.getIdStatie(),
                angajat.getNume() + " " + angajat.getPrenume(),
                angajat.getNumeStatie()
        );
    }
}
