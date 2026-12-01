package ro.fuelflow.server.models;

import java.math.BigDecimal;

// Datele minime verificate sub blocare, inainte de incasare sau raportarea unui incident.
public class VanzareSelectata {

    private final BigDecimal valoare;
    private final Long idBon;
    private final boolean finalizata;
    private final String stareIncident;

    // DataClassRowMapper apeleaza constructorul folosind aliasurile SQL din VanzariRepository.
    public VanzareSelectata(BigDecimal valoare, Long idBon, boolean finalizata, String stareIncident) {
        this.valoare = valoare;
        this.idBon = idBon;
        this.finalizata = finalizata;
        this.stareIncident = stareIncident;
    }

    // Returneaza valoarea inghetata pentru calculul totalului de catre serviciu.
    public BigDecimal getValoare() {
        return valoare;
    }

    // Returneaza legatura curenta cu un bon pentru verificarea disponibilitatii.
    public Long getIdBon() {
        return idBon;
    }

    // Indica serviciului daca o incarcare poate fi incasata.
    public boolean isFinalizata() {
        return finalizata;
    }

    // Returneaza starea incidentului existent, fara sa o modifice.
    public String getStareIncident() {
        return stareIncident;
    }
}
