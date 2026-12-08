package ro.fuelflow.client.api.dto.manager;

import java.math.BigDecimal;

// Stocul unui rezervor din V03/Q05, numai pentru consultare.
public class StocResponse {

    private Long id;
    private int numar;
    private String produs;
    private BigDecimal capacitate;
    private BigDecimal stoc;
    private BigDecimal minim;
    private BigDecimal liber;
    private boolean alerta;

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public StocResponse() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public StocResponse(
            Long id,
            int numar,
            String produs,
            BigDecimal capacitate,
            BigDecimal stoc,
            BigDecimal minim,
            BigDecimal liber,
            boolean alerta
    ) {
        this.id = id;
        this.numar = numar;
        this.produs = produs;
        this.capacitate = capacitate;
        this.stoc = stoc;
        this.minim = minim;
        this.liber = liber;
        this.alerta = alerta;
    }

    // Returneaza id catre codul care citeste DTO-ul.
    public Long getId() {
        return id;
    }

    // Completeaza id la citirea ori construirea datelor.
    public void setId(Long id) {
        this.id = id;
    }

    // Returneaza numar catre codul care citeste DTO-ul.
    public int getNumar() {
        return numar;
    }

    // Completeaza numar la citirea ori construirea datelor.
    public void setNumar(int numar) {
        this.numar = numar;
    }

    // Returneaza produs catre codul care citeste DTO-ul.
    public String getProdus() {
        return produs;
    }

    // Completeaza produs la citirea ori construirea datelor.
    public void setProdus(String produs) {
        this.produs = produs;
    }

    // Returneaza capacitate catre codul care citeste DTO-ul.
    public BigDecimal getCapacitate() {
        return capacitate;
    }

    // Completeaza capacitate la citirea ori construirea datelor.
    public void setCapacitate(BigDecimal capacitate) {
        this.capacitate = capacitate;
    }

    // Returneaza stoc catre codul care citeste DTO-ul.
    public BigDecimal getStoc() {
        return stoc;
    }

    // Completeaza stoc la citirea ori construirea datelor.
    public void setStoc(BigDecimal stoc) {
        this.stoc = stoc;
    }

    // Returneaza minim catre codul care citeste DTO-ul.
    public BigDecimal getMinim() {
        return minim;
    }

    // Completeaza minim la citirea ori construirea datelor.
    public void setMinim(BigDecimal minim) {
        this.minim = minim;
    }

    // Returneaza liber catre codul care citeste DTO-ul.
    public BigDecimal getLiber() {
        return liber;
    }

    // Completeaza liber la citirea ori construirea datelor.
    public void setLiber(BigDecimal liber) {
        this.liber = liber;
    }

    // Returneaza alerta catre codul care citeste DTO-ul.
    public boolean isAlerta() {
        return alerta;
    }

    // Completeaza alerta la citirea ori construirea datelor.
    public void setAlerta(boolean alerta) {
        this.alerta = alerta;
    }
}
