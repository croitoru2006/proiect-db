package ro.fuelflow.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Punctul de pornire; Spring descopera controllerele, serviciile si repository-urile proiectului.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ServerApplication {

    private static final Logger logger = LoggerFactory.getLogger(ServerApplication.class);

    // Porneste serverul HTTP si contextul Spring care injecteaza dependintele prin constructori.
    public static void main(String[] args) {
        logger.info("S-a apelat ServerApplication.main. Porneste serverul FuelFlow.");
        SpringApplication.run(ServerApplication.class, args);
    }
}
