package ro.fuelflow.server.dto.auth;

public class LoginRequest {
    private String username;
    private String password;

    // Jackson foloseste constructorul gol si setterele pentru cererea JSON.
    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
