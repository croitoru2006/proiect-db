package ro.fuelflow.server.dto.comenzi;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

// Datele unei comenzi; statia si angajatul sunt stabilite de server din sesiune.
public class ComandaRequest {

    @NotNull
    @Positive
    private Long furnizorId;

    @NotEmpty
    @Size(max = 100)
    private List<@NotNull @Valid Linie> linii;

    // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
    public ComandaRequest() {
    }

    // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
    public ComandaRequest(
            Long furnizorId,
            List<Linie> linii
    ) {
        this.furnizorId = furnizorId;
        this.linii = linii;
    }

    // Returneaza furnizorId catre codul care citeste DTO-ul.
    public Long getFurnizorId() {
        return furnizorId;
    }

    // Completeaza furnizorId la citirea ori construirea datelor.
    public void setFurnizorId(Long furnizorId) {
        this.furnizorId = furnizorId;
    }

    // Returneaza linii catre codul care citeste DTO-ul.
    public List<Linie> getLinii() {
        return linii;
    }

    // Completeaza linii la citirea ori construirea datelor.
    public void setLinii(List<Linie> linii) {
        this.linii = linii;
    }

    // Un carburant si cantitatea comandata, fara pret de vanzare sau achizitie.
    public static class Linie {

        @NotNull
        @Positive
        private Long carburantId;

        @NotNull
        @Positive
        @Digits(integer = 9, fraction = 3)
        private BigDecimal cantitate;

        // Jackson creeaza obiectul la citirea JSON-ului; Spring poate popula proprietatile din SQL.
        public Linie() {
        }

        // Completeaza datele pentru serviciul, repository-ul sau formularul apelant.
        public Linie(
                Long carburantId,
                BigDecimal cantitate
        ) {
            this.carburantId = carburantId;
            this.cantitate = cantitate;
        }

        // Returneaza carburantId catre codul care citeste DTO-ul.
        public Long getCarburantId() {
            return carburantId;
        }

        // Completeaza carburantId la citirea ori construirea datelor.
        public void setCarburantId(Long carburantId) {
            this.carburantId = carburantId;
        }

        // Returneaza cantitate catre codul care citeste DTO-ul.
        public BigDecimal getCantitate() {
            return cantitate;
        }

        // Completeaza cantitate la citirea ori construirea datelor.
        public void setCantitate(BigDecimal cantitate) {
            this.cantitate = cantitate;
        }
    }
}
