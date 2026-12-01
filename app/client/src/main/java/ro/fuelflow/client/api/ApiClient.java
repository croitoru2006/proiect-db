package ro.fuelflow.client.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import ro.fuelflow.client.models.Session;

import java.net.http.HttpClient;
import java.time.Duration;

// Executa HTTP si conversia JSON prin Spring; ClientApplication il creeaza pentru login sau o sesiune fixa.
public class ApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);

    private final RestClient client;
    private final String token;

    // Creeaza clientul fara token, folosit de AuthApi si de simulator.
    public ApiClient() {
        this(configuredBaseUrl(), null);
    }

    // Fixeaza tokenul sesiunii; o cerere veche nu poate folosi tokenul unui alt utilizator.
    public ApiClient(Session session) {
        this(configuredBaseUrl(), session.getToken());
    }

    // Constructorul explicit permite verificarea cu un server de test, fara schimbarea configuratiei.
    public ApiClient(String baseUrl, String token) {
        this.token = token;

        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(http);
        requests.setReadTimeout(Duration.ofSeconds(10));

        RestClient.Builder builder = RestClient.builder();
        builder.baseUrl(baseUrl.strip().replaceAll("/+$", ""));
        builder.requestFactory(requests);
        builder.defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE);
        builder.requestInterceptor((request, body, execution) -> {
            String flow = MDC.get("flow");

            if (flow != null) {
                request.getHeaders().set("X-Flow-ID", flow);
            }
            if (this.token != null) {
                request.getHeaders().setBearerAuth(this.token);
            }

            return execution.execute(request, body);
        });

        client = builder.build();
        logger.info("Client HTTP configurat pentru {}", baseUrl);
    }

    // Returneaza raspunsul GET catre API-ul zonei; Spring transforma JSON-ul in tipul cerut.
    public <T> ResponseEntity<T> get(String endpoint, Class<T> responseType) {
        RestClient.RequestHeadersSpec<?> request = client.get().uri(endpoint);
        return exchange(request, endpoint, responseType, Level.DEBUG);
    }

    // Trimite DTO-ul ca JSON si returneaza raspunsul catre AuthApi, CasierApi sau SimulatorApi.
    public <T> ResponseEntity<T> post(String endpoint, Object body, Class<T> responseType) {
        RestClient.RequestBodySpec request = client.post().uri(endpoint);
        request.contentType(MediaType.APPLICATION_JSON);
        request.body(body);
        return exchange(request, endpoint, responseType, Level.INFO);
    }

    // Pastreaza codul HTTP pentru controller; erorile se logheaza fara exceptii personalizate.
    private <T> ResponseEntity<T> exchange(RestClient.RequestHeadersSpec<?> request,
                                           String endpoint,
                                           Class<T> responseType,
                                           Level level) {

        long started = System.nanoTime();

        return request.exchange((sent, response) -> {
            long elapsed = Duration.ofNanos(System.nanoTime() - started).toMillis();
            boolean success = response.getStatusCode().is2xxSuccessful();
            Level actual = success ? level : Level.WARN;

            logger.atLevel(actual).log("{} {} -> HTTP {} ({} ms)",
                    sent.getMethod(), endpoint, response.getStatusCode().value(), elapsed);

            T body = success ? response.bodyTo(responseType) : null;
            return new ResponseEntity<>(body, response.getHeaders(), response.getStatusCode());
        });
    }

    // Citeste aceeasi proprietate Java sau variabila de mediu folosita anterior de client.
    private static String configuredBaseUrl() {
        String configured = System.getProperty("fuelflow.api.url");

        if (configured == null || configured.isBlank()) {
            configured = System.getenv("FUELFLOW_API_URL");
        }

        return configured == null || configured.isBlank() ? "http://localhost:8080" : configured;
    }
}
