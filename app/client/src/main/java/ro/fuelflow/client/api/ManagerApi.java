package ro.fuelflow.client.api;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.dto.comenzi.ComandaOptions;
import ro.fuelflow.client.api.dto.comenzi.ComandaRequest;
import ro.fuelflow.client.api.dto.comenzi.ComandaResponse;
import ro.fuelflow.client.api.dto.incidente.IncidentResponse;
import ro.fuelflow.client.api.dto.manager.DashboardResponse;
import ro.fuelflow.client.api.dto.manager.IncidentStareRequest;
import ro.fuelflow.client.api.dto.manager.StocResponse;

import java.util.Map;
import java.time.LocalDate;

// Apelurile suplimentare ale managerului; operatiile de casier reutilizeaza CasierApi.
public class ManagerApi {

    private final ApiClient api;
    private final String dashboardEndpoint;

    // Dashboardul adminului accepta si reteaua intreaga; restul operatiilor sunt comune.
    public ManagerApi(ApiClient api, boolean admin) {
        this.api = api;
        if (admin) {
            dashboardEndpoint = "/api/admin/dashboard";
        } else {
            dashboardEndpoint = "/api/manager/dashboard";
        }
    }

    // Returneaza indicatorii zilei catre controllerul dashboardului.
    public ResponseEntity<DashboardResponse> dashboard(LocalDate day) {
        return api.get(dashboardEndpoint + "?zi=" + day, DashboardResponse.class);
    }

    // Returneaza rezervoarele si alertele catre panoul de stocuri.
    public ResponseEntity<StocResponse[]> stocks() {
        return api.get("/api/manager/stocuri", StocResponse[].class);
    }

    // Returneaza toate comenzile statiei, impreuna cu liniile si progresul lor.
    public ResponseEntity<ComandaResponse[]> orders() {
        return api.get("/api/manager/comenzi", ComandaResponse[].class);
    }

    // Returneaza listele active pentru formularul unei comenzi.
    public ResponseEntity<ComandaOptions> options() {
        return api.get("/api/manager/comenzi/optiuni", ComandaOptions.class);
    }

    // Returneaza istoricul actualizat dupa crearea unei comenzi.
    public ResponseEntity<ComandaResponse[]> create(ComandaRequest request) {
        return api.post("/api/manager/comenzi", request, ComandaResponse[].class);
    }

    // Returneaza istoricul dupa editarea unei comenzi fara receptii.
    public ResponseEntity<ComandaResponse[]> update(long id, ComandaRequest request) {
        return api.post("/api/manager/comenzi/" + id, request, ComandaResponse[].class);
    }

    // Returneaza istoricul dupa anulare; HTTP 409 indica o comanda care nu mai este eligibila.
    public ResponseEntity<ComandaResponse[]> cancel(long id) {
        return api.post("/api/manager/comenzi/" + id + "/anulare", Map.of(), ComandaResponse[].class);
    }

    // Returneaza incidentele actualizate dupa schimbarea manuala a starii.
    public ResponseEntity<IncidentResponse[]> changeIncident(long id, String state) {
        return api.post("/api/manager/incidente/" + id + "/stare", new IncidentStareRequest(state), IncidentResponse[].class);
    }
}
