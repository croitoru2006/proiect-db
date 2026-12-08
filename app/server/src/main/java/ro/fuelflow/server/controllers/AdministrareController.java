package ro.fuelflow.server.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.admin.AdminOptions;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;
import ro.fuelflow.server.security.StatieAccess;
import ro.fuelflow.server.services.CatalogService;
import ro.fuelflow.server.services.PersonalService;

// Controller -> serviciu -> repository. Controllerul decide doar raspunsul HTTP.
@RestController
@RequestMapping("/api/admin")
public class AdministrareController {
    private final StatieAccess access;
    private final CatalogService catalog;
    private final PersonalService employees;

    public AdministrareController(StatieAccess access, CatalogService catalog, PersonalService employees) {
        this.access = access;
        this.catalog = catalog;
        this.employees = employees;
    }

    @GetMapping("/optiuni")
    public ResponseEntity<AdminOptions> options(@AuthenticationPrincipal Jwt jwt,
                                                @RequestHeader(name = "X-Station-ID", required = false) Long stationId) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(catalog.options(stationId));
    }

    // Citeste lista; orice refuz de identitate cere reautentificare.
    @GetMapping("/statii")
    public ResponseEntity<TabelResponse> stations(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(catalog.stations());
    }

    // ID-ul 0 creeaza o inregistrare; alt ID modifica inregistrarea existenta.
    @PostMapping("/statii/{id}")
    public ResponseEntity<?> station(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                     @Valid @RequestBody AdminRequest.Statie request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String error = catalog.station(id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(catalog.stations());
    }

    // Citeste lista; orice refuz de identitate cere reautentificare.
    @GetMapping("/furnizori")
    public ResponseEntity<TabelResponse> suppliers(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(catalog.suppliers());
    }

    // ID-ul 0 creeaza o inregistrare; alt ID modifica inregistrarea existenta.
    @PostMapping("/furnizori/{id}")
    public ResponseEntity<?> supplier(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                      @Valid @RequestBody AdminRequest.Furnizor request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String error = catalog.supplier(id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(catalog.suppliers());
    }

    // Citeste lista; orice refuz de identitate cere reautentificare.
    @GetMapping("/carburanti")
    public ResponseEntity<TabelResponse> fuels(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(catalog.fuels());
    }

    // ID-ul 0 creeaza o inregistrare; alt ID modifica inregistrarea existenta.
    @PostMapping("/carburanti/{id}")
    public ResponseEntity<?> fuel(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                  @Valid @RequestBody AdminRequest.Carburant request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String error = catalog.fuel(id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(catalog.fuels());
    }

    // Citeste lista; orice refuz de identitate cere reautentificare.
    @GetMapping("/tipuri-conector")
    public ResponseEntity<TabelResponse> connectorTypes(@AuthenticationPrincipal Jwt jwt) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(catalog.connectorTypes());
    }

    // ID-ul 0 creeaza o inregistrare; alt ID modifica inregistrarea existenta.
    @PostMapping("/tipuri-conector/{id}")
    public ResponseEntity<?> connectorType(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                           @Valid @RequestBody AdminRequest.TipConector request) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String error = catalog.connectorType(id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(catalog.connectorTypes());
    }

    @GetMapping("/angajati")
    public ResponseEntity<TabelResponse> employees(@AuthenticationPrincipal Jwt jwt,
                                                   @RequestHeader(name = "X-Station-ID", required = false) Long stationId) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(employees.list(stationId));
    }

    // Parola goala la editare pastreaza parola existenta; regula apartine serviciului.
    @PostMapping("/angajati/{id}")
    public ResponseEntity<?> employee(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                      @Valid @RequestBody AdminRequest.Angajat request,
                                      @RequestHeader(name = "X-Station-ID", required = false) Long stationId) {
        if (access.admin(jwt) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String error = employees.save(id, request);
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(error);
        }
        return ResponseEntity.ok(employees.list(stationId));
    }
}