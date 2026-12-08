package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.incidente.IncidentResponse;
import ro.fuelflow.server.dto.manager.DashboardResponse;
import ro.fuelflow.server.dto.manager.IncidentStareRequest;
import ro.fuelflow.server.dto.manager.StocResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.IncidenteService;
import ro.fuelflow.server.services.ManagerService;

import java.util.List;
import java.time.LocalDate;
import java.time.ZoneId;

// Dashboard, stocuri si solutionarea incidentelor din statia managerului; nu expune administrare globala.
@RestController
@RequestMapping("/api/manager")
public class ManagerController {

    private final ManagerService service;
    private final IncidenteService incidents;
    private final StatieAccess access;

    // Spring injecteaza citirile, serviciul incidentelor si verificarea rolului curent.
    public ManagerController(ManagerService service, IncidenteService incidents, StatieAccess access) {
        this.service = service;
        this.incidents = incidents;
        this.access = access;
    }

    // Returneaza indicatorii zilei numai pentru statia inscrisa in sesiunea managerului.
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> dashboard(@AuthenticationPrincipal Jwt jwt,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate zi) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.dashboard(employee.getIdStatie(), zi == null ? LocalDate.now(ZoneId.of("Europe/Bucharest")) : zi));
    }

    // Returneaza stocurile si alertele; nu exista endpoint de modificare pentru manager.
    @GetMapping("/stocuri")
    public ResponseEntity<List<StocResponse>> stocks(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.stocks(employee.getIdStatie()));
    }

    // Modifica numai starea administrativa a unui incident propriu; nu emite bon si nu confirma plata.
    @PostMapping("/incidente/{id}/stare")
    public ResponseEntity<List<IncidentResponse>> changeIncident(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                                                 @Valid @RequestBody IncidentStareRequest request) {
        Angajat employee = access.manager(jwt);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<IncidentResponse> result = incidents.changeState(employee, id, request.getStare());
        if (result == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(result);
    }
}
