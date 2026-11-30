package ro.fuelflow.client.api;

import ro.fuelflow.client.api.dto.LoginRequest;
import ro.fuelflow.client.api.dto.LoginResponse;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthApi {
    private static final Logger logger = LoggerFactory.getLogger(AuthApi.class);

    private final ApiClient apiClient;

    public AuthApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public LoginResponse login(String username, String password) {
        logger.debug("Pregătire cerere de autentificare");

        LoginRequest request = new LoginRequest(username, password);

        return apiClient.post("/api/auth/login", request, LoginResponse.class);
    }
}
