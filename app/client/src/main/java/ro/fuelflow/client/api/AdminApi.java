package ro.fuelflow.client.api;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.api.dto.admin.AdminRequest;
import ro.fuelflow.client.api.dto.admin.RaportResponse;
import ro.fuelflow.client.api.dto.admin.TabelResponse;

import java.time.LocalDate;

// Operatiile de administrare; API-urile sunt independente si primesc acelasi ApiClient al sesiunii.
public class AdminApi {

    private final ApiClient http;

    // StatieController fixeaza in ApiClient tokenul si statia aleasa pentru aceasta zona de lucru.
    public AdminApi(ApiClient http) {
        this.http = http;
    }

    // Returneaza listele de referinte necesare formularelor si selectorului de statie.
    public ResponseEntity<AdminOptions> references() {
        return http.get("/api/admin/optiuni", AdminOptions.class);
    }

    // Returneaza tabelul categoriei alese; categoria este stabilita de meniul aplicatiei.
    public ResponseEntity<TabelResponse> table(String resource) {
        return http.get("/api/admin/" + resource, TabelResponse.class);
    }

    // Trimite DTO-ul formularului; ID-ul 0 creeaza o inregistrare noua.
    public ResponseEntity<TabelResponse> save(String resource, long id, Object request) {
        return http.post("/api/admin/" + resource + "/" + id, request, TabelResponse.class);
    }

    // Genereaza raportul numai la cererea utilizatorului, cu ambele date incluse.
    public ResponseEntity<RaportResponse> report(LocalDate from, LocalDate to) {
        return http.get("/api/admin/rapoarte?deLa=" + from + "&panaLa=" + to, RaportResponse.class);
    }

    // Returneaza tarifele, istoricul, sugestiile si costurile facturate.
    public ResponseEntity<RaportResponse.Sectiune[]> prices() {
        return http.get("/api/admin/preturi", RaportResponse.Sectiune[].class);
    }

    // Confirma pretul prin procedura existenta si returneaza tabelele actualizate.
    public ResponseEntity<RaportResponse.Sectiune[]> changePrice(AdminRequest.Pret request) {
        return http.post("/api/admin/preturi", request, RaportResponse.Sectiune[].class);
    }
}
