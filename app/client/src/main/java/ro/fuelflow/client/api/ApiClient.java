package ro.fuelflow.client.api;

import ro.fuelflow.client.exceptions.ApiException;
import ro.fuelflow.client.exceptions.JsonException;
import ro.fuelflow.client.session.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper; //jackson
    private final SessionManager sessionManager;

    public ApiClient(SessionManager sessionManager) {
        this(sessionManager, configuredBaseUrl());
    }

    public ApiClient(SessionManager sessionManager, String baseUrl) {
        this.sessionManager = sessionManager;
        this.baseUrl = validateBaseUrl(baseUrl);
        this.httpClient = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
        this.objectMapper = new ObjectMapper();
        logger.info("Adresă API: {}", this.baseUrl);
    }

    public <T> T post(String endpoint, Object requestBody, Class<T> responseType) {

        try {
            // Transformam obiectul Java in JSON
            String json;
            try {
                json = objectMapper.writeValueAsString(requestBody);
            } catch (JacksonException e) {
                throw new JsonException("Cererea nu poate fi convertită în JSON.", endpoint, e);
            }

            // Construim adresa completa
            String url = baseUrl + endpoint;
            URI uri = URI.create(url);

            // Initializam builder-ul pentru request
            HttpRequest.Builder builder = HttpRequest.newBuilder();

            // Configuram request-ul
            builder.uri(uri);
            builder.timeout(REQUEST_TIMEOUT);
            builder.header("Content-Type", "application/json");
            builder.header("Accept", "application/json");

            // Serverul foloseste acelasi ID in logurile fluxului de login.
            String flowId = MDC.get("flow");
            if (flowId != null && !flowId.isBlank()) {
                builder.header("X-Flow-ID", flowId);
            }

            // Obtinem tokenul din sesiune
            String token = sessionManager.getToken();

            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token);
            }

            // Pregatim continutul request-ului
            HttpRequest.BodyPublisher body =
                    HttpRequest.BodyPublishers.ofString(json);

            // Stabilim metoda HTTP
            builder.POST(body);

            // Construim request-ul final
            HttpRequest request = builder.build();

            logger.info("Trimitere POST {}", endpoint);
            long started = System.nanoTime();

            // Stabilim cum vrem sa primim raspunsul
            HttpResponse.BodyHandler<String> responseHandler =
                    HttpResponse.BodyHandlers.ofString();

            // Trimitem request-ul si asteptam raspunsul
            HttpResponse<String> response =
                    httpClient.send(request, responseHandler);

            // Extragem codul HTTP
            int statusCode = response.statusCode();

            long elapsedMs = Duration.ofNanos(System.nanoTime() - started).toMillis();
            logger.info("POST {} -> HTTP {} ({} ms)", endpoint, statusCode, elapsedMs);

            // Verificam daca request-ul a avut succes
            if (statusCode < 200 || statusCode >= 300) {
                throw new ApiException(endpoint, statusCode);
            }

            // Extragem continutul raspunsului
            String responseJson = response.body();

            // Transformam JSON-ul in DTO
            try {
                T result = objectMapper.readValue(responseJson, responseType);
                logger.debug("Răspuns JSON citit ca {}", responseType.getSimpleName());
                return result;
            } catch (JacksonException e) {
                throw new JsonException("Răspuns JSON invalid de la server.", endpoint, e);
            }

        } catch (IOException e) {
            throw new ApiException("Eroare de comunicare", endpoint, e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Cerere întreruptă", endpoint, e);
        }
    }

    private static String configuredBaseUrl() {
        String configured = System.getProperty("fuelflow.api.url");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("FUELFLOW_API_URL");
        }
        return configured == null || configured.isBlank() ? "http://localhost:8080" : configured;
    }

    private static String validateBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Adresa API este goală: verifică fuelflow.api.url sau FUELFLOW_API_URL.");
        }
        URI uri;
        try {
            uri = URI.create(baseUrl.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Adresa API nu este un URL valid: verifică fuelflow.api.url sau FUELFLOW_API_URL.", e);
        }
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Adresa API trebuie să fie un URL HTTP/HTTPS, fără credențiale, query sau fragment.");
        }
        return uri.toString().replaceAll("/+$", "");
    }
}
