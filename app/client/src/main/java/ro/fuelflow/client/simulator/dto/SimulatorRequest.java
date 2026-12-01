package ro.fuelflow.client.simulator.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Cantitatea finalizata la o duza sau un conector, trimisa de simulator.
public class SimulatorRequest {

    private Long statieId;
    private String tip;
    private Long punctId;
    private LocalDateTime inceput;
    private BigDecimal cantitate;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public SimulatorRequest() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public SimulatorRequest(
            Long statieId,
            String tip,
            Long punctId,
            LocalDateTime inceput,
            BigDecimal cantitate
    ) {

        this.statieId = statieId;
        this.tip = tip;
        this.punctId = punctId;
        this.inceput = inceput;
        this.cantitate = cantitate;
    }

    // Returneaza statieId catre codul care citeste DTO-ul.
    public Long getStatieId() {
        return statieId;
    }

    // Completeaza statieId la citirea sau construirea DTO-ului.
    public void setStatieId(Long statieId) {
        this.statieId = statieId;
    }

    // Returneaza tip catre codul care citeste DTO-ul.
    public String getTip() {
        return tip;
    }

    // Completeaza tip la citirea sau construirea DTO-ului.
    public void setTip(String tip) {
        this.tip = tip;
    }

    // Returneaza punctId catre codul care citeste DTO-ul.
    public Long getPunctId() {
        return punctId;
    }

    // Completeaza punctId la citirea sau construirea DTO-ului.
    public void setPunctId(Long punctId) {
        this.punctId = punctId;
    }

    // Returneaza inceput catre codul care citeste DTO-ul.
    public LocalDateTime getInceput() {
        return inceput;
    }

    // Completeaza inceput la citirea sau construirea DTO-ului.
    public void setInceput(LocalDateTime inceput) {
        this.inceput = inceput;
    }

    // Returneaza cantitate catre codul care citeste DTO-ul.
    public BigDecimal getCantitate() {
        return cantitate;
    }

    // Completeaza cantitate la citirea sau construirea DTO-ului.
    public void setCantitate(BigDecimal cantitate) {
        this.cantitate = cantitate;
    }
}
