package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.livrari.LivrareRequest;
import ro.fuelflow.server.dto.livrari.LivrareResponse;
import ro.fuelflow.server.dto.livrari.ReceptieOptions;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.LivrariService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

// Endpoint-urile de receptie ale casierului; crearea comenzilor este rezervata viitoarelor roluri.
@RestController
@RequestMapping("/api/casier/livrari")
public class LivrariController {

    private final LivrariService service;
    private final StatieAccess access;

    // Spring injecteaza serviciul de livrari si verificarea contului.
    public LivrariController(LivrariService service, StatieAccess access) {
        this.service = service;
        this.access = access;
    }

    // Returneaza clientului optiunile filtrate dupa statia din JWT.
    @GetMapping("/optiuni")
    public ResponseEntity<ReceptieOptions> options(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(service.options(employee.getIdStatie()));
    }

    // Returneaza clientului istoricul statiei; implicit este selectata ziua curenta.
    @GetMapping
    public ResponseEntity<List<LivrareResponse>> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate zi) {

        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        LocalDate day = zi == null ? LocalDate.now(ZoneId.of("Europe/Bucharest")) : zi;
        return ResponseEntity.ok(service.list(employee.getIdStatie(), day));
    }

    // Returneaza receptiile actualizate sau 400 pentru date care nu mai corespund bazei de date.
    @PostMapping
    public ResponseEntity<List<LivrareResponse>> receive(@AuthenticationPrincipal Jwt jwt,
                                                         @Valid @RequestBody LivrareRequest request) {

        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<LivrareResponse> rows = service.receive(employee, request);
        if (rows == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(rows);
    }

    // Comenzile sunt gestionate separat de ComenziController, cu acces de manager.
}
