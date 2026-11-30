package ro.fuelflow.client.exceptions;

public class ApiException extends RuntimeException {

    private final String endpoint;
    private final Integer statusCode;

    public ApiException(String message) {
        this(message, null, null, null);
    }

    public ApiException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    public ApiException(String endpoint, int statusCode) {
        this("HTTP " + statusCode, endpoint, statusCode, null);
    }

    public ApiException(String message, String endpoint, Throwable cause) {
        this(message, endpoint, null, cause);
    }

    private ApiException(String message, String endpoint, Integer statusCode, Throwable cause) {
        super(message, cause);
        this.endpoint = endpoint;
        this.statusCode = statusCode;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public Integer getStatusCode() {
        return statusCode;
    }
}
