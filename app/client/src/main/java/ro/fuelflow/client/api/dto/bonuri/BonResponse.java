package ro.fuelflow.client.api.dto.bonuri;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Antetul, platile si liniile necesare afisarii unui bon digital.
public class BonResponse {

    private Long id;
    private int numar;
    private LocalDateTime dataOra;
    private String stare;
    private String statie;
    private String cui;
    private String adresa;
    private String casier;
    private BigDecimal total;
    private BigDecimal numerar;
    private BigDecimal card;
    private List<Linie> linii;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public BonResponse() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public BonResponse(
            Long id,
            int numar,
            LocalDateTime dataOra,
            String stare,
            String statie,
            String cui,
            String adresa,
            String casier,
            BigDecimal total,
            BigDecimal numerar,
            BigDecimal card,
            List<Linie> linii
    ) {

        this.id = id;
        this.numar = numar;
        this.dataOra = dataOra;
        this.stare = stare;
        this.statie = statie;
        this.cui = cui;
        this.adresa = adresa;
        this.casier = casier;
        this.total = total;
        this.numerar = numerar;
        this.card = card;
        this.linii = linii;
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

    // Returneaza statie catre codul care citeste DTO-ul.
    public String getStatie() {
        return statie;
    }

    // Completeaza statie la citirea sau construirea DTO-ului.
    public void setStatie(String statie) {
        this.statie = statie;
    }

    // Returneaza cui catre codul care citeste DTO-ul.
    public String getCui() {
        return cui;
    }

    // Completeaza cui la citirea sau construirea DTO-ului.
    public void setCui(String cui) {
        this.cui = cui;
    }

    // Returneaza adresa catre codul care citeste DTO-ul.
    public String getAdresa() {
        return adresa;
    }

    // Completeaza adresa la citirea sau construirea DTO-ului.
    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    // Returneaza casier catre codul care citeste DTO-ul.
    public String getCasier() {
        return casier;
    }

    // Completeaza casier la citirea sau construirea DTO-ului.
    public void setCasier(String casier) {
        this.casier = casier;
    }

    // Returneaza total catre codul care citeste DTO-ul.
    public BigDecimal getTotal() {
        return total;
    }

    // Completeaza total la citirea sau construirea DTO-ului.
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    // Returneaza numerar catre codul care citeste DTO-ul.
    public BigDecimal getNumerar() {
        return numerar;
    }

    // Completeaza numerar la citirea sau construirea DTO-ului.
    public void setNumerar(BigDecimal numerar) {
        this.numerar = numerar;
    }

    // Returneaza card catre codul care citeste DTO-ul.
    public BigDecimal getCard() {
        return card;
    }

    // Completeaza card la citirea sau construirea DTO-ului.
    public void setCard(BigDecimal card) {
        this.card = card;
    }

    // Returneaza linii catre codul care citeste DTO-ul.
    public List<Linie> getLinii() {
        return linii;
    }

    // Completeaza linii la citirea sau construirea DTO-ului.
    public void setLinii(List<Linie> linii) {
        this.linii = linii;
    }

    // O linie de carburant sau EV din bon, cu baza si TVA calculate prin V02.
    public static class Linie {

        private String tip;
        private Long idVanzare;
        private int numarEchipament;
        private Integer numarDuza;
        private String produs;
        private BigDecimal cantitate;
        private String unitate;
        private BigDecimal pretUnitar;
        private BigDecimal valoare;
        private BigDecimal baza;
        private BigDecimal tva;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public Linie() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public Linie(
                String tip,
                Long idVanzare,
                int numarEchipament,
                Integer numarDuza,
                String produs,
                BigDecimal cantitate,
                String unitate,
                BigDecimal pretUnitar,
                BigDecimal valoare,
                BigDecimal baza,
                BigDecimal tva
        ) {

            this.tip = tip;
            this.idVanzare = idVanzare;
            this.numarEchipament = numarEchipament;
            this.numarDuza = numarDuza;
            this.produs = produs;
            this.cantitate = cantitate;
            this.unitate = unitate;
            this.pretUnitar = pretUnitar;
            this.valoare = valoare;
            this.baza = baza;
            this.tva = tva;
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

        // Returneaza numarEchipament catre codul care citeste DTO-ul.
        public int getNumarEchipament() {
            return numarEchipament;
        }

        // Completeaza numarEchipament la citirea sau construirea DTO-ului.
        public void setNumarEchipament(int numarEchipament) {
            this.numarEchipament = numarEchipament;
        }

        // Returneaza numarDuza catre codul care citeste DTO-ul.
        public Integer getNumarDuza() {
            return numarDuza;
        }

        // Completeaza numarDuza la citirea sau construirea DTO-ului.
        public void setNumarDuza(Integer numarDuza) {
            this.numarDuza = numarDuza;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea sau construirea DTO-ului.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza cantitate catre codul care citeste DTO-ul.
        public BigDecimal getCantitate() {
            return cantitate;
        }

        // Completeaza cantitate la citirea sau construirea DTO-ului.
        public void setCantitate(BigDecimal cantitate) {
            this.cantitate = cantitate;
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

        // Returneaza valoare catre codul care citeste DTO-ul.
        public BigDecimal getValoare() {
            return valoare;
        }

        // Completeaza valoare la citirea sau construirea DTO-ului.
        public void setValoare(BigDecimal valoare) {
            this.valoare = valoare;
        }

        // Returneaza baza catre codul care citeste DTO-ul.
        public BigDecimal getBaza() {
            return baza;
        }

        // Completeaza baza la citirea sau construirea DTO-ului.
        public void setBaza(BigDecimal baza) {
            this.baza = baza;
        }

        // Returneaza tva catre codul care citeste DTO-ul.
        public BigDecimal getTva() {
            return tva;
        }

        // Completeaza tva la citirea sau construirea DTO-ului.
        public void setTva(BigDecimal tva) {
            this.tva = tva;
        }
    }
}
