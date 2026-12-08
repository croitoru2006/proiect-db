package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.incidente.IncidentRequest;
import ro.fuelflow.server.dto.incidente.IncidentResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.IncidenteService;

import java.util.List;

// Expune numai citire si raportare pentru casier; nu exista endpoint de modificare a starii.
@RestController
@RequestMapping("/api/casier/incidente")
public class IncidenteController {

    private final IncidenteService service;
    private final StatieAccess access;

    // Spring creeaza controllerul cu serviciul si verificarea contului curent.
    public IncidenteController(IncidenteService service, StatieAccess access) {
        this.service = service;
        this.access = access;
    }

    // Returneaza lista statiei catre panoul de incidente.
    @GetMapping
    public ResponseEntity<List<IncidentResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(service.list(employee.getIdStatie()));
    }

    // Returneaza incidentele actualizate sau 409 pentru o selectie care nu mai este raportabila.
    @PostMapping
    public ResponseEntity<List<IncidentResponse>> report(@AuthenticationPrincipal Jwt jwt,
                                                         @Valid @RequestBody IncidentRequest request) {

        Angajat employee = access.current(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<IncidentResponse> rows = service.report(employee, request);
        if (rows == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(rows);
    }
}
