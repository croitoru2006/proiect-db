package ro.fuelflow.client.api.dto.comenzi;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Comanda statiei, progresul receptiilor si liniile necesare consultarii.
public class ComandaResponse {

    private Long id;
    private Long furnizorId;
    private String furnizor;
    private String angajat;
    private LocalDate data;
    private String stare;
    private BigDecimal comandat;
    private BigDecimal livrat;
    private BigDecimal ramas;
    private boolean modificabila;
    private List<Linie> linii = List.of();

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public ComandaResponse() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public ComandaResponse(
            Long id,
            Long furnizorId,
            String furnizor,
            String angajat,
            LocalDate data,
            String stare,
            BigDecimal comandat,
            BigDecimal livrat,
            BigDecimal ramas,
            boolean modificabila,
            List<Linie> linii
    ) {
        this.id = id;
        this.furnizorId = furnizorId;
        this.furnizor = furnizor;
        this.angajat = angajat;
        this.data = data;
        this.stare = stare;
        this.comandat = comandat;
        this.livrat = livrat;
        this.ramas = ramas;
        this.modificabila = modificabila;
        this.linii = linii;
    }

    // Returneaza id catre codul care citeste DTO-ul.
    public Long getId() {
        return id;
    }

    // Completeaza id la citirea ori construirea datelor.
    public void setId(Long id) {
        this.id = id;
    }

    // Returneaza furnizorId catre codul care citeste DTO-ul.
    public Long getFurnizorId() {
        return furnizorId;
    }

    // Completeaza furnizorId la citirea ori construirea datelor.
    public void setFurnizorId(Long furnizorId) {
        this.furnizorId = furnizorId;
    }

    // Returneaza furnizor catre codul care citeste DTO-ul.
    public String getFurnizor() {
        return furnizor;
    }

    // Completeaza furnizor la citirea ori construirea datelor.
    public void setFurnizor(String furnizor) {
        this.furnizor = furnizor;
    }

    // Returneaza angajat catre codul care citeste DTO-ul.
    public String getAngajat() {
        return angajat;
    }

    // Completeaza angajat la citirea ori construirea datelor.
    public void setAngajat(String angajat) {
        this.angajat = angajat;
    }

    // Returneaza data catre codul care citeste DTO-ul.
    public LocalDate getData() {
        return data;
    }

    // Completeaza data la citirea ori construirea datelor.
    public void setData(LocalDate data) {
        this.data = data;
    }

    // Returneaza stare catre codul care citeste DTO-ul.
    public String getStare() {
        return stare;
    }

    // Completeaza stare la citirea ori construirea datelor.
    public void setStare(String stare) {
        this.stare = stare;
    }

    // Returneaza comandat catre codul care citeste DTO-ul.
    public BigDecimal getComandat() {
        return comandat;
    }

    // Completeaza comandat la citirea ori construirea datelor.
    public void setComandat(BigDecimal comandat) {
        this.comandat = comandat;
    }

    // Returneaza livrat catre codul care citeste DTO-ul.
    public BigDecimal getLivrat() {
        return livrat;
    }

    // Completeaza livrat la citirea ori construirea datelor.
    public void setLivrat(BigDecimal livrat) {
        this.livrat = livrat;
    }

    // Returneaza ramas catre codul care citeste DTO-ul.
    public BigDecimal getRamas() {
        return ramas;
    }

    // Completeaza ramas la citirea ori construirea datelor.
    public void setRamas(BigDecimal ramas) {
        this.ramas = ramas;
    }

    // Returneaza modificabila catre codul care citeste DTO-ul.
    public boolean isModificabila() {
        return modificabila;
    }

    // Completeaza modificabila la citirea ori construirea datelor.
    public void setModificabila(boolean modificabila) {
        this.modificabila = modificabila;
    }

    // Returneaza linii catre codul care citeste DTO-ul.
    public List<Linie> getLinii() {
        return linii;
    }

    // Completeaza linii la citirea ori construirea datelor.
    public void setLinii(List<Linie> linii) {
        this.linii = linii;
    }

    // Linia din V04/Q07; cantitatile livrate sunt calculate din receptiile existente.
    public static class Linie {

        private Long comandaId;
        private Long carburantId;
        private String produs;
        private BigDecimal comandat;
        private BigDecimal livrat;
        private BigDecimal ramas;

        // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
        public Linie() {
        }

        // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
        public Linie(
                Long comandaId,
                Long carburantId,
                String produs,
                BigDecimal comandat,
                BigDecimal livrat,
                BigDecimal ramas
        ) {
            this.comandaId = comandaId;
            this.carburantId = carburantId;
            this.produs = produs;
            this.comandat = comandat;
            this.livrat = livrat;
            this.ramas = ramas;
        }

        // Returneaza comandaId catre codul care citeste DTO-ul.
        public Long getComandaId() {
            return comandaId;
        }

        // Completeaza comandaId la citirea ori construirea datelor.
        public void setComandaId(Long comandaId) {
            this.comandaId = comandaId;
        }

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea ori construirea datelor.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea ori construirea datelor.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza comandat catre codul care citeste DTO-ul.
        public BigDecimal getComandat() {
            return comandat;
        }

        // Completeaza comandat la citirea ori construirea datelor.
        public void setComandat(BigDecimal comandat) {
            this.comandat = comandat;
        }

        // Returneaza livrat catre codul care citeste DTO-ul.
        public BigDecimal getLivrat() {
            return livrat;
        }

        // Completeaza livrat la citirea ori construirea datelor.
        public void setLivrat(BigDecimal livrat) {
            this.livrat = livrat;
        }

        // Returneaza ramas catre codul care citeste DTO-ul.
        public BigDecimal getRamas() {
            return ramas;
        }

        // Completeaza ramas la citirea ori construirea datelor.
        public void setRamas(BigDecimal ramas) {
            this.ramas = ramas;
        }
    }
}
