package ro.fuelflow.server.simulator.dto;

import java.math.BigDecimal;
import java.util.List;

// Statiile si punctele active de alimentare folosite numai de simulator.
public class SimulatorOptions {

    private List<Statie> statii;
    private List<Punct> puncte;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public SimulatorOptions() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public SimulatorOptions(
            List<Statie> statii,
            List<Punct> puncte
    ) {

        this.statii = statii;
        this.puncte = puncte;
    }

    // Returneaza statii catre codul care citeste DTO-ul.
    public List<Statie> getStatii() {
        return statii;
    }

    // Completeaza statii la citirea sau construirea DTO-ului.
    public void setStatii(List<Statie> statii) {
        this.statii = statii;
    }

    // Returneaza puncte catre codul care citeste DTO-ul.
    public List<Punct> getPuncte() {
        return puncte;
    }

    // Completeaza puncte la citirea sau construirea DTO-ului.
    public void setPuncte(List<Punct> puncte) {
        this.puncte = puncte;
    }

    // Statie activa selectabila in simulator.
    public static class Statie {

        private Long id;
        private String denumire;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public Statie() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public Statie(
                Long id,
                String denumire
        ) {

            this.id = id;
            this.denumire = denumire;
        }

        // Returneaza id catre codul care citeste DTO-ul.
        public Long getId() {
            return id;
        }

        // Completeaza id la citirea sau construirea DTO-ului.
        public void setId(Long id) {
            this.id = id;
        }

        // Returneaza denumire catre codul care citeste DTO-ul.
        public String getDenumire() {
            return denumire;
        }

        // Completeaza denumire la citirea sau construirea DTO-ului.
        public void setDenumire(String denumire) {
            this.denumire = denumire;
        }
    }

    // Format comun pentru duza sau conector; pretul si cantitatea disponibila provin din SQL.
    public static class Punct {

        private Long statieId;
        private String tip;
        private Long echipamentId;
        private int numarEchipament;
        private Long id;
        private int numar;
        private String produs;
        private String unitate;
        private BigDecimal pretUnitar;
        private BigDecimal disponibil;
        private BigDecimal putereKw;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public Punct() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public Punct(
                Long statieId,
                String tip,
                Long echipamentId,
                int numarEchipament,
                Long id,
                int numar,
                String produs,
                String unitate,
                BigDecimal pretUnitar,
                BigDecimal disponibil,
                BigDecimal putereKw
        ) {

            this.statieId = statieId;
            this.tip = tip;
            this.echipamentId = echipamentId;
            this.numarEchipament = numarEchipament;
            this.id = id;
            this.numar = numar;
            this.produs = produs;
            this.unitate = unitate;
            this.pretUnitar = pretUnitar;
            this.disponibil = disponibil;
            this.putereKw = putereKw;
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

        // Returneaza echipamentId catre codul care citeste DTO-ul.
        public Long getEchipamentId() {
            return echipamentId;
        }

        // Completeaza echipamentId la citirea sau construirea DTO-ului.
        public void setEchipamentId(Long echipamentId) {
            this.echipamentId = echipamentId;
        }

        // Returneaza numarEchipament catre codul care citeste DTO-ul.
        public int getNumarEchipament() {
            return numarEchipament;
        }

        // Completeaza numarEchipament la citirea sau construirea DTO-ului.
        public void setNumarEchipament(int numarEchipament) {
            this.numarEchipament = numarEchipament;
        }

        // Returneaza id catre codul care citeste DTO-ul.
        public Long getId() {
            return id;
        }

        // Completeaza id la citirea sau construirea DTO-ului.
        public void setId(Long id) {
            this.id = id;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public int getNumar() {
            return numar;
        }

        // Completeaza numar la citirea sau construirea DTO-ului.
        public void setNumar(int numar) {
            this.numar = numar;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea sau construirea DTO-ului.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza unitate catre codul care citeste DTO-ul.
        public String getUnitate() {
            return unitate;
        }

        // Completeaza unitate la citirea sau construirea DTO-ului.
        public void setUnitate(String unitate) {
            this.unitate = unitate;
        }

        // Returneaza pretUnitar catre codul care citeste DTO-ul.
        public BigDecimal getPretUnitar() {
            return pretUnitar;
        }

        // Completeaza pretUnitar la citirea sau construirea DTO-ului.
        public void setPretUnitar(BigDecimal pretUnitar) {
            this.pretUnitar = pretUnitar;
        }

        // Returneaza disponibil catre codul care citeste DTO-ul.
        public BigDecimal getDisponibil() {
            return disponibil;
        }

        // Completeaza disponibil la citirea sau construirea DTO-ului.
        public void setDisponibil(BigDecimal disponibil) {
            this.disponibil = disponibil;
        }

        // Returneaza putereKw catre codul care citeste DTO-ul.
        public BigDecimal getPutereKw() {
            return putereKw;
        }

        // Completeaza putereKw la citirea sau construirea DTO-ului.
        public void setPutereKw(BigDecimal putereKw) {
            this.putereKw = putereKw;
        }
    }
}
