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
import ro.fuelflow.server.services.EchipamenteService;

// Echipamentele cer un administrator si o statie concreta; regulile de salvare sunt in serviciu.
@RestController
@RequestMapping("/api/admin")
public class EchipamenteController {
    private final StatieAccess access;
    private final EchipamenteService service;

    public EchipamenteController(StatieAccess access, EchipamenteService service) {
        this.access = access;
        this.service = service;
    }

    @GetMapping("/rezervoare")
    public ResponseEntity<?> tanks(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        return ResponseEntity.ok(service.tanks(employee.getIdStatie()));
    }

    @PostMapping("/rezervoare/{id}")
    public ResponseEntity<?> tank(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                  @Valid @RequestBody AdminRequest.Rezervor request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        long stationId = employee.getIdStatie();
        String error = service.tank(stationId, id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(service.tanks(stationId));
    }

    @GetMapping("/pompe")
    public ResponseEntity<?> pumps(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        return ResponseEntity.ok(service.pumps(employee.getIdStatie()));
    }

    @PostMapping("/pompe/{id}")
    public ResponseEntity<?> pump(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                  @Valid @RequestBody AdminRequest.Numar request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        long stationId = employee.getIdStatie();
        String error = service.number(stationId, id, request, false);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(service.pumps(stationId));
    }

    @GetMapping("/duze")
    public ResponseEntity<?> nozzles(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        return ResponseEntity.ok(service.nozzles(employee.getIdStatie()));
    }

    @PostMapping("/duze/{id}")
    public ResponseEntity<?> nozzle(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                    @Valid @RequestBody AdminRequest.Duza request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        long stationId = employee.getIdStatie();
        String error = service.nozzle(stationId, id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(service.nozzles(stationId));
    }

    @GetMapping("/statii-ev")
    public ResponseEntity<?> chargers(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        return ResponseEntity.ok(service.chargers(employee.getIdStatie()));
    }

    @PostMapping("/statii-ev/{id}")
    public ResponseEntity<?> charger(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                     @Valid @RequestBody AdminRequest.Numar request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        long stationId = employee.getIdStatie();
        String error = service.number(stationId, id, request, true);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(service.chargers(stationId));
    }

    @GetMapping("/conectori")
    public ResponseEntity<?> connectors(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        return ResponseEntity.ok(service.connectors(employee.getIdStatie()));
    }

    @PostMapping("/conectori/{id}")
    public ResponseEntity<?> connector(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                       @Valid @RequestBody AdminRequest.Conector request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Angajat employee = access.current(jwt);
        if (employee == null) {
            return missingStation();
        }
        long stationId = employee.getIdStatie();
        String error = service.connector(stationId, id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(service.connectors(stationId));
    }

    private ResponseEntity<String> missingStation() {
        return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN)
                .body("Alege o stație pentru echipamente.");
    }
}