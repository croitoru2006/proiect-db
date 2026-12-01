package ro.fuelflow.client.api.dto.livrari;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Receptia unei comenzi existente; casierul nu poate crea sau modifica acea comanda.
public class LivrareRequest {

    private Long comandaId;
    private LocalDate data;
    private String aviz;
    private String factura;
    private List<Linie> linii;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public LivrareRequest() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public LivrareRequest(
            Long comandaId,
            LocalDate data,
            String aviz,
            String factura,
            List<Linie> linii
    ) {

        this.comandaId = comandaId;
        this.data = data;
        this.aviz = aviz;
        this.factura = factura;
        this.linii = linii;
    }

    // Returneaza comandaId catre codul care citeste DTO-ul.
    public Long getComandaId() {
        return comandaId;
    }

    // Completeaza comandaId la citirea sau construirea DTO-ului.
    public void setComandaId(Long comandaId) {
        this.comandaId = comandaId;
    }

    // Returneaza data catre codul care citeste DTO-ul.
    public LocalDate getData() {
        return data;
    }

    // Completeaza data la citirea sau construirea DTO-ului.
    public void setData(LocalDate data) {
        this.data = data;
    }

    // Returneaza aviz catre codul care citeste DTO-ul.
    public String getAviz() {
        return aviz;
    }

    // Completeaza aviz la citirea sau construirea DTO-ului.
    public void setAviz(String aviz) {
        this.aviz = aviz;
    }

    // Returneaza factura catre codul care citeste DTO-ul.
    public String getFactura() {
        return factura;
    }

    // Completeaza factura la citirea sau construirea DTO-ului.
    public void setFactura(String factura) {
        this.factura = factura;
    }

    // Returneaza linii catre codul care citeste DTO-ul.
    public List<Linie> getLinii() {
        return linii;
    }

    // Completeaza linii la citirea sau construirea DTO-ului.
    public void setLinii(List<Linie> linii) {
        this.linii = linii;
    }

    // Leaga cantitatea primita de linia comenzii si rezervorul ales.
    public static class Linie {

        private Long linieComandaId;
        private Long rezervorId;
        private BigDecimal cantitate;
        private BigDecimal pretAchizitie;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public Linie() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public Linie(
                Long linieComandaId,
                Long rezervorId,
                BigDecimal cantitate,
                BigDecimal pretAchizitie
        ) {

            this.linieComandaId = linieComandaId;
            this.rezervorId = rezervorId;
            this.cantitate = cantitate;
            this.pretAchizitie = pretAchizitie;
        }

        // Returneaza linieComandaId catre codul care citeste DTO-ul.
        public Long getLinieComandaId() {
            return linieComandaId;
        }

        // Completeaza linieComandaId la citirea sau construirea DTO-ului.
        public void setLinieComandaId(Long linieComandaId) {
            this.linieComandaId = linieComandaId;
        }

        // Returneaza rezervorId catre codul care citeste DTO-ul.
        public Long getRezervorId() {
            return rezervorId;
        }

        // Completeaza rezervorId la citirea sau construirea DTO-ului.
        public void setRezervorId(Long rezervorId) {
            this.rezervorId = rezervorId;
        }

        // Returneaza cantitate catre codul care citeste DTO-ul.
        public BigDecimal getCantitate() {
            return cantitate;
        }

        // Completeaza cantitate la citirea sau construirea DTO-ului.
        public void setCantitate(BigDecimal cantitate) {
            this.cantitate = cantitate;
        }

        // Returneaza pretAchizitie catre codul care citeste DTO-ul.
        public BigDecimal getPretAchizitie() {
            return pretAchizitie;
        }

        // Completeaza pretAchizitie la citirea sau construirea DTO-ului.
        public void setPretAchizitie(BigDecimal pretAchizitie) {
            this.pretAchizitie = pretAchizitie;
        }
    }
}
