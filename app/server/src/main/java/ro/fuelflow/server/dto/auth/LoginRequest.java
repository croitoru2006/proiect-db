package ro.fuelflow.server.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datele de login citite de Jackson si validate de Spring in AuthController.
public class LoginRequest {

    @NotBlank
    @Size(max = 50)
    private String username;
    @NotBlank
    private String password;

    // Jackson foloseste constructorul gol si setterele pentru cererea JSON.
    public LoginRequest() {
    }

    // Permite construirea explicita a cererii de autentificare.
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Returneaza numele contului catre AuthService.
    public String getUsername() {
        return username;
    }

    // Returneaza parola catre verificarea BCrypt; aceasta nu este scrisa in log.
    public String getPassword() {
        return password;
    }

    // Jackson completeaza utilizatorul din JSON-ul clientului.
    public void setUsername(String username) {
        this.username = username;
    }

    // Jackson completeaza parola din JSON-ul clientului.
    public void setPassword(String password) {
        this.password = password;
    }
}
