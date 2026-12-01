package ro.fuelflow.client.api;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.dto.bonuri.BonRequest;
import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.api.dto.incidente.IncidentRequest;
import ro.fuelflow.client.api.dto.incidente.IncidentResponse;
import ro.fuelflow.client.api.dto.livrari.LivrareRequest;
import ro.fuelflow.client.api.dto.livrari.LivrareResponse;
import ro.fuelflow.client.api.dto.livrari.ReceptieOptions;
import ro.fuelflow.client.api.dto.vanzari.VanzareResponse;

import java.time.LocalDate;
import java.util.Map;

// Grupa HTTP a casierului; ClientApplication o creeaza cu ApiClient legat de sesiunea curenta.
public class CasierApi {

    private final ApiClient api;

    // Primeste clientul HTTP autentificat, reutilizat de controller-ele casierului.
    public CasierApi(ApiClient api) {
        this.api = api;
    }

    // Returneaza vanzarile statiei catre VanzariController.
    public ResponseEntity<VanzareResponse[]> sales() {
        return api.get("/api/casier/vanzari", VanzareResponse[].class);
    }

    // Returneaza istoricul propriu catre BonuriController.
    public ResponseEntity<BonResponse[]> receipts(LocalDate day) {
        return api.get("/api/casier/bonuri?zi=" + day, BonResponse[].class);
    }

    // Returneaza bonul complet pentru consultare si tiparire.
    public ResponseEntity<BonResponse> receipt(long id) {
        return api.get("/api/casier/bonuri/" + id, BonResponse.class);
    }

    // Returneaza bonul emis pe baza selectiei si a platii.
    public ResponseEntity<BonResponse> issue(BonRequest request) {
        return api.post("/api/casier/bonuri", request, BonResponse.class);
    }

    // Returneaza bonul anulat si liniile desprinse, folosite pentru marcajul temporar.
    public ResponseEntity<BonResponse> cancel(long id) {
        return api.post("/api/casier/bonuri/" + id + "/anulare", Map.of(), BonResponse.class);
    }

    // Returneaza incidentele statiei catre panoul consultabil.
    public ResponseEntity<IncidentResponse[]> incidents() {
        return api.get("/api/casier/incidente", IncidentResponse[].class);
    }

    // Trimite raportarea si returneaza lista actualizata, fara operatii de schimbare a starii.
    public ResponseEntity<IncidentResponse[]> report(IncidentRequest request) {
        return api.post("/api/casier/incidente", request, IncidentResponse[].class);
    }

    // Returneaza optiunile de receptie pentru comenzi existente.
    public ResponseEntity<ReceptieOptions> deliveryOptions() {
        return api.get("/api/casier/livrari/optiuni", ReceptieOptions.class);
    }

    // Returneaza istoricul receptiilor din statia casierului.
    public ResponseEntity<LivrareResponse[]> deliveries(LocalDate day) {
        return api.get("/api/casier/livrari?zi=" + day, LivrareResponse[].class);
    }

    // Returneaza receptiile actualizate dupa salvarea descarcarilor.
    public ResponseEntity<LivrareResponse[]> receive(LivrareRequest request) {
        return api.post("/api/casier/livrari", request, LivrareResponse[].class);
    }
}
