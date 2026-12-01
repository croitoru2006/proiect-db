package ro.fuelflow.client.api.dto.incidente;

import java.util.List;

import ro.fuelflow.client.api.dto.bonuri.BonRequest;

// Datele raportarii; nu expune camp de schimbare a starii incidentului.
public class IncidentRequest {

    private List<BonRequest.VanzareId> vanzari;
    private String inmatriculare;
    private String descriere;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public IncidentRequest() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public IncidentRequest(
            List<BonRequest.VanzareId> vanzari,
            String inmatriculare,
            String descriere
    ) {

        this.vanzari = vanzari;
        this.inmatriculare = inmatriculare;
        this.descriere = descriere;
    }

    // Returneaza vanzari catre codul care citeste DTO-ul.
    public List<BonRequest.VanzareId> getVanzari() {
        return vanzari;
    }

    // Completeaza vanzari la citirea sau construirea DTO-ului.
    public void setVanzari(List<BonRequest.VanzareId> vanzari) {
        this.vanzari = vanzari;
    }

    // Returneaza inmatriculare catre codul care citeste DTO-ul.
    public String getInmatriculare() {
        return inmatriculare;
    }

    // Completeaza inmatriculare la citirea sau construirea DTO-ului.
    public void setInmatriculare(String inmatriculare) {
        this.inmatriculare = inmatriculare;
    }

    // Returneaza descriere catre codul care citeste DTO-ul.
    public String getDescriere() {
        return descriere;
    }

    // Completeaza descriere la citirea sau construirea DTO-ului.
    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }
}
