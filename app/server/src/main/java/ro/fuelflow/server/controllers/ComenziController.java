package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.comenzi.ComandaOptions;
import ro.fuelflow.server.dto.comenzi.ComandaRequest;
import ro.fuelflow.server.dto.comenzi.ComandaResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.ComenziService;

import java.util.List;

// Operatiile managerului asupra comenzilor; statia nu se primeste ca parametru de la client.
@RestController
@RequestMapping("/api/manager/comenzi")
public class ComenziController {

    private final ComenziService service;
    private final StatieAccess access;

    // Spring injecteaza serviciul tranzactional si verificarea contului managerului.
    public ComenziController(ComenziService service, StatieAccess access) {
        this.service = service;
        this.access = access;
    }

    // Returneaza istoricul comenzilor doar pentru statia managerului conectat.
    @GetMapping
    public ResponseEntity<List<ComandaResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.list(employee.getIdStatie()));
    }

    // Returneaza optiunile de furnizor si carburant pentru o comanda noua sau editata.
    @GetMapping("/optiuni")
    public ResponseEntity<ComandaOptions> options(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.options(employee.getIdStatie()));
    }

    // Valideaza JSON-ul si returneaza lista actualizata dupa plasarea comenzii.
    @PostMapping
    public ResponseEntity<List<ComandaResponse>> create(@AuthenticationPrincipal Jwt jwt,
                                                        @Valid @RequestBody ComandaRequest request) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<ComandaResponse> result = service.create(employee, request);
        if (result == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(result);
    }

    // Returneaza 409 daca intre timp a aparut prima receptie sau comanda nu apartine statiei.
    @PostMapping("/{id}")
    public ResponseEntity<List<ComandaResponse>> update(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                                        @Valid @RequestBody ComandaRequest request) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<ComandaResponse> result = service.update(employee, id, request);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(result);
    }

    // Anuleaza numai inaintea primei receptii; istoricul comenzilor este pastrat.
    @PostMapping("/{id}/anulare")
    public ResponseEntity<List<ComandaResponse>> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<ComandaResponse> result = service.cancel(employee, id);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(result);
    }
}
