package ro.fuelflow.client.api.dto;

public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String role;
    private Long stationId;

    public LoginResponse() {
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