package ro.fuelflow.server.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.ManagerService;
import ro.fuelflow.server.services.RapoarteService;


import java.time.LocalDate;
import java.time.ZoneId;

// Numai adminul poate cere intervale sau statistici pentru intreaga retea.
@RestController
@RequestMapping("/api/admin")
public class RapoarteController {

    private final StatieAccess access;
    private final ManagerService dashboard;
    private final RapoarteService reports;


    // Spring injecteaza citirile pentru dashboard si rapoarte; managerul nu primeste aceste rute.
    public RapoarteController(StatieAccess access, ManagerService dashboard, RapoarteService reports) {
        this.access = access;
        this.dashboard = dashboard;
        this.reports = reports;

    }

    // Dashboardul adminului poate agrega reteaua sau statia selectata, pentru o singura zi.
    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@AuthenticationPrincipal Jwt jwt,
                                       @RequestHeader(name = "X-Station-ID", required = false) Long station,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate zi) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (station != null && !access.stationExists(station)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(dashboard.dashboard(station, zi == null ? LocalDate.now(ZoneId.of("Europe/Bucharest")) : zi));
    }

    // Datele de capat sunt incluse; un interval inversat este refuzat inainte de interogari.
    @GetMapping("/rapoarte")
    public ResponseEntity<?> report(@AuthenticationPrincipal Jwt jwt,
                                    @RequestHeader(name = "X-Station-ID", required = false) Long station,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deLa,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate panaLa) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (deLa.isAfter(panaLa) || panaLa.getYear() > 9998) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body("Verifică intervalul raportului.");
        }
        if (station != null && !access.stationExists(station)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(reports.generate(station, deLa, panaLa));
    }
}
