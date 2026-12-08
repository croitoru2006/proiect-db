package ro.fuelflow.server.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

// Configureaza doar cheia, semnarea si validarea tokenurilor; accesul la rute este in SecurityConfig.
@Configuration
public class JwtConfig {
    public static final String ISSUER = "fuelflow";
    private static final Logger logger = LoggerFactory.getLogger(JwtConfig.class);

    @Bean
    public SecretKey jwtKey(@Value("${fuelflow.jwt.secret:}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secret.isBlank() || bytes.length < 32) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            logger.warn("Secret JWT lipsa sau prea scurt; cheia temporara se schimba la repornire");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // JwtService primeste encoderul prin constructor si il foloseste numai dupa login reusit.
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    // Spring verifica semnatura, expirarea si emitentul inainte de controller.
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
}
