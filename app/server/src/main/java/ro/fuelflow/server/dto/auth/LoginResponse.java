package ro.fuelflow.server.dto.auth;

// Raspunsul de autentificare serializat de Jackson pentru clientul Swing.
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String role;
    private Long stationId;
    private String employeeName;
    private String stationName;

    // Constructor simplu pentru instrumentele care citesc DTO-ul.
    public LoginResponse() {
    }

    // Campurile au aceleasi nume ca DTO-ul asteptat de client.
    public LoginResponse(String token, Long userId, String username, String role, Long stationId,
                         String employeeName, String stationName) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.stationId = stationId;
        this.employeeName = employeeName;
        this.stationName = stationName;
    }

    // Returneaza JWT-ul pentru proprietatea token din raspunsul JSON.
    public String getToken() {
        return token;
    }

    // Returneaza ID-ul contului catre raspunsul trimis clientului.
    public Long getUserId() {
        return userId;
    }

    // Returneaza utilizatorul afisat in panoul clientului.
    public String getUsername() {
        return username;
    }

    // Returneaza rolul care determina panoul afisat dupa login.
    public String getRole() {
        return role;
    }

    // Returneaza statia contului pentru identitatea afisata de client.
    public Long getStationId() {
        return stationId;
    }

    // Jackson trimite numele complet al angajatului catre client.
    public String getEmployeeName() {
        return employeeName;
    }

    // Jackson trimite denumirea statiei catre antetul casierului.
    public String getStationName() {
        return stationName;
    }
}
