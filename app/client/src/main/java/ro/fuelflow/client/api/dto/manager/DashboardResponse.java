package ro.fuelflow.client.api.dto.manager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ro.fuelflow.client.api.dto.comenzi.ComandaResponse;

// Indicatorii zilnici ai statiei managerului; fiecare lista este limitata la acea statie.
public class DashboardResponse {

    private LocalDate zi;
    private BigDecimal incasari;
    private BigDecimal numerar;
    private BigDecimal card;
    private long bonuri;
    private long vanzari;
    private long comenziDeschise;
    private long alerte;
    private long incidente;
    private List<Produs> produse;
    private List<Activitate> activitate;
    private List<ComandaResponse> comenzi;
    private List<StocResponse> stocuri;

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public DashboardResponse() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public DashboardResponse(
            LocalDate zi,
            BigDecimal incasari,
            BigDecimal numerar,
            BigDecimal card,
            long bonuri,
            long vanzari,
            long comenziDeschise,
            long alerte,
            long incidente,
            List<Produs> produse,
            List<Activitate> activitate,
            List<ComandaResponse> comenzi,
            List<StocResponse> stocuri
    ) {
        this.zi = zi;
        this.incasari = incasari;
        this.numerar = numerar;
        this.card = card;
        this.bonuri = bonuri;
        this.vanzari = vanzari;
        this.comenziDeschise = comenziDeschise;
        this.alerte = alerte;
        this.incidente = incidente;
        this.produse = produse;
        this.activitate = activitate;
        this.comenzi = comenzi;
        this.stocuri = stocuri;
    }

    // Returneaza zi catre codul care citeste DTO-ul.
    public LocalDate getZi() {
        return zi;
    }

    // Completeaza zi la citirea ori construirea datelor.
    public void setZi(LocalDate zi) {
        this.zi = zi;
    }

    // Returneaza incasari catre codul care citeste DTO-ul.
    public BigDecimal getIncasari() {
        return incasari;
    }

    // Completeaza incasari la citirea ori construirea datelor.
    public void setIncasari(BigDecimal incasari) {
        this.incasari = incasari;
    }

    // Returneaza numerar catre codul care citeste DTO-ul.
    public BigDecimal getNumerar() {
        return numerar;
    }

    // Completeaza numerar la citirea ori construirea datelor.
    public void setNumerar(BigDecimal numerar) {
        this.numerar = numerar;
    }

    // Returneaza card catre codul care citeste DTO-ul.
    public BigDecimal getCard() {
        return card;
    }

    // Completeaza card la citirea ori construirea datelor.
    public void setCard(BigDecimal card) {
        this.card = card;
    }

    // Returneaza bonuri catre codul care citeste DTO-ul.
    public long getBonuri() {
        return bonuri;
    }

    // Completeaza bonuri la citirea ori construirea datelor.
    public void setBonuri(long bonuri) {
        this.bonuri = bonuri;
    }

    // Returneaza vanzari catre codul care citeste DTO-ul.
    public long getVanzari() {
        return vanzari;
    }

    // Completeaza vanzari la citirea ori construirea datelor.
    public void setVanzari(long vanzari) {
        this.vanzari = vanzari;
    }

    // Returneaza comenziDeschise catre codul care citeste DTO-ul.
    public long getComenziDeschise() {
        return comenziDeschise;
    }

    // Completeaza comenziDeschise la citirea ori construirea datelor.
    public void setComenziDeschise(long comenziDeschise) {
        this.comenziDeschise = comenziDeschise;
    }

    // Returneaza alerte catre codul care citeste DTO-ul.
    public long getAlerte() {
        return alerte;
    }

    // Completeaza alerte la citirea ori construirea datelor.
    public void setAlerte(long alerte) {
        this.alerte = alerte;
    }

    // Returneaza incidente catre codul care citeste DTO-ul.
    public long getIncidente() {
        return incidente;
    }

    // Completeaza incidente la citirea ori construirea datelor.
    public void setIncidente(long incidente) {
        this.incidente = incidente;
    }

