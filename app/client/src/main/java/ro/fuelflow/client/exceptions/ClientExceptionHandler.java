package ro.fuelflow.client.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.ConnectException;
import java.net.http.HttpTimeoutException;

public class ClientExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(ClientExceptionHandler.class);

    public String handle(Exception e) {
        return handle("Client", e);
    }

    public String handle(String operation, Exception e) {
        if (e instanceof ApiException apiException) {
            logger.warn("{} | API {} | {}", operation, apiException.getEndpoint(), e.getMessage());
            logger.debug("Detalii pentru " + operation, e);
            return apiMessage(apiException);
        }
        if (e instanceof JsonException jsonException) {
            logger.warn("{} | JSON {} | {}", operation, jsonException.getEndpoint(), e.getMessage());
            logger.debug("Detalii pentru " + operation, e);
            return jsonException.getMessage();
        }
        if (e instanceof InterruptedException) {
            logger.warn("{} | Operație întreruptă", operation);
            return "Operația a fost întreruptă.";
        }
        if (e instanceof IllegalArgumentException) {
            logger.error("{} | Configurație invalidă: {}", operation, e.getMessage());
            return "Configurație invalidă. Verifică logul.";
        }

        logger.error(operation + " | Eroare neașteptată", e);
        return "Eroare internă. Verifică logul clientului.";
    }

    private String apiMessage(ApiException e) {
        Integer statusCode = e.getStatusCode();
        if (statusCode != null) {
            return switch (statusCode) {
                case 401 -> "Date de autentificare incorecte (HTTP 401).";
                case 403 -> "Acces nepermis pentru acest cont (HTTP 403).";
                case 404, 405 -> "Serviciu de login indisponibil (HTTP " + statusCode + ").";
                case 408, 504 -> "Serverul nu a răspuns la timp (HTTP " + statusCode + ").";
                case 429 -> "Prea multe încercări. Revino mai târziu.";
                default -> statusCode >= 500
                        ? "Server indisponibil (HTTP " + statusCode + ")."
                        : "Cerere respinsă (HTTP " + statusCode + ").";
            };
        }

        for (Throwable cause = e.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException) {
                return "Serverul nu a răspuns la timp.";
            }
            if (cause instanceof ConnectException) {
                return "Nu se poate realiza conexiunea la server.";
            }
            if (cause instanceof InterruptedException) {
                return "Cererea către server a fost întreruptă.";
            }
        }
        return "Eroare de comunicare cu serverul.";
    }
}
