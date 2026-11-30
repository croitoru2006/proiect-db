package ro.fuelflow.client.exceptions;

public class JsonException extends RuntimeException {

    private final String endpoint;

    public JsonException(String message, String endpoint) {
        this(message, endpoint, null);
    }

    public JsonException(String message, String endpoint, Throwable cause) {
        super(message, cause);
        this.endpoint = endpoint;
    }

    public String getEndpoint() {
        return endpoint;
    }
}
