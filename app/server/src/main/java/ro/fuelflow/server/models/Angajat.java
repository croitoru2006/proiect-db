package ro.fuelflow.server.models;

// Datele contului citite prin DataClassRowMapper; sunt folosite la login si verificarea accesului.
public class Angajat {

    private final Long idAngajat;
    private final Long idStatie;
    private final String functie;
    private final String utilizator;
    private final String parolaHash;
    private final boolean activ;
    private final String nume;
    private final String prenume;
    private final String numeStatie;

    // Spring construieste obiectul din coloanele SQL returnate de AngajatRepository.
    public Angajat(Long idAngajat,
                   Long idStatie,
                   String functie,
                   String utilizator,
                   String parolaHash,
                   boolean activ,
                   String nume,
                   String prenume,
                   String numeStatie) {

        this.idAngajat = idAngajat;
        this.idStatie = idStatie;
        this.functie = functie;
        this.utilizator = utilizator;
        this.parolaHash = parolaHash;
        this.activ = activ;
        this.nume = nume;
        this.prenume = prenume;
        this.numeStatie = numeStatie;
    }

    // Returneaza ID-ul pentru emiterea JWT si verificarea identitatii.
    public Long getIdAngajat() {
        return idAngajat;
    }

    // Returneaza statia folosita de serviciile casierului pentru limitarea accesului.
    public Long getIdStatie() {
        return idStatie;
    }

    // Returneaza rolul contului catre autentificare si controlul accesului.
    public String getFunctie() {
        return functie;
    }

    // Returneaza numele de login pentru JWT si raspunsul catre client.
    public String getUtilizator() {
        return utilizator;
    }

    // Returneaza hash-ul numai catre verificarea BCrypt din AuthService.
    public String getParolaHash() {
        return parolaHash;
    }

    // Returneaza daca acest cont poate fi folosit la autentificare.
    public boolean isActiv() {
        return activ;
    }

    // Returneaza numele de familie catre mapperul raspunsului de login.
    public String getNume() {
        return nume;
    }

    // Returneaza prenumele pentru identitatea afisata in antetul clientului.
    public String getPrenume() {
        return prenume;
    }

    // Returneaza denumirea statiei citita din STATIE, fara a schimba regulile de acces.
    public String getNumeStatie() {
        return numeStatie;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(functie);
    }

    public boolean canManage() {
        return isAdmin() || "MANAGER".equals(functie);
    }

    // StatieAccess aplica acest context dupa verificarea administratorului si a statiei.
    public Angajat withStation(Long stationId, String stationName) {
        return new Angajat(idAngajat, stationId, functie, utilizator, parolaHash,
                activ, nume, prenume, stationName);
    }
}
