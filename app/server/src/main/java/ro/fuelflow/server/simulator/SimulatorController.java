package ro.fuelflow.server.simulator;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.fuelflow.server.dto.vanzari.VanzareResponse;
import ro.fuelflow.server.simulator.dto.SimulatorOptions;
import ro.fuelflow.server.simulator.dto.SimulatorRequest;

// API public al sistemului auxiliar simulat, disponibil cand serverul aplicatiei este pornit.
@RestController
@RequestMapping("/api/simulator")
public class SimulatorController {

    private final SimulatorService service;

    // Spring injecteaza serviciul separat al simulatorului.
    public SimulatorController(SimulatorService service) {
        this.service = service;
    }

    // Returneaza statii si echipamente active catre fereastra simulatorului.
    @GetMapping("/optiuni")
    public SimulatorOptions options() {
        return service.options();
    }

    // Returneaza vanzarea finalizata sau 400; validarea de forma este realizata de Spring.
    @PostMapping("/alimentari")
    public ResponseEntity<VanzareResponse> finish(@Valid @RequestBody SimulatorRequest request) {
        VanzareResponse sale = service.finish(request);
        if (sale == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(sale);
    }
}
