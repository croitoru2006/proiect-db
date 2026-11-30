package ro.fuelflow.client.models;

public final class Session {

    private final String token;
    private final Long userId;
    private final String username;
    private final String role;
    private final Long stationId;

    public Session(String token, Long userId, String username,
                   String role, Long stationId) {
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