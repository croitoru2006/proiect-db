package ro.fuelflow.client.api;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.dto.LoginRequest;
import ro.fuelflow.client.api.dto.LoginResponse;

// Grupa HTTP de autentificare; este creata manual de ClientApplication pentru LoginPanelController.
public class AuthApi {

    private final ApiClient apiClient;

    // Primeste clientul HTTP comun prin constructor, fara pornirea unui container Spring pe desktop.
    public AuthApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    // Returneaza raspunsul de login catre controller; codul HTTP arata daca autentificarea a reusit.
    public ResponseEntity<LoginResponse> login(String username, String password) {
        LoginRequest request = new LoginRequest(username, password);
        return apiClient.post("/api/auth/login", request, LoginResponse.class);
    }
}
