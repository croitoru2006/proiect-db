package ro.fuelflow.server.dto.admin;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// DTO-uri de scriere grupate pe administrare; nu contin SQL sau comportament de framework.
public class AdminRequest {
    // Containerul nu este instantiat; endpoint-urile primesc clasele de date din interior.
    private AdminRequest() {
    }

    // Datele unei statii; dezactivarea este logica, fara stergerea istoricului.
    public static class Statie {

        @NotBlank
        @Size(max = 100)
        private String denumire;

        @NotBlank
        @Size(max = 100)
        private String localitate;

        @NotBlank
        @Size(max = 50)
        private String judet;

        @NotBlank
        @Size(max = 100)
        private String strada;

        @NotBlank
        @Size(max = 20)
        private String numar;

        @Size(max = 20)
        private String telefon;

        @NotBlank
        @Size(max = 20)
        private String cui;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Statie() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Statie(
                String denumire,
                String localitate,
                String judet,
                String strada,
                String numar,
                String telefon,
                String cui,
                boolean activ
        ) {
            this.denumire = denumire;
            this.localitate = localitate;
            this.judet = judet;
            this.strada = strada;
            this.numar = numar;
            this.telefon = telefon;
            this.cui = cui;
            this.activ = activ;
        }

        // Returneaza denumire catre codul care citeste DTO-ul.
        public String getDenumire() {
            return denumire;
        }

        // Completeaza denumire la citirea ori construirea datelor.
        public void setDenumire(String denumire) {
            this.denumire = denumire;
        }

        // Returneaza localitate catre codul care citeste DTO-ul.
        public String getLocalitate() {
            return localitate;
        }

        // Completeaza localitate la citirea ori construirea datelor.
        public void setLocalitate(String localitate) {
            this.localitate = localitate;
        }

        // Returneaza judet catre codul care citeste DTO-ul.
        public String getJudet() {
            return judet;
        }

        // Completeaza judet la citirea ori construirea datelor.
        public void setJudet(String judet) {
            this.judet = judet;
        }

        // Returneaza strada catre codul care citeste DTO-ul.
        public String getStrada() {
            return strada;
        }

