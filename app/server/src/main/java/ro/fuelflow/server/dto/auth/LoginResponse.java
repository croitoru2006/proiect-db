package ro.fuelflow.server.dto.auth;

public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String role;
    private Long stationId;

    public LoginResponse() {
    }

    // Campurile au aceleasi nume ca DTO-ul asteptat de client.
    public LoginResponse(String token, Long userId, String username, String role, Long stationId) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.stationId = stationId;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public Long getStationId() {
        return stationId;
    }
}
