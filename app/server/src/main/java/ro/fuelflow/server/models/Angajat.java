package ro.fuelflow.server.models;

public class Angajat {

    private final Long idAngajat;
    private final Long idStatie;
    private final String functie;
    private final String utilizator;
    private final String parolaHash;
    private final boolean activ;

    public Angajat(Long idAngajat,
                   Long idStatie,
                   String functie,
                   String utilizator,
                   String parolaHash,
                   boolean activ) {

        this.idAngajat = idAngajat;
        this.idStatie = idStatie;
        this.functie = functie;
        this.utilizator = utilizator;
        this.parolaHash = parolaHash;
        this.activ = activ;
    }

    public Long getIdAngajat() {
        return idAngajat;
    }

    public Long getIdStatie() {
        return idStatie;
    }

    public String getFunctie() {
        return functie;
    }

    public String getUtilizator() {
        return utilizator;
    }

    public String getParolaHash() {
        return parolaHash;
    }

    public boolean isActiv() {
        return activ;
    }
}