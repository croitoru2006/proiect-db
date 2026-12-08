package ro.fuelflow.client.api.dto.admin;

import java.util.List;

// Optiunile de referinta folosite de formulare; echipamentele sunt limitate la statia selectata.
public class AdminOptions {

    private List<Optiune> statii;
    private List<Optiune> carburanti;
    private List<Optiune> tipuriConector;
    private List<Optiune> pompe;
    private List<Optiune> rezervoare;
    private List<Optiune> statiiEv;

    // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
    public AdminOptions() {
    }

    // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
    public AdminOptions(
            List<Optiune> statii,
            List<Optiune> carburanti,
            List<Optiune> tipuriConector,
            List<Optiune> pompe,
            List<Optiune> rezervoare,
            List<Optiune> statiiEv
    ) {
        this.statii = statii;
        this.carburanti = carburanti;
        this.tipuriConector = tipuriConector;
        this.pompe = pompe;
        this.rezervoare = rezervoare;
        this.statiiEv = statiiEv;
    }

    // Returneaza statii catre codul care citeste DTO-ul.
    public List<Optiune> getStatii() {
        return statii;
    }

    // Completeaza statii la citirea ori construirea datelor.
    public void setStatii(List<Optiune> statii) {
        this.statii = statii;
    }

    // Returneaza carburanti catre codul care citeste DTO-ul.
    public List<Optiune> getCarburanti() {
        return carburanti;
    }

    // Completeaza carburanti la citirea ori construirea datelor.
    public void setCarburanti(List<Optiune> carburanti) {
        this.carburanti = carburanti;
    }

    // Returneaza tipuriConector catre codul care citeste DTO-ul.
    public List<Optiune> getTipuriConector() {
        return tipuriConector;
    }

    // Completeaza tipuriConector la citirea ori construirea datelor.
    public void setTipuriConector(List<Optiune> tipuriConector) {
        this.tipuriConector = tipuriConector;
    }

    // Returneaza pompe catre codul care citeste DTO-ul.
    public List<Optiune> getPompe() {
        return pompe;
    }

    // Completeaza pompe la citirea ori construirea datelor.
    public void setPompe(List<Optiune> pompe) {
        this.pompe = pompe;
    }

    // Returneaza rezervoare catre codul care citeste DTO-ul.
    public List<Optiune> getRezervoare() {
        return rezervoare;
    }

    // Completeaza rezervoare la citirea ori construirea datelor.
    public void setRezervoare(List<Optiune> rezervoare) {
        this.rezervoare = rezervoare;
    }

    // Returneaza statiiEv catre codul care citeste DTO-ul.
    public List<Optiune> getStatiiEv() {
        return statiiEv;
    }

    // Completeaza statiiEv la citirea ori construirea datelor.
    public void setStatiiEv(List<Optiune> statiiEv) {
        this.statiiEv = statiiEv;
    }

    // Identificatorul si denumirea unei referinte, fara date tehnice in eticheta formularului.
    public static class Optiune {

        private Long id;
        private String nume;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Optiune() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Optiune(
                Long id,
                String nume
        ) {
            this.id = id;
            this.nume = nume;
        }

        // Returneaza id catre codul care citeste DTO-ul.
        public Long getId() {
            return id;
        }

        // Completeaza id la citirea ori construirea datelor.
        public void setId(Long id) {
            this.id = id;
        }

        // Returneaza nume catre codul care citeste DTO-ul.
        public String getNume() {
            return nume;
        }

        // Completeaza nume la citirea ori construirea datelor.
        public void setNume(String nume) {
            this.nume = nume;
        }
    }
}
