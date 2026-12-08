package ro.fuelflow.client.api.dto.admin;


// Rezultatul unei interogari pentru tabele consultabile; cheile SQL nu sunt comenzi de editare.
public class TabelResponse {

    private String[] chei;
    private String[] coloane;
    private String[] tipuri;
    private String[][] randuri;

    // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
    public TabelResponse() {
    }

    // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
    public TabelResponse(
            String[] chei,
            String[] coloane,
            String[] tipuri,
            String[][] randuri
    ) {
        this.chei = chei;
        this.coloane = coloane;
        this.tipuri = tipuri;
        this.randuri = randuri;
    }

    // Returneaza chei catre codul care citeste DTO-ul.
    public String[] getChei() {
        return chei;
    }

    // Completeaza chei la citirea ori construirea datelor.
    public void setChei(String[] chei) {
        this.chei = chei;
    }

    // Returneaza coloane catre codul care citeste DTO-ul.
    public String[] getColoane() {
        return coloane;
    }

    // Completeaza coloane la citirea ori construirea datelor.
    public void setColoane(String[] coloane) {
        this.coloane = coloane;
    }

    // Returneaza tipuri catre codul care citeste DTO-ul.
    public String[] getTipuri() {
        return tipuri;
    }

    // Completeaza tipuri la citirea ori construirea datelor.
    public void setTipuri(String[] tipuri) {
        this.tipuri = tipuri;
    }

    // Returneaza randuri catre codul care citeste DTO-ul.
    public String[][] getRanduri() {
        return randuri;
    }

    // Completeaza randuri la citirea ori construirea datelor.
    public void setRanduri(String[][] randuri) {
        this.randuri = randuri;
    }
}