    // Returneaza produse catre codul care citeste DTO-ul.
    public List<Produs> getProduse() {
        return produse;
    }

    // Completeaza produse la citirea ori construirea datelor.
    public void setProduse(List<Produs> produse) {
        this.produse = produse;
    }

    // Returneaza activitate catre codul care citeste DTO-ul.
    public List<Activitate> getActivitate() {
        return activitate;
    }

    // Completeaza activitate la citirea ori construirea datelor.
    public void setActivitate(List<Activitate> activitate) {
        this.activitate = activitate;
    }

    // Returneaza comenzi catre codul care citeste DTO-ul.
    public List<ComandaResponse> getComenzi() {
        return comenzi;
    }

    // Completeaza comenzi la citirea ori construirea datelor.
    public void setComenzi(List<ComandaResponse> comenzi) {
        this.comenzi = comenzi;
    }

    // Returneaza stocuri catre codul care citeste DTO-ul.
    public List<StocResponse> getStocuri() {
        return stocuri;
    }

    // Completeaza stocuri la citirea ori construirea datelor.
    public void setStocuri(List<StocResponse> stocuri) {
        this.stocuri = stocuri;
    }

    // Vanzarile incasate ale zilei, grupate dupa produs si unitate prin Q10.
    public static class Produs {

        private String produs;
        private String unitate;
        private long vanzari;
        private BigDecimal cantitate;
        private BigDecimal valoare;

        // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
        public Produs() {
        }

        // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
        public Produs(
                String produs,
                String unitate,
                long vanzari,
                BigDecimal cantitate,
                BigDecimal valoare
        ) {
            this.produs = produs;
            this.unitate = unitate;
            this.vanzari = vanzari;
            this.cantitate = cantitate;
            this.valoare = valoare;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea ori construirea datelor.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza unitate catre codul care citeste DTO-ul.
        public String getUnitate() {
            return unitate;
        }

        // Completeaza unitate la citirea ori construirea datelor.
        public void setUnitate(String unitate) {
            this.unitate = unitate;
        }

        // Returneaza vanzari catre codul care citeste DTO-ul.
        public long getVanzari() {
            return vanzari;
        }

        // Completeaza vanzari la citirea ori construirea datelor.
        public void setVanzari(long vanzari) {
            this.vanzari = vanzari;
        }

        // Returneaza cantitate catre codul care citeste DTO-ul.
        public BigDecimal getCantitate() {
            return cantitate;
        }

        // Completeaza cantitate la citirea ori construirea datelor.
        public void setCantitate(BigDecimal cantitate) {
            this.cantitate = cantitate;
        }

        // Returneaza valoare catre codul care citeste DTO-ul.
        public BigDecimal getValoare() {
            return valoare;
        }

        // Completeaza valoare la citirea ori construirea datelor.
        public void setValoare(BigDecimal valoare) {
            this.valoare = valoare;
        }
    }

    // Bonurile valide si incasarile unui angajat in ziua selectata, prin Q12.
    public static class Activitate {

        private String angajat;
        private long bonuri;
        private BigDecimal incasari;

        // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
        public Activitate() {
        }

        // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
        public Activitate(
                String angajat,
                long bonuri,
                BigDecimal incasari
        ) {
            this.angajat = angajat;
            this.bonuri = bonuri;
            this.incasari = incasari;
        }

        // Returneaza angajat catre codul care citeste DTO-ul.
        public String getAngajat() {
            return angajat;
        }

        // Completeaza angajat la citirea ori construirea datelor.
        public void setAngajat(String angajat) {
            this.angajat = angajat;
        }

        // Returneaza bonuri catre codul care citeste DTO-ul.
        public long getBonuri() {
            return bonuri;
        }

        // Completeaza bonuri la citirea ori construirea datelor.
        public void setBonuri(long bonuri) {
            this.bonuri = bonuri;
        }

        // Returneaza incasari catre codul care citeste DTO-ul.
        public BigDecimal getIncasari() {
            return incasari;
        }

        // Completeaza incasari la citirea ori construirea datelor.
        public void setIncasari(BigDecimal incasari) {
            this.incasari = incasari;
        }
    }
}
