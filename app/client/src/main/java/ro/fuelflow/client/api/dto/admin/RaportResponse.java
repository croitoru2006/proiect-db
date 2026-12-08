package ro.fuelflow.client.api.dto.admin;

import ro.fuelflow.client.api.dto.manager.DashboardResponse;

import java.time.LocalDate;
import java.util.List;

// Raportul administratorului pe un interval inclusiv, pentru o statie sau pentru retea.
public class RaportResponse {

    private LocalDate deLa;
    private LocalDate panaLa;
    private DashboardResponse sumar;
    private List<Sectiune> sectiuni;

    // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
    public RaportResponse() {
    }

    // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
    public RaportResponse(
            LocalDate deLa,
            LocalDate panaLa,
            DashboardResponse sumar,
            List<Sectiune> sectiuni
    ) {
        this.deLa = deLa;
        this.panaLa = panaLa;
        this.sumar = sumar;
        this.sectiuni = sectiuni;
    }

    // Returneaza deLa catre codul care citeste DTO-ul.
    public LocalDate getDeLa() {
        return deLa;
    }

    // Completeaza deLa la citirea ori construirea datelor.
    public void setDeLa(LocalDate deLa) {
        this.deLa = deLa;
    }

    // Returneaza panaLa catre codul care citeste DTO-ul.
    public LocalDate getPanaLa() {
        return panaLa;
    }

    // Completeaza panaLa la citirea ori construirea datelor.
    public void setPanaLa(LocalDate panaLa) {
        this.panaLa = panaLa;
    }

    // Returneaza sumar catre codul care citeste DTO-ul.
    public DashboardResponse getSumar() {
        return sumar;
    }

    // Completeaza sumar la citirea ori construirea datelor.
    public void setSumar(DashboardResponse sumar) {
        this.sumar = sumar;
    }

    // Returneaza sectiuni catre codul care citeste DTO-ul.
    public List<Sectiune> getSectiuni() {
        return sectiuni;
    }

    // Completeaza sectiuni la citirea ori construirea datelor.
    public void setSectiuni(List<Sectiune> sectiuni) {
        this.sectiuni = sectiuni;
    }

    // Un tabel al raportului, cu titlul sau pentru interfata si export.
    public static class Sectiune {

        private String titlu;
        private TabelResponse tabel;

        // Jackson creeaza obiectul la conversia JSON; constructorul nu executa operatii.
        public Sectiune() {
        }

        // Completeaza datele primite de serviciul, repository-ul sau formularul apelant.
        public Sectiune(
                String titlu,
                TabelResponse tabel
        ) {
            this.titlu = titlu;
            this.tabel = tabel;
        }

        // Returneaza titlu catre codul care citeste DTO-ul.
        public String getTitlu() {
            return titlu;
        }

        // Completeaza titlu la citirea ori construirea datelor.
        public void setTitlu(String titlu) {
            this.titlu = titlu;
        }

        // Returneaza tabel catre codul care citeste DTO-ul.
        public TabelResponse getTabel() {
            return tabel;
        }

        // Completeaza tabel la citirea ori construirea datelor.
        public void setTabel(TabelResponse tabel) {
            this.tabel = tabel;
        }
    }
}
