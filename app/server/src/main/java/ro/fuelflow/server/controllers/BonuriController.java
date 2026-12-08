package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.bonuri.BonRequest;
import ro.fuelflow.server.dto.bonuri.BonResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.BonuriService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

// Expune bonurile proprii; JSON-ul, datele calendaristice si validarea sunt tratate de Spring MVC.
@RestController
@RequestMapping("/api/casier/bonuri")
public class BonuriController {

    private final BonuriService service;
    private final StatieAccess access;

    // Spring injecteaza serviciul tranzactional si verificarea casierului.
    public BonuriController(BonuriService service, StatieAccess access) {
        this.service = service;
        this.access = access;
    }

    // Returneaza clientului bonurile din ziua ceruta; implicit se foloseste ziua curenta.
    @GetMapping
    public ResponseEntity<List<BonResponse>> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate zi) {

        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        LocalDate day = zi == null ? LocalDate.now(ZoneId.of("Europe/Bucharest")) : zi;
        return ResponseEntity.ok(service.list(employee, day));
    }

    // Returneaza clientului bonul consultat sau 404 daca nu este accesibil.
    @GetMapping("/{id}")
    public ResponseEntity<BonResponse> detail(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        BonResponse receipt = service.detail(employee, id);
        if (receipt == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(receipt);
    }

    // Returneaza bonul incasat sau 400; regulile numerice ale cererii sunt validate prin @Valid.
    @PostMapping
    public ResponseEntity<BonResponse> issue(@AuthenticationPrincipal Jwt jwt,
                                             @Valid @RequestBody BonRequest request) {

        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        BonResponse receipt = service.issue(employee, request);
        if (receipt == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(receipt);
    }

    // Returneaza bonul anulat cu selectia desprinsa sau 409 daca operatia nu mai este permisa.
    @PostMapping("/{id}/anulare")
    public ResponseEntity<BonResponse> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        BonResponse receipt = service.cancel(employee, id);
        if (receipt == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(receipt);
    }
}
