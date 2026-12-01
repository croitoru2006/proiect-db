package ro.fuelflow.client.api.dto.livrari;

import java.math.BigDecimal;
import java.time.LocalDate;

// Rezumatul unei receptii, afisat in istoricul livrarilor statiei.
public class LivrareResponse {

    private Long id;
    private Long comandaId;
    private LocalDate data;
    private String furnizor;
    private String aviz;
    private String factura;
    private BigDecimal cantitate;
    private BigDecimal valoare;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public LivrareResponse() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public LivrareResponse(
            Long id,
            Long comandaId,
            LocalDate data,
            String furnizor,
            String aviz,
            String factura,
            BigDecimal cantitate,
            BigDecimal valoare
    ) {

        this.id = id;
        this.comandaId = comandaId;
        this.data = data;
        this.furnizor = furnizor;
        this.aviz = aviz;
        this.factura = factura;
        this.cantitate = cantitate;
        this.valoare = valoare;
    }

    // Returneaza id catre codul care citeste DTO-ul.
    public Long getId() {
        return id;
    }

    // Completeaza id la citirea sau construirea DTO-ului.
    public void setId(Long id) {
        this.id = id;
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

    // Returneaza furnizor catre codul care citeste DTO-ul.
    public String getFurnizor() {
        return furnizor;
    }

    // Completeaza furnizor la citirea sau construirea DTO-ului.
    public void setFurnizor(String furnizor) {
        this.furnizor = furnizor;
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

    // Returneaza cantitate catre codul care citeste DTO-ul.
    public BigDecimal getCantitate() {
        return cantitate;
    }

    // Completeaza cantitate la citirea sau construirea DTO-ului.
    public void setCantitate(BigDecimal cantitate) {
        this.cantitate = cantitate;
    }

    // Returneaza valoare catre codul care citeste DTO-ul.
    public BigDecimal getValoare() {
        return valoare;
    }

    // Completeaza valoare la citirea sau construirea DTO-ului.
    public void setValoare(BigDecimal valoare) {
        this.valoare = valoare;
    }
}
