package ro.fuelflow.server.dto.livrari;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Receptia unei comenzi existente; casierul nu poate crea sau modifica acea comanda.
public class LivrareRequest {

    @NotNull
    @Positive
    private Long comandaId;
    @NotNull
    @PastOrPresent
    private LocalDate data;
    @NotBlank
    @Size(max = 50)
    private String aviz;
    @NotBlank
    @Size(max = 50)
    private String factura;
    @NotEmpty
    @Size(max = 100)
    private List<@NotNull @Valid Linie> linii;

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

        @NotNull
        @Positive
        private Long linieComandaId;
        @NotNull
        @Positive
        private Long rezervorId;
        @NotNull
        @Positive
        @Digits(integer = 9, fraction = 3)
        private BigDecimal cantitate;
        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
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
