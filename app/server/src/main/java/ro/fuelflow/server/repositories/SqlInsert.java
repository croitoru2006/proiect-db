package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.Statement;

// Reutilizeaza citirea cheilor AUTO_INCREMENT; SQL-ul ramane scris explicit in repository-uri.
@Component
public class SqlInsert {

    private final JdbcTemplate jdbc;

    // Spring injecteaza acelasi JdbcTemplate, inclusiv conexiunea tranzactiei curente.
    public SqlInsert(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Executa INSERT-ul primit si returneaza ID-ul catre repository-ul apelant.
    public long execute(String sql, Object... parameters) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            for (int index = 0; index < parameters.length; index++) {
                statement.setObject(index + 1, parameters[index]);
            }

            return statement;
        }, keys);

        return keys.getKey().longValue();
    }
}
