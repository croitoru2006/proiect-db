package ro.fuelflow.client.api.dto.incidente;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Datele de consultare ale incidentului, inclusiv daca vanzarea a fost incasata.
public class IncidentResponse {

    private Long id;
    private String tip;
    private Long idVanzare;
    private String produs;
    private BigDecimal valoare;
    private String inmatriculare;
    private String descriere;
    private LocalDateTime dataOra;
    private String stare;
    private boolean achitat;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public IncidentResponse() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public IncidentResponse(
            Long id,
            String tip,
            Long idVanzare,
            String produs,
            BigDecimal valoare,
            String inmatriculare,
            String descriere,
            LocalDateTime dataOra,
            String stare,
            boolean achitat
    ) {

        this.id = id;
        this.tip = tip;
        this.idVanzare = idVanzare;
        this.produs = produs;
        this.valoare = valoare;
        this.inmatriculare = inmatriculare;
        this.descriere = descriere;
        this.dataOra = dataOra;
        this.stare = stare;
        this.achitat = achitat;
    }

    // Returneaza id catre codul care citeste DTO-ul.
    public Long getId() {
        return id;
    }

    // Completeaza id la citirea sau construirea DTO-ului.
    public void setId(Long id) {
        this.id = id;
    }

    // Returneaza tip catre codul care citeste DTO-ul.
    public String getTip() {
        return tip;
    }

    // Completeaza tip la citirea sau construirea DTO-ului.
    public void setTip(String tip) {
        this.tip = tip;
    }

    // Returneaza idVanzare catre codul care citeste DTO-ul.
    public Long getIdVanzare() {
        return idVanzare;
    }

    // Completeaza idVanzare la citirea sau construirea DTO-ului.
    public void setIdVanzare(Long idVanzare) {
        this.idVanzare = idVanzare;
    }

    // Returneaza produs catre codul care citeste DTO-ul.
    public String getProdus() {
        return produs;
    }

    // Completeaza produs la citirea sau construirea DTO-ului.
    public void setProdus(String produs) {
        this.produs = produs;
    }

    // Returneaza valoare catre codul care citeste DTO-ul.
    public BigDecimal getValoare() {
        return valoare;
    }

    // Completeaza valoare la citirea sau construirea DTO-ului.
    public void setValoare(BigDecimal valoare) {
        this.valoare = valoare;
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

    // Returneaza dataOra catre codul care citeste DTO-ul.
    public LocalDateTime getDataOra() {
        return dataOra;
    }

    // Completeaza dataOra la citirea sau construirea DTO-ului.
    public void setDataOra(LocalDateTime dataOra) {
        this.dataOra = dataOra;
    }

    // Returneaza stare catre codul care citeste DTO-ul.
    public String getStare() {
        return stare;
    }

    // Completeaza stare la citirea sau construirea DTO-ului.
    public void setStare(String stare) {
        this.stare = stare;
    }

    // Returneaza achitat catre codul care citeste DTO-ul.
    public boolean isAchitat() {
        return achitat;
    }

    // Completeaza achitat la citirea sau construirea DTO-ului.
    public void setAchitat(boolean achitat) {
        this.achitat = achitat;
    }
}
