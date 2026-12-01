package ro.fuelflow.server.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

// Spring creeaza aceasta configuratie si bean-urile injectate in autentificare.
@Configuration
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    // Furnizeaza verificarea BCrypt folosita de AuthService pentru parolele din MySQL.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Citeste cheia existenta din configuratie; o cheie temporara este folosita doar daca lipseste.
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

    // Spring injecteaza cheia; encoderul este injectat apoi in JwtService pentru semnare.
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    // Verifica semnatura, expirarea si emitentul pentru cererile Bearer primite de server.
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("fuelflow"));
        return decoder;
    }

    // Transforma rolul CASIER din JWT in autoritatea ROLE_CASIER folosita de Spring.
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    // Construieste filtrarea HTTP; Spring verifica JWT-ul inainte de controller.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter) {

        logger.debug("Configurare securitate HTTP si JWT");

        http.csrf(config -> config.disable());
        http.formLogin(config -> config.disable());
        http.httpBasic(config -> config.disable());
        http.logout(config -> config.disable());
        http.requestCache(config -> config.disable());

        http.sessionManagement(session -> {
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        });

        http.authorizeHttpRequests(access -> {
            access.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
            access.requestMatchers("/api/auth/login").permitAll();
            access.requestMatchers("/api/simulator/**").permitAll();
            access.requestMatchers("/api/casier/**").hasRole("CASIER");
            // De implementat: endpoint-urile managerului si administratorului.
            access.anyRequest().denyAll();
        });

        http.oauth2ResourceServer(resource -> {
            resource.jwt(jwt -> {
                jwt.jwtAuthenticationConverter(converter);
            });
        });

        return http.build();
    }
}
