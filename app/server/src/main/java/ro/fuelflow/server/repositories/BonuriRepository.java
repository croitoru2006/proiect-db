package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.bonuri.BonResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// SQL pentru BON si TRANZACTIE; istoricul foloseste Q23, iar liniile folosesc Q24/V02.
@Repository
public class BonuriRepository {

    private static final String HEADER = """
            SELECT b.id_bon AS id, b.numar_bon AS numar, b.data_ora, b.stare,
                   s.denumire AS statie, s.cui,
                   CONCAT(s.localitate, ', ', s.strada, ' ', s.numar) AS adresa,
                   a.utilizator AS casier,
                   COALESCE(SUM(t.suma), 0) AS total,
                   COALESCE(SUM(CASE WHEN t.metoda = 'numerar' THEN t.suma ELSE 0 END), 0) AS numerar,
                   COALESCE(SUM(CASE WHEN t.metoda = 'card' THEN t.suma ELSE 0 END), 0) AS card
            FROM BON b
            JOIN STATIE s ON s.id_statie = b.id_statie
            JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
            LEFT JOIN TRANZACTIE t ON t.id_bon = b.id_bon
            WHERE b.id_statie = ? AND (? IS NULL OR b.id_angajat = ?)
            """;

    private final JdbcTemplate jdbc;
    private final SqlInsert inserts;

    // Spring injecteaza JDBC si utilitarul comun care citeste ID-ul unui INSERT.
    public BonuriRepository(JdbcTemplate jdbc, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.inserts = inserts;
    }

    // Creeaza antetul si returneaza ID-ul; statia este deja blocata de BonuriService.
    public long create(long stationId, long employeeId) {
        Integer last = jdbc.queryForObject(
                "SELECT COALESCE(MAX(numar_bon), 0) FROM BON WHERE id_statie = ?",
                Integer.class,
                stationId
        );

        return inserts.execute(
                "INSERT INTO BON(id_statie, id_angajat, numar_bon, data_ora, stare) "
                        + "VALUES(?, ?, ?, CURRENT_TIMESTAMP, 'valid')",
                stationId,
                employeeId,
                Math.addExact(last, 1)
        );
    }

    // Salveaza doar o plata pozitiva; serviciul a verificat deja suma totala.
    public void pay(long receiptId, String method, BigDecimal amount) {
        if (amount.signum() > 0) {
            jdbc.update("INSERT INTO TRANZACTIE(id_bon, metoda, suma) VALUES(?, ?, ?)",
                    receiptId, method, amount);
        }
    }

    // Returneaza serviciului bonurile proprii din ziua aleasa, inclusiv cele anulate.
    public List<BonResponse> list(long stationId, Long employeeId, LocalDate day) {
        String sql = HEADER
                + " AND b.data_ora >= ? AND b.data_ora < ?"
                + " GROUP BY b.id_bon ORDER BY b.data_ora DESC, b.id_bon DESC";

        List<BonResponse> rows = jdbc.query(sql, new DataClassRowMapper<>(BonResponse.class),
                stationId, employeeId, employeeId, day.atStartOfDay(), day.plusDays(1).atStartOfDay());

        for (BonResponse receipt : rows) {
            receipt.setLinii(List.of());
        }

        return rows;
    }

    // Returneaza serviciului bonul propriu cu linii si TVA sau null daca nu este accesibil.
    public BonResponse detail(long id, long stationId, Long employeeId) {
        List<BonResponse> rows = jdbc.query(
                HEADER + " AND b.id_bon = ? GROUP BY b.id_bon",
                new DataClassRowMapper<>(BonResponse.class),
                stationId, employeeId, employeeId, id
        );

        if (rows.isEmpty()) {
            return null;
        }

        String sql = """
                SELECT tip, id_vanzare, numar_echipament, numar_duza, produs,
                       cantitate, unitate, pret_unitar, valoare,
                       baza_impozabila AS baza, valoare_tva AS tva
                FROM v_bon_complet
                WHERE id_bon = ? AND id_statie = ?
                ORDER BY tip, id_vanzare
                """;

        BonResponse receipt = rows.getFirst();
        receipt.setLinii(jdbc.query(sql, new DataClassRowMapper<>(BonResponse.Linie.class), id, stationId));
        return receipt;
    }

    // T05 desprinde vanzarile si pastreaza bonul anulat; returneaza serviciului daca a fost modificat.
    public boolean cancel(long id, long stationId, Long employeeId) {
        String sql = """
                UPDATE BON SET stare = 'anulat'
                WHERE id_bon = ? AND id_statie = ? AND (? IS NULL OR id_angajat = ?) AND stare = 'valid'
                """;

        return jdbc.update(sql, id, stationId, employeeId, employeeId) == 1;
    }
}
