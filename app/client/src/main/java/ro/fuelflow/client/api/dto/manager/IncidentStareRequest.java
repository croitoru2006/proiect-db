package ro.fuelflow.client.api.dto.manager;


// Schimba numai starea administrativa; nu inregistreaza o plata.
public class IncidentStareRequest {

    private String stare;

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public IncidentStareRequest() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public IncidentStareRequest(
            String stare
    ) {
        this.stare = stare;
    }

    // Returneaza stare catre codul care citeste DTO-ul.
    public String getStare() {
        return stare;
    }

    // Completeaza stare la citirea ori construirea datelor.
    public void setStare(String stare) {
        this.stare = stare;
    }
}
