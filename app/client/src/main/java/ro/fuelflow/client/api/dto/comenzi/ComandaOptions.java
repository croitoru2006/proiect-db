package ro.fuelflow.client.api.dto.comenzi;

import java.util.List;

// Furnizorii activi si carburantii din rezervoarele statiei, pentru formular.
public class ComandaOptions {

    private List<Optiune> furnizori;
    private List<Optiune> carburanti;

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public ComandaOptions() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public ComandaOptions(
            List<Optiune> furnizori,
            List<Optiune> carburanti
    ) {
        this.furnizori = furnizori;
        this.carburanti = carburanti;
    }

    // Returneaza furnizori catre codul care citeste DTO-ul.
    public List<Optiune> getFurnizori() {
        return furnizori;
    }

    // Completeaza furnizori la citirea ori construirea datelor.
    public void setFurnizori(List<Optiune> furnizori) {
        this.furnizori = furnizori;
    }

    // Returneaza carburanti catre codul care citeste DTO-ul.
    public List<Optiune> getCarburanti() {
        return carburanti;
    }

    // Completeaza carburanti la citirea ori construirea datelor.
    public void setCarburanti(List<Optiune> carburanti) {
        this.carburanti = carburanti;
    }

    // O optiune cu ID si denumire; se foloseste pentru furnizori si carburanti.
    public static class Optiune {

        private Long id;
        private String nume;

        // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
        public Optiune() {
        }

        // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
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
