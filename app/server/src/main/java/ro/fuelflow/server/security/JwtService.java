package ro.fuelflow.server.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import ro.fuelflow.server.models.Angajat;

import java.time.Instant;
import java.util.UUID;

// Pregateste identitatea din token; Spring Security realizeaza semnarea si validarea JWT.
@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);

    private final JwtEncoder encoder;
    private final long ttlSeconds;

    // Spring injecteaza encoderul din SecurityConfig si durata din configuratia existenta.
    public JwtService(JwtEncoder encoder,
                      @Value("${fuelflow.jwt.ttl-seconds:3600}") long ttlSeconds) {

        this.encoder = encoder;
        this.ttlSeconds = ttlSeconds > 0 ? ttlSeconds : 3600;
    }

    // Returneaza tokenul semnat catre AuthService, care il trimite clientului dupa login.
    public String generateToken(Angajat angajat) {
        Instant now = Instant.now();

        JwtClaimsSet.Builder builder = JwtClaimsSet.builder();
        builder.issuer(JwtConfig.ISSUER);
        builder.subject(angajat.getIdAngajat().toString());
        builder.issuedAt(now);
        builder.expiresAt(now.plusSeconds(ttlSeconds));
        builder.id(UUID.randomUUID().toString());
        builder.claim("username", angajat.getUtilizator());
        builder.claim("role", angajat.getFunctie());

        if (angajat.getIdStatie() != null) {
            builder.claim("stationId", angajat.getIdStatie());
        }

        JwtClaimsSet claims = builder.build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtEncoderParameters parameters = JwtEncoderParameters.from(header, claims);

        logger.debug("Semnare JWT pentru rolul {}, durata {} secunde", angajat.getFunctie(), ttlSeconds);
        return encoder.encode(parameters).getTokenValue();
    }
}
