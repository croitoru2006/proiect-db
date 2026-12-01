package ro.fuelflow.client.simulator;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.ApiClient;
import ro.fuelflow.client.api.dto.vanzari.VanzareResponse;
import ro.fuelflow.client.simulator.dto.SimulatorOptions;
import ro.fuelflow.client.simulator.dto.SimulatorRequest;

// HTTP-ul sistemului auxiliar; SimulatorApplication il creeaza cu ApiClient fara token.
public class SimulatorApi {

    private final ApiClient api;

    // Primeste clientul HTTP comun, fara dependenta de autentificarea casierului.
    public SimulatorApi(ApiClient api) {
        this.api = api;
    }

    // Returneaza statiile si punctele active catre controllerul simulatorului.
    public ResponseEntity<SimulatorOptions> options() {
        return api.get("/api/simulator/optiuni", SimulatorOptions.class);
    }

    // Returneaza alimentarea inregistrata dupa apasarea butonului de finalizare.
    public ResponseEntity<VanzareResponse> finish(SimulatorRequest request) {
        return api.post("/api/simulator/alimentari", request, VanzareResponse.class);
    }
}
