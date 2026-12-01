package ro.fuelflow.server.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.fuelflow.server.dto.vanzari.VanzareResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.security.CasierAccess;
import ro.fuelflow.server.services.VanzariService;

import java.util.List;

// Endpoint-ul de citire folosit periodic de client; statia este obtinuta din cont, nu din URL.
@RestController
@RequestMapping("/api/casier/vanzari")
public class VanzariController {

    private final VanzariService service;
    private final CasierAccess access;

    // Spring injecteaza serviciul de vanzari si verificarea contului curent.
    public VanzariController(VanzariService service, CasierAccess access) {
        this.service = service;
        this.access = access;
    }

    // Returneaza clientului lista statiei sau cere autentificare daca identitatea s-a modificat.
    @GetMapping
    public ResponseEntity<List<VanzareResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        Angajat employee = access.current(jwt);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(service.list(employee.getIdStatie()));
    }
}
