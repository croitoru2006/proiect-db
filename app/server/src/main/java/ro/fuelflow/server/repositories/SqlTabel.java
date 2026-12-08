package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import ro.fuelflow.server.dto.admin.TabelResponse;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Transforma un SELECT explicit intr-un tabel de prezentare; nu genereaza SQL si nu scrie date.
@Component
public class SqlTabel {

    private final JdbcTemplate jdbc;

    // Spring injecteaza JDBC; repository-urile furnizeaza SQL-ul, antetele si parametrii.
    public SqlTabel(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Returneaza coloanele si valorile exacte, inclusiv pentru un rezultat fara randuri.
    public TabelResponse query(String sql, String[] labels, Object... parameters) {
        return jdbc.query(sql, result -> {
            var metadata = result.getMetaData();
            int count = metadata.getColumnCount();
            String[] keys = new String[count];
            String[] types = new String[count];
            for (int index = 0; index < count; index++) {
                keys[index] = metadata.getColumnLabel(index + 1);
                int type = metadata.getColumnType(index + 1);
                String key = keys[index].toLowerCase(java.util.Locale.ROOT);
                types[index] = switch (type) {
                    case Types.DECIMAL, Types.NUMERIC -> "DECIMAL";
                    case Types.INTEGER, Types.BIGINT, Types.SMALLINT, Types.TINYINT -> "NUMAR";
                    case Types.DATE -> "DATA";
                    case Types.TIMESTAMP -> "DATA_ORA";
                    case Types.BIT, Types.BOOLEAN -> "BOOLEAN";
                    default -> "TEXT";
                };
                if (key.endsWith("activ") || key.equals("ocupat")) {
                    types[index] = "BOOLEAN";
                }
            }
            List<String[]> rows = new ArrayList<>();
            while (result.next()) {
                String[] row = new String[count];
                for (int index = 0; index < count; index++) {
                    Object value = result.getObject(index + 1);
                    row[index] = value == null ? null : switch (types[index]) {
                        case "BOOLEAN" -> Boolean.toString(result.getBoolean(index + 1));
                        case "DECIMAL" -> ((BigDecimal) value).toPlainString();
                        case "DATA_ORA" ->
                                value instanceof Timestamp stamp ? stamp.toLocalDateTime().toString() : value.toString();
                        default -> value.toString();
                    };
                }
                rows.add(row);
            }
            return new TabelResponse(keys, labels, types, rows.toArray(String[][]::new));
        }, parameters);
    }
}
