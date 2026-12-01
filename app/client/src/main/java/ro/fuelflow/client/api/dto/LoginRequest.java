package ro.fuelflow.client.api.dto;

// Datele formularului de login trimise de AuthApi prin JSON.
public class LoginRequest {

    private String username;
    private String password;

    // LoginPanelController creeaza cererea inaintea apelului catre AuthApi.
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Jackson citeste utilizatorul pentru corpul cererii de login.
    public String getUsername() {
        return username;
    }

    // Jackson citeste parola pentru cerere; loggerul nu afiseaza corpul JSON.
    public String getPassword() {
        return password;
    }
}
