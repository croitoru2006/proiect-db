package ro.fuelflow.client.models;

// Identitatea si JWT-ul unui login; clientul creeaza o sesiune noua la fiecare autentificare.
public final class Session {

    private final String token;
    private final Long userId;
    private final String username;
    private final String role;
    private final Long stationId;
    private final String employeeName;
    private final String stationName;

    // LoginPanelController o construieste; ClientApplication o inregistreaza in SessionManager.
    public Session(String token, Long userId, String username,
                   String role, Long stationId, String employeeName, String stationName) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.stationId = stationId;
        this.employeeName = employeeName;
        this.stationName = stationName;
    }

    // Returneaza tokenul catre ApiClient pentru antetul Authorization.
    public String getToken() {
        return token;
    }

    // Returneaza ID-ul angajatului catre componentele clientului.
    public Long getUserId() {
        return userId;
    }

    // Returneaza numele afisat in antetul panoului de casier.
    public String getUsername() {
        return username;
    }

    // Returneaza rolul pentru alegerea panoului dupa login.
    public String getRole() {
        return role;
    }

    // Returneaza statia afisata de interfata; serverul verifica separat accesul real.
    public Long getStationId() {
        return stationId;
    }

    // Returneaza numele complet pentru afisarea angajatului conectat.
    public String getEmployeeName() {
        return employeeName;
    }

    // Returneaza denumirea statiei pentru antetul casierului.
    public String getStationName() {
        return stationName;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean canManage() {
        return isAdmin() || "MANAGER".equals(role);
    }

    public boolean hasStation() {
        return stationId != null;
    }

    // Schimbarea statiei nu modifica sesiunea folosita de cererile deja pornite.
    public Session withStation(Long id, String name) {
        return new Session(token, userId, username, role, id, employeeName, name);
    }
}
