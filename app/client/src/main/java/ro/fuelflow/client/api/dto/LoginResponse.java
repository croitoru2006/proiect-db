package ro.fuelflow.client.api.dto;

// Raspunsul serverului din care LoginPanelController construieste o Session.
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String role;
    private Long stationId;
    private String employeeName;
    private String stationName;

    // Jackson creeaza DTO-ul cand RestClient citeste raspunsul JSON.
    public LoginResponse() {
    }

    // Returneaza JWT-ul catre noua sesiune a clientului.
    public String getToken() {
        return token;
    }

    // Returneaza identitatea contului catre LoginPanelController.
    public Long getUserId() {
        return userId;
    }

    // Returneaza numele care va fi afisat in panoul casierului.
    public String getUsername() {
        return username;
    }

    // Returneaza rolul pentru alegerea panoului dupa autentificare.
    public String getRole() {
        return role;
    }

    // Returneaza statia care va fi pastrata in sesiune.
    public Long getStationId() {
        return stationId;
    }

    // Returneaza numele complet citit din raspunsul serverului.
    public String getEmployeeName() {
        return employeeName;
    }

    // Returneaza denumirea reala a statiei contului.
    public String getStationName() {
        return stationName;
    }
}
