package ro.fuelflow.client.api.dto.vanzari;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

// Datele unei vanzari din V01/Q04, trimise catre lista casierului.
public class VanzareResponse {

    private String tip;
    private Long idVanzare;
    private int numarEchipament;
    private Integer numarDuza;
    private String produs;
    private BigDecimal cantitate;
    private String unitate;
    private BigDecimal pretUnitar;
    private BigDecimal valoare;
    private LocalDateTime dataOra;
    private String stare;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public VanzareResponse() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public VanzareResponse(
            String tip,
            Long idVanzare,
            int numarEchipament,
            Integer numarDuza,
            String produs,
            BigDecimal cantitate,
            String unitate,
            BigDecimal pretUnitar,
            BigDecimal valoare,
            LocalDateTime dataOra,
            String stare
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
        this.dataOra = dataOra;
        this.stare = stare;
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

    // Compara continutul pentru a pastra cardurile existente cand polling-ul nu aduce modificari.
    @Override
    public boolean equals(Object value) {
        if (this == value) {
            return true;
        }
        if (!(value instanceof VanzareResponse other)) {
            return false;
        }
        return Objects.equals(tip, other.tip)
                && Objects.equals(idVanzare, other.idVanzare)
                && numarEchipament == other.numarEchipament
                && Objects.equals(numarDuza, other.numarDuza)
                && Objects.equals(produs, other.produs)
                && Objects.equals(cantitate, other.cantitate)
                && Objects.equals(unitate, other.unitate)
                && Objects.equals(pretUnitar, other.pretUnitar)
                && Objects.equals(valoare, other.valoare)
                && Objects.equals(dataOra, other.dataOra)
                && Objects.equals(stare, other.stare);
    }

    // Returneaza un hash compatibil cu comparatia folosita la actualizare.
    @Override
    public int hashCode() {
        return Objects.hash(tip, idVanzare, numarEchipament, numarDuza, produs, cantitate, unitate, pretUnitar, valoare, dataOra, stare);
    }
}
