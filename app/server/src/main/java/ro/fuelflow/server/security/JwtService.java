package ro.fuelflow.server.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ro.fuelflow.server.models.Angajat;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {
    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
    private static final Base64.Encoder BASE64_URL = Base64.getUrlEncoder().withoutPadding();
    private static final String HEADER = BASE64_URL.encodeToString(
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final ObjectMapper objectMapper;
    private final SecretKeySpec signingKey;
    private final long ttlSeconds;

    public JwtService(ObjectMapper objectMapper,
                      @Value("${fuelflow.jwt.secret:}") String secret,
                      @Value("${fuelflow.jwt.ttl-seconds:3600}") long ttlSeconds) {
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("Durata JWT trebuie sa fie pozitiva.");
        }
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;

        // Fara un secret configurat, cheia este valabila doar pentru aceasta pornire.
        byte[] keyBytes;
        if (secret.isBlank()) {
            keyBytes = new byte[32];
            new SecureRandom().nextBytes(keyBytes);
            logger.info("Cheie JWT temporara generata; pentru o cheie stabila seteaza FUELFLOW_JWT_SECRET");
        } else {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < 32) {
                throw new IllegalArgumentException("FUELFLOW_JWT_SECRET trebuie sa aiba cel putin 32 de octeti.");
            }
        }
        signingKey = new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    public String generateToken(Angajat angajat) {
        Instant now = Instant.now();

        // Tokenul contine identitatea si expirarea, niciodata parola sau hash-ul ei.
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", "fuelflow");
        claims.put("sub", angajat.getIdAngajat().toString());
        claims.put("username", angajat.getUtilizator());
        claims.put("role", angajat.getFunctie().toUpperCase(Locale.ROOT));
        claims.put("stationId", angajat.getIdStatie());
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", now.plusSeconds(ttlSeconds).getEpochSecond());
        claims.put("jti", UUID.randomUUID().toString());

        try {
            String payload = BASE64_URL.encodeToString(objectMapper.writeValueAsBytes(claims));
            String content = HEADER + "." + payload;

            // Java calculeaza semnatura HMAC-SHA256 peste header.payload.
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            String signature = BASE64_URL.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
            logger.debug("JWT generat, valabil {} secunde", ttlSeconds);
            return content + "." + signature;
        } catch (GeneralSecurityException | JacksonException e) {
            throw new IllegalStateException("Nu se poate genera tokenul de autentificare.", e);
        }
    }
}
