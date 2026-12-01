package ro.fuelflow.client.api.dto.bonuri;

import java.math.BigDecimal;
import java.util.List;

// Selectia si plata trimise de dialogul de incasare; Spring valideaza campurile.
public class BonRequest {

    private List<VanzareId> vanzari;
    private BigDecimal numerar;
    private BigDecimal card;

    // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
    public BonRequest() {
    }

    // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
    public BonRequest(
            List<VanzareId> vanzari,
            BigDecimal numerar,
            BigDecimal card
    ) {

        this.vanzari = vanzari;
        this.numerar = numerar;
        this.card = card;
    }

    // Returneaza vanzari catre codul care citeste DTO-ul.
    public List<VanzareId> getVanzari() {
        return vanzari;
    }

    // Completeaza vanzari la citirea sau construirea DTO-ului.
    public void setVanzari(List<VanzareId> vanzari) {
        this.vanzari = vanzari;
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

    // Identifica separat o alimentare sau o incarcare, deoarece ID-urile se pot repeta intre tabele.
    public static class VanzareId {

        private String tip;
        private Long id;

        // Jackson creeaza obiectul la citirea JSON-ului; mapperul Spring poate completa proprietatile.
        public VanzareId() {
        }

        // Completeaza datele pentru repository, serviciu sau formularul care construieste DTO-ul.
        public VanzareId(
                String tip,
                Long id
        ) {

            this.tip = tip;
            this.id = id;
        }

        // Returneaza tip catre codul care citeste DTO-ul.
        public String getTip() {
            return tip;
        }

        // Completeaza tip la citirea sau construirea DTO-ului.
        public void setTip(String tip) {
            this.tip = tip;
        }

        // Returneaza id catre codul care citeste DTO-ul.
        public Long getId() {
            return id;
        }

        // Completeaza id la citirea sau construirea DTO-ului.
        public void setId(Long id) {
            this.id = id;
        }
    }
}