        // Completeaza strada la citirea ori construirea datelor.
        public void setStrada(String strada) {
            this.strada = strada;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public String getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(String numar) {
            this.numar = numar;
        }

        // Returneaza telefon catre codul care citeste DTO-ul.
        public String getTelefon() {
            return telefon;
        }

        // Completeaza telefon la citirea ori construirea datelor.
        public void setTelefon(String telefon) {
            this.telefon = telefon;
        }

        // Returneaza cui catre codul care citeste DTO-ul.
        public String getCui() {
            return cui;
        }

        // Completeaza cui la citirea ori construirea datelor.
        public void setCui(String cui) {
            this.cui = cui;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Cont si date personale; parola lipsa la editare pastreaza hash-ul existent.
    public static class Angajat {

        private Long statieId;
        @NotBlank
        @Pattern(regexp = "casier|manager|admin")
        private String functie;

        @NotBlank
        @Size(max = 50)
        private String nume;

        @NotBlank
        @Size(max = 50)
        private String prenume;

        @NotBlank
        @Pattern(regexp = "[0-9]{13}")
        private String cnp;

        @Size(max = 20)
        private String telefon;

        @Email
        @Size(max = 100)
        private String email;

        @NotNull
        @PastOrPresent
        private LocalDate dataAngajare;

        @NotBlank
        @Size(max = 50)
        private String utilizator;

        private String parola;
        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Angajat() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Angajat(
                Long statieId,
                String functie,
                String nume,
                String prenume,
                String cnp,
                String telefon,
                String email,
                LocalDate dataAngajare,
                String utilizator,
                String parola,
                boolean activ
        ) {
            this.statieId = statieId;
            this.functie = functie;
            this.nume = nume;
            this.prenume = prenume;
            this.cnp = cnp;
            this.telefon = telefon;
            this.email = email;
            this.dataAngajare = dataAngajare;
            this.utilizator = utilizator;
            this.parola = parola;
            this.activ = activ;
        }

        // Returneaza statieId catre codul care citeste DTO-ul.
        public Long getStatieId() {
            return statieId;
        }

        // Completeaza statieId la citirea ori construirea datelor.
        public void setStatieId(Long statieId) {
            this.statieId = statieId;
        }

        // Returneaza functie catre codul care citeste DTO-ul.
        public String getFunctie() {
            return functie;
        }

        // Completeaza functie la citirea ori construirea datelor.
        public void setFunctie(String functie) {
            this.functie = functie;
        }

        // Returneaza nume catre codul care citeste DTO-ul.
        public String getNume() {
            return nume;
        }

        // Completeaza nume la citirea ori construirea datelor.
        public void setNume(String nume) {
            this.nume = nume;
        }

        // Returneaza prenume catre codul care citeste DTO-ul.
        public String getPrenume() {
            return prenume;
        }

        // Completeaza prenume la citirea ori construirea datelor.
        public void setPrenume(String prenume) {
            this.prenume = prenume;
        }

        // Returneaza cnp catre codul care citeste DTO-ul.
        public String getCnp() {
            return cnp;
        }

        // Completeaza cnp la citirea ori construirea datelor.
        public void setCnp(String cnp) {
            this.cnp = cnp;
        }

        // Returneaza telefon catre codul care citeste DTO-ul.
        public String getTelefon() {
            return telefon;
        }

        // Completeaza telefon la citirea ori construirea datelor.
        public void setTelefon(String telefon) {
            this.telefon = telefon;
        }

        // Returneaza email catre codul care citeste DTO-ul.
        public String getEmail() {
            return email;
        }

        // Completeaza email la citirea ori construirea datelor.
        public void setEmail(String email) {
            this.email = email;
        }

        // Returneaza dataAngajare catre codul care citeste DTO-ul.
        public LocalDate getDataAngajare() {
            return dataAngajare;
        }

        // Completeaza dataAngajare la citirea ori construirea datelor.
        public void setDataAngajare(LocalDate dataAngajare) {
            this.dataAngajare = dataAngajare;
        }

        // Returneaza utilizator catre codul care citeste DTO-ul.
        public String getUtilizator() {
            return utilizator;
        }

        // Completeaza utilizator la citirea ori construirea datelor.
        public void setUtilizator(String utilizator) {
            this.utilizator = utilizator;
        }

        // Returneaza parola catre codul care citeste DTO-ul.
        public String getParola() {
            return parola;
        }

        // Completeaza parola la citirea ori construirea datelor.
        public void setParola(String parola) {
            this.parola = parola;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Furnizorul comun retelei; istoricul comenzilor ramane legat de acelasi ID.
    public static class Furnizor {

        @NotBlank
        @Size(max = 100)
        private String denumire;

        @NotBlank
        @Size(max = 20)
        private String cui;

        @Size(max = 20)
        private String telefon;

        @Email
        @Size(max = 100)
        private String email;

        @NotBlank
        @Size(max = 100)
        private String localitate;

        @NotBlank
        @Size(max = 50)
        private String judet;

        @Size(max = 100)
        private String strada;

        @Size(max = 20)
        private String numar;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Furnizor() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Furnizor(
                String denumire,
                String cui,
                String telefon,
                String email,
                String localitate,
                String judet,
                String strada,
                String numar,
                boolean activ
        ) {
            this.denumire = denumire;
            this.cui = cui;
            this.telefon = telefon;
            this.email = email;
            this.localitate = localitate;
            this.judet = judet;
            this.strada = strada;
            this.numar = numar;
            this.activ = activ;
        }

        // Returneaza denumire catre codul care citeste DTO-ul.
        public String getDenumire() {
            return denumire;
        }

        // Completeaza denumire la citirea ori construirea datelor.
        public void setDenumire(String denumire) {
            this.denumire = denumire;
        }

        // Returneaza cui catre codul care citeste DTO-ul.
        public String getCui() {
            return cui;
        }

        // Completeaza cui la citirea ori construirea datelor.
        public void setCui(String cui) {
            this.cui = cui;
        }

        // Returneaza telefon catre codul care citeste DTO-ul.
        public String getTelefon() {
            return telefon;
        }

        // Completeaza telefon la citirea ori construirea datelor.
        public void setTelefon(String telefon) {
            this.telefon = telefon;
        }

        // Returneaza email catre codul care citeste DTO-ul.
        public String getEmail() {
            return email;
        }

        // Completeaza email la citirea ori construirea datelor.
        public void setEmail(String email) {
            this.email = email;
        }

        // Returneaza localitate catre codul care citeste DTO-ul.
        public String getLocalitate() {
            return localitate;
        }

        // Completeaza localitate la citirea ori construirea datelor.
        public void setLocalitate(String localitate) {
            this.localitate = localitate;
        }

        // Returneaza judet catre codul care citeste DTO-ul.
        public String getJudet() {
            return judet;
        }

        // Completeaza judet la citirea ori construirea datelor.
        public void setJudet(String judet) {
            this.judet = judet;
        }

        // Returneaza strada catre codul care citeste DTO-ul.
        public String getStrada() {
            return strada;
        }

        // Completeaza strada la citirea ori construirea datelor.
        public void setStrada(String strada) {
            this.strada = strada;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public String getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(String numar) {
            this.numar = numar;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Tipul de carburant si procentele pentru calculul pretului sugerat.
    public static class Carburant {

        @NotBlank
        @Size(max = 100)
        private String denumire;

        @NotBlank
        @Size(max = 10)
        private String cod;

        @NotNull
        @DecimalMin("0")
        @Digits(integer = 3, fraction = 2)
        private BigDecimal adaos;

        @NotNull
        @DecimalMin("0")
        @DecimalMax("100")
        @Digits(integer = 3, fraction = 2)
        private BigDecimal tva;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Carburant() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Carburant(
                String denumire,
                String cod,
                BigDecimal adaos,
                BigDecimal tva,
                boolean activ
        ) {
            this.denumire = denumire;
            this.cod = cod;
            this.adaos = adaos;
            this.tva = tva;
            this.activ = activ;
        }

        // Returneaza denumire catre codul care citeste DTO-ul.
        public String getDenumire() {
            return denumire;
        }

        // Completeaza denumire la citirea ori construirea datelor.
        public void setDenumire(String denumire) {
            this.denumire = denumire;
        }

        // Returneaza cod catre codul care citeste DTO-ul.
        public String getCod() {
            return cod;
        }

        // Completeaza cod la citirea ori construirea datelor.
        public void setCod(String cod) {
            this.cod = cod;
        }

        // Returneaza adaos catre codul care citeste DTO-ul.
        public BigDecimal getAdaos() {
            return adaos;
        }

        // Completeaza adaos la citirea ori construirea datelor.
        public void setAdaos(BigDecimal adaos) {
            this.adaos = adaos;
        }

        // Returneaza tva catre codul care citeste DTO-ul.
        public BigDecimal getTva() {
            return tva;
        }

        // Completeaza tva la citirea ori construirea datelor.
        public void setTva(BigDecimal tva) {
            this.tva = tva;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Denumirea si tipul curentului pentru un conector electric.
    public static class TipConector {

        @NotBlank
        @Size(max = 50)
        private String denumire;

        @NotBlank
        @Pattern(regexp = "AC|DC")
        private String curent;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public TipConector() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public TipConector(
                String denumire,
                String curent,
                boolean activ
        ) {
            this.denumire = denumire;
            this.curent = curent;
            this.activ = activ;
        }

        // Returneaza denumire catre codul care citeste DTO-ul.
        public String getDenumire() {
            return denumire;
        }

        // Completeaza denumire la citirea ori construirea datelor.
        public void setDenumire(String denumire) {
            this.denumire = denumire;
        }

        // Returneaza curent catre codul care citeste DTO-ul.
        public String getCurent() {
            return curent;
        }

        // Completeaza curent la citirea ori construirea datelor.
        public void setCurent(String curent) {
            this.curent = curent;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Datele comune unei pompe sau statii EV, in statia selectata de administrator.
    public static class Numar {

        @NotNull
        @Positive
        private Integer numar;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Numar() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Numar(
                Integer numar,
                boolean activ
        ) {
            this.numar = numar;
            this.activ = activ;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public Integer getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(Integer numar) {
            this.numar = numar;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Legatura dintre pompa si rezervor, verificata in aceeasi statie.
    public static class Duza {

        @NotNull
        @Positive
        private Long pompaId;

        @NotNull
        @Positive
        private Long rezervorId;

        @NotNull
        @Positive
        private Integer numar;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Duza() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Duza(
                Long pompaId,
                Long rezervorId,
                Integer numar,
                boolean activ
        ) {
            this.pompaId = pompaId;
            this.rezervorId = rezervorId;
            this.numar = numar;
            this.activ = activ;
        }

        // Returneaza pompaId catre codul care citeste DTO-ul.
        public Long getPompaId() {
            return pompaId;
        }

        // Completeaza pompaId la citirea ori construirea datelor.
        public void setPompaId(Long pompaId) {
            this.pompaId = pompaId;
        }

        // Returneaza rezervorId catre codul care citeste DTO-ul.
        public Long getRezervorId() {
            return rezervorId;
        }

        // Completeaza rezervorId la citirea ori construirea datelor.
        public void setRezervorId(Long rezervorId) {
            this.rezervorId = rezervorId;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public Integer getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(Integer numar) {
            this.numar = numar;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // Capacitate si prag; stocul initial este folosit doar la creare, nu la ajustari manuale.
    public static class Rezervor {

        @NotNull
        @Positive
        private Long carburantId;

        @NotNull
        @Positive
        private Integer numar;

        @NotNull
        @Positive
        @Digits(integer = 9, fraction = 3)
        private BigDecimal capacitate;

        @NotNull
        @DecimalMin("0")
        @Digits(integer = 9, fraction = 3)
        private BigDecimal minim;

        @NotNull
        @DecimalMin("0")
        @Digits(integer = 9, fraction = 3)
        private BigDecimal stocInitial;


        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Rezervor() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Rezervor(
                Long carburantId,
                Integer numar,
                BigDecimal capacitate,
                BigDecimal minim,
                BigDecimal stocInitial
        ) {
            this.carburantId = carburantId;
            this.numar = numar;
            this.capacitate = capacitate;
            this.minim = minim;
            this.stocInitial = stocInitial;
        }

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea ori construirea datelor.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public Integer getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(Integer numar) {
            this.numar = numar;
        }

        // Returneaza capacitate catre codul care citeste DTO-ul.
        public BigDecimal getCapacitate() {
            return capacitate;
        }

        // Completeaza capacitate la citirea ori construirea datelor.
        public void setCapacitate(BigDecimal capacitate) {
            this.capacitate = capacitate;
        }

        // Returneaza minim catre codul care citeste DTO-ul.
        public BigDecimal getMinim() {
            return minim;
        }

        // Completeaza minim la citirea ori construirea datelor.
        public void setMinim(BigDecimal minim) {
            this.minim = minim;
        }

        // Returneaza stocInitial catre codul care citeste DTO-ul.
        public BigDecimal getStocInitial() {
            return stocInitial;
        }

        // Completeaza stocInitial la citirea ori construirea datelor.
        public void setStocInitial(BigDecimal stocInitial) {
            this.stocInitial = stocInitial;
        }
    }

    // Conectorul unei statii EV; o incarcare deschisa protejeaza reconfigurarea.
    public static class Conector {

        @NotNull
        @Positive
        private Long statieEvId;

        @NotNull
        @Positive
        private Long tipConectorId;

        @NotNull
        @Positive
        private Integer numar;

        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        private BigDecimal putere;

        private boolean activ;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Conector() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Conector(
                Long statieEvId,
                Long tipConectorId,
                Integer numar,
                BigDecimal putere,
                boolean activ
        ) {
            this.statieEvId = statieEvId;
            this.tipConectorId = tipConectorId;
            this.numar = numar;
            this.putere = putere;
            this.activ = activ;
        }

        // Returneaza statieEvId catre codul care citeste DTO-ul.
        public Long getStatieEvId() {
            return statieEvId;
        }

        // Completeaza statieEvId la citirea ori construirea datelor.
        public void setStatieEvId(Long statieEvId) {
            this.statieEvId = statieEvId;
        }

        // Returneaza tipConectorId catre codul care citeste DTO-ul.
        public Long getTipConectorId() {
            return tipConectorId;
        }

        // Completeaza tipConectorId la citirea ori construirea datelor.
        public void setTipConectorId(Long tipConectorId) {
            this.tipConectorId = tipConectorId;
        }

        // Returneaza numar catre codul care citeste DTO-ul.
        public Integer getNumar() {
            return numar;
        }

        // Completeaza numar la citirea ori construirea datelor.
        public void setNumar(Integer numar) {
            this.numar = numar;
        }

        // Returneaza putere catre codul care citeste DTO-ul.
        public BigDecimal getPutere() {
            return putere;
        }

        // Completeaza putere la citirea ori construirea datelor.
        public void setPutere(BigDecimal putere) {
            this.putere = putere;
        }

        // Returneaza activ catre codul care citeste DTO-ul.
        public boolean isActiv() {
            return activ;
        }

        // Completeaza activ la citirea ori construirea datelor.
        public void setActiv(boolean activ) {
            this.activ = activ;
        }
    }

    // O noua perioada de pret, inregistrata exclusiv prin P01 sau P02.
    public static class Pret {

        @NotBlank
        @Pattern(regexp = "CARBURANT|EV")
        private String tip;

        private Long carburantId;
        private BigDecimal cost;
        private BigDecimal adaos;
        private BigDecimal tva;
        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        private BigDecimal pret;

        @NotNull
        private LocalDate inceput;


        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Pret() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Pret(
                String tip,
                Long carburantId,
                BigDecimal cost,
                BigDecimal adaos,
                BigDecimal tva,
                BigDecimal pret,
                LocalDate inceput
        ) {
            this.tip = tip;
            this.carburantId = carburantId;
            this.cost = cost;
            this.adaos = adaos;
            this.tva = tva;
            this.pret = pret;
            this.inceput = inceput;
        }

        // Returneaza tip catre codul care citeste DTO-ul.
        public String getTip() {
            return tip;
        }

        // Completeaza tip la citirea ori construirea datelor.
        public void setTip(String tip) {
            this.tip = tip;
        }

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea ori construirea datelor.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza cost catre codul care citeste DTO-ul.
        public BigDecimal getCost() {
            return cost;
        }

        // Completeaza cost la citirea ori construirea datelor.
        public void setCost(BigDecimal cost) {
            this.cost = cost;
        }

        // Returneaza adaos catre codul care citeste DTO-ul.
        public BigDecimal getAdaos() {
            return adaos;
        }

        // Completeaza adaos la citirea ori construirea datelor.
        public void setAdaos(BigDecimal adaos) {
            this.adaos = adaos;
        }

        // Returneaza tva catre codul care citeste DTO-ul.
        public BigDecimal getTva() {
            return tva;
        }

        // Completeaza tva la citirea ori construirea datelor.
        public void setTva(BigDecimal tva) {
            this.tva = tva;
        }

        // Returneaza pret catre codul care citeste DTO-ul.
        public BigDecimal getPret() {
            return pret;
        }

        // Completeaza pret la citirea ori construirea datelor.
        public void setPret(BigDecimal pret) {
            this.pret = pret;
        }

        // Returneaza inceput catre codul care citeste DTO-ul.
        public LocalDate getInceput() {
            return inceput;
        }

        // Completeaza inceput la citirea ori construirea datelor.
        public void setInceput(LocalDate inceput) {
            this.inceput = inceput;
        }
    }
}
