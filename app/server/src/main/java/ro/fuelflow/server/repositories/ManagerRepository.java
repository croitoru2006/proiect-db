package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.manager.DashboardResponse;
import ro.fuelflow.server.dto.manager.StocResponse;

import java.time.LocalDate;
import java.util.List;

// Citiri pentru manager: Q03/Q10/Q12 pentru incasari si activitate, Q05 pentru stocuri, Q08 pentru incidente.
@Repository
public class ManagerRepository {

    private final JdbcTemplate jdbc;

    // Spring injecteaza acelasi JdbcTemplate folosit de celelalte repository-uri.
    public ManagerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Returneaza sumarul financiar al zilei; bonurile anulate sunt excluse din toate sumele.
    public DashboardResponse summary(Long stationId, LocalDate from, LocalDate to) {
        String sql = """
                SELECT COUNT(DISTINCT b.id_bon) AS bonuri, COALESCE(SUM(t.suma), 0) AS incasari,
                       COALESCE(SUM(CASE WHEN t.metoda = 'numerar' THEN t.suma ELSE 0 END), 0) AS numerar,
                       COALESCE(SUM(CASE WHEN t.metoda = 'card' THEN t.suma ELSE 0 END), 0) AS card
                FROM BON b LEFT JOIN TRANZACTIE t ON t.id_bon = b.id_bon
                WHERE (? IS NULL OR b.id_statie = ?) AND b.stare = 'valid' AND b.data_ora >= ? AND b.data_ora < ?
                """;
        return jdbc.queryForObject(sql, new DataClassRowMapper<>(DashboardResponse.class),
                stationId, stationId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Returneaza Q10 pe produs; o vanzare este o alimentare sau o incarcare, nu o tranzactie de plata.
    public List<DashboardResponse.Produs> products(Long stationId, LocalDate from, LocalDate to) {
        String sql = """
                SELECT l.produs, l.unitate, COUNT(*) AS vanzari,
                       SUM(l.cantitate) AS cantitate, SUM(l.valoare) AS valoare
                FROM v_bon_complet l
                WHERE (? IS NULL OR l.id_statie = ?) AND l.data_ora >= ? AND l.data_ora < ?
                GROUP BY l.tip, l.produs, l.unitate ORDER BY l.tip, l.produs
                """;
        return jdbc.query(sql, new DataClassRowMapper<>(DashboardResponse.Produs.class),
                stationId, stationId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Returneaza Q12 cu bonurile si totalurile fiecarui angajat din statia proprie.
    public List<DashboardResponse.Activitate> activity(Long stationId, LocalDate from, LocalDate to) {
        String sql = """
                SELECT CONCAT(a.nume, ' ', a.prenume, CASE WHEN ? IS NULL THEN CONCAT(' · ', s.denumire) ELSE '' END) AS angajat, COUNT(*) AS bonuri,
                       COALESCE(SUM(p.total), 0) AS incasari
                FROM BON b JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
                JOIN STATIE s ON s.id_statie = b.id_statie
                LEFT JOIN (SELECT id_bon, SUM(suma) AS total FROM TRANZACTIE GROUP BY id_bon) p ON p.id_bon = b.id_bon
                WHERE (? IS NULL OR b.id_statie = ?) AND b.stare = 'valid' AND b.data_ora >= ? AND b.data_ora < ?
                GROUP BY b.id_statie, s.denumire, a.id_angajat, a.nume, a.prenume ORDER BY incasari DESC, angajat
                """;
        return jdbc.query(sql, new DataClassRowMapper<>(DashboardResponse.Activitate.class),
                stationId, stationId, stationId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Returneaza stocurile si alertele din V03/Q05; managerul nu modifica rezervoarele sau pragurile.
    public List<StocResponse> stocks(Long stationId) {
        String sql = """
                SELECT id_rezervor AS id, numar, carburant AS produs,
                       capacitate_max AS capacitate, stoc_curent AS stoc,
                       nivel_minim AS minim, spatiu_disponibil AS liber, alerta
                FROM v_stoc_rezervoare WHERE (? IS NULL OR id_statie = ?)
                  AND (? IS NOT NULL OR statie_activa = TRUE)
                ORDER BY alerta DESC, numar
                """;
        return jdbc.query(sql, new DataClassRowMapper<>(StocResponse.class), stationId, stationId, stationId);
    }

    // Returneaza numarul incidentelor active si neincasate, conform V05/Q08.
    public long activeIncidents(Long stationId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM v_incidente WHERE (? IS NULL OR id_statie = ?) AND incident_activ = TRUE",
                Long.class, stationId, stationId);
    }
}
