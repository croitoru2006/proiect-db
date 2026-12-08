package ro.fuelflow.server.security;

import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

// Spring creeaza aceasta configuratie si bean-urile injectate in autentificare.
@Configuration
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    // Furnizeaza verificarea BCrypt folosita de AuthService pentru parolele din MySQL.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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
            access.requestMatchers("/api/casier/**").hasAnyRole("CASIER", "MANAGER", "ADMIN");
            access.requestMatchers("/api/manager/**").hasAnyRole("MANAGER", "ADMIN");
            access.requestMatchers("/api/admin/**").hasRole("ADMIN");
            access.anyRequest().denyAll();
        });

        http.oauth2ResourceServer(resource ->
                resource.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));

        return http.build();
    }
}
