package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.PreturiService;

// Numai administratorul poate confirma preturi noi, in contextul unei statii selectate.
@RestController
@RequestMapping("/api/admin/preturi")
public class PreturiController {

    private final StatieAccess access;
    private final PreturiService prices;

    // Spring injecteaza verificarea contului si serviciul care apeleaza procedurile SQL.
    public PreturiController(StatieAccess access, PreturiService prices) {
        this.access = access;
        this.prices = prices;
    }

    // Returneaza tarifele, sugestiile, istoricul si facturile statiei.
    @GetMapping
    public ResponseEntity<?> list(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat scope = access.current(jwt);
        if (scope == null) {
            return missingStation();
        }
        return ResponseEntity.ok(prices.list(scope.getIdStatie()));
    }

    // Confirma tariful ales, fara a permite editarea unei perioade deja inregistrate.
    @PostMapping
    public ResponseEntity<?> change(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AdminRequest.Pret request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat scope = access.current(jwt);
        if (scope == null) {
            return missingStation();
        }
        String error = prices.change(scope.getIdStatie(), request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(prices.list(scope.getIdStatie()));
    }

    // Preturile se stabilesc pe statie, niciodata pentru o selectie ambigua a retelei.
    private ResponseEntity<?> missingStation() {
        return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body("Alege o stație pentru prețuri.");
    }
}
