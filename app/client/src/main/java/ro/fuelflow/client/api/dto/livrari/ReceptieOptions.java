package ro.fuelflow.client.api.dto.livrari;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Comenzile ramase de primit si rezervoarele disponibile pentru formularul de receptie.
public class ReceptieOptions {

    private List<ComandaLinie> comenzi;
    private List<Rezervor> rezervoare;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public ReceptieOptions() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public ReceptieOptions(
            List<ComandaLinie> comenzi,
            List<Rezervor> rezervoare
    ) {

        this.comenzi = comenzi;
        this.rezervoare = rezervoare;
    }

    // Returneaza comenzi catre codul care citeste DTO-ul.
    public List<ComandaLinie> getComenzi() {
        return comenzi;
    }

    // Completeaza comenzi la citirea sau construirea DTO-ului.
    public void setComenzi(List<ComandaLinie> comenzi) {
        this.comenzi = comenzi;
    }

    // Returneaza rezervoare catre codul care citeste DTO-ul.
    public List<Rezervor> getRezervoare() {
        return rezervoare;
    }

    // Completeaza rezervoare la citirea sau construirea DTO-ului.
    public void setRezervoare(List<Rezervor> rezervoare) {
        this.rezervoare = rezervoare;
    }

    // Cantitatea ramasa dintr-o linie de comanda, citita prin Q07/V04.
    public static class ComandaLinie {

        private Long comandaId;
        private Long linieId;
        private Long carburantId;
        private String furnizor;
        private String produs;
        private LocalDate data;
        private BigDecimal ramas;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public ComandaLinie() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public ComandaLinie(
                Long comandaId,
                Long linieId,
                Long carburantId,
                String furnizor,
                String produs,
                LocalDate data,
                BigDecimal ramas
        ) {

            this.comandaId = comandaId;
            this.linieId = linieId;
            this.carburantId = carburantId;
            this.furnizor = furnizor;
            this.produs = produs;
            this.data = data;
            this.ramas = ramas;
        }

        // Returneaza comandaId catre codul care citeste DTO-ul.
        public Long getComandaId() {
            return comandaId;
        }

        // Completeaza comandaId la citirea sau construirea DTO-ului.
        public void setComandaId(Long comandaId) {
            this.comandaId = comandaId;
        }

        // Returneaza linieId catre codul care citeste DTO-ul.
        public Long getLinieId() {
            return linieId;
        }

        // Completeaza linieId la citirea sau construirea DTO-ului.
        public void setLinieId(Long linieId) {
            this.linieId = linieId;
        }

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea sau construirea DTO-ului.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza furnizor catre codul care citeste DTO-ul.
        public String getFurnizor() {
            return furnizor;
        }

        // Completeaza furnizor la citirea sau construirea DTO-ului.
        public void setFurnizor(String furnizor) {
            this.furnizor = furnizor;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea sau construirea DTO-ului.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza data catre codul care citeste DTO-ul.
        public LocalDate getData() {
            return data;
        }

        // Completeaza data la citirea sau construirea DTO-ului.
        public void setData(LocalDate data) {
            this.data = data;
        }

        // Returneaza ramas catre codul care citeste DTO-ul.
        public BigDecimal getRamas() {
            return ramas;
        }

        // Completeaza ramas la citirea sau construirea DTO-ului.
        public void setRamas(BigDecimal ramas) {
            this.ramas = ramas;
        }
    }

    // Un rezervor compatibil cu o descarcare; spatiul liber este calculat in SQL.
    public static class Rezervor {

        private Long id;
        private int numar;
        private Long carburantId;
        private String produs;
        private BigDecimal liber;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public Rezervor() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public Rezervor(
                Long id,
                int numar,
                Long carburantId,
                String produs,
                BigDecimal liber
        ) {

            this.id = id;
            this.numar = numar;
            this.carburantId = carburantId;
            this.produs = produs;
            this.liber = liber;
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

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea sau construirea DTO-ului.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza produs catre codul care citeste DTO-ul.
        public String getProdus() {
            return produs;
        }

        // Completeaza produs la citirea sau construirea DTO-ului.
        public void setProdus(String produs) {
            this.produs = produs;
        }

        // Returneaza liber catre codul care citeste DTO-ul.
        public BigDecimal getLiber() {
            return liber;
        }

        // Completeaza liber la citirea sau construirea DTO-ului.
        public void setLiber(BigDecimal liber) {
            this.liber = liber;
        }
    }
}
