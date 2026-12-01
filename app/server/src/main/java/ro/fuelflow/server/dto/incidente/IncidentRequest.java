package ro.fuelflow.server.dto.incidente;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

import ro.fuelflow.server.dto.bonuri.BonRequest.VanzareId;

// Datele raportarii; nu expune camp de schimbare a starii incidentului.
public class IncidentRequest {

    @NotEmpty
    @Size(max = 100)
    private List<@NotNull @Valid VanzareId> vanzari;
    @NotBlank
    @Size(max = 20)
    private String inmatriculare;
    @Size(max = 500)
    private String descriere;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public IncidentRequest() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public IncidentRequest(
            List<VanzareId> vanzari,
            String inmatriculare,
            String descriere
    ) {

        this.vanzari = vanzari;
        this.inmatriculare = inmatriculare;
        this.descriere = descriere;
    }

    // Returneaza vanzari catre codul care citeste DTO-ul.
    public List<VanzareId> getVanzari() {
        return vanzari;
    }

    // Completeaza vanzari la citirea sau construirea DTO-ului.
    public void setVanzari(List<VanzareId> vanzari) {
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
