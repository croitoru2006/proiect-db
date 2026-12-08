package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;

import java.util.Map;

// Q05 si Q16-Q19 pentru echipamente; toate scrierile sunt limitate la statia selectata.
@Repository
public class EchipamenteRepository {

    private final JdbcTemplate jdbc;
    private final SqlTabel tables;
    private final SqlInsert inserts;

    // Spring injecteaza componentele comune de acces SQL, fara un ORM.
    public EchipamenteRepository(JdbcTemplate jdbc, SqlTabel tables, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.tables = tables;
        this.inserts = inserts;
    }

    // Q05: rezervoarele includ stocul real, care nu se modifica prin formularul de editare.
    public TabelResponse tanks(long stationId) {
        return tables.query("""
                SELECT r.id_rezervor AS id,r.id_tip_carburant AS carburantId,r.numar,t.denumire AS produs,
                       r.capacitate_max AS capacitate,r.stoc_curent AS stoc,r.nivel_minim AS minim,
                       r.capacitate_max-r.stoc_curent AS liber
                FROM REZERVOR r JOIN TIP_CARBURANT t ON t.id_tip_carburant=r.id_tip_carburant
                WHERE r.id_statie=? ORDER BY r.numar
                """, new String[]{"ID", "ID carburant", "Număr", "Carburant", "Capacitate, l", "Stoc, l", "Minim, l", "Spațiu, l"}, stationId);
    }

    // Q16: pompele se identifica prin numarul din propria statie.
    public TabelResponse pumps(long stationId) {
        return tables.query("SELECT id_pompa AS id,numar,activ FROM POMPA WHERE id_statie=? ORDER BY numar",
                new String[]{"ID", "Număr", "Activ"}, stationId);
    }

    // Q17: arata pompa, duza, rezervorul si carburantul fara date din alta statie.
    public TabelResponse nozzles(long stationId) {
        return tables.query("""
                SELECT d.id_duza AS id,d.id_pompa AS pompaId,d.id_rezervor AS rezervorId,
                       p.numar AS pompa,d.numar,r.numar AS rezervor,t.denumire AS carburant,
                       d.activ,p.activ AS pompaActiv
                FROM DUZA d JOIN POMPA p ON p.id_pompa=d.id_pompa
                JOIN REZERVOR r ON r.id_rezervor=d.id_rezervor
                JOIN TIP_CARBURANT t ON t.id_tip_carburant=r.id_tip_carburant
                WHERE p.id_statie=? ORDER BY p.numar,d.numar
                """, new String[]{"ID", "ID pompă", "ID rezervor", "Pompă", "Duză", "Rezervor", "Carburant", "Activ", "Pompă activă"}, stationId);
    }

    // Q18: statiile EV apartin benzinariei selectate, separat de pompe.
    public TabelResponse chargers(long stationId) {
        return tables.query("SELECT id_statie_ev AS id,numar,activ FROM STATIE_EV WHERE id_statie=? ORDER BY numar",
                new String[]{"ID", "Număr", "Activ"}, stationId);
    }

    // Q19: conectorii includ sesiunea curenta, pentru a putea observa ocuparea reala.
    public TabelResponse connectors(long stationId) {
        return tables.query("""
                SELECT c.id_conector AS id,c.id_statie_ev AS statieEvId,c.id_tip_conector AS tipConectorId,
                       s.numar AS statieEv,c.numar,t.denumire AS tip,t.curent,c.putere_kw AS putere,c.activ,
                       i.id_incarcare IS NOT NULL AS ocupat,i.data_ora_start AS inceput,i.kwh,i.pret_kwh AS tarif
                FROM CONECTOR c JOIN STATIE_EV s ON s.id_statie_ev=c.id_statie_ev
                JOIN TIP_CONECTOR t ON t.id_tip_conector=c.id_tip_conector
                LEFT JOIN INCARCARE_EV i ON i.id_conector=c.id_conector AND i.data_ora_sfarsit IS NULL
                WHERE s.id_statie=? ORDER BY s.numar,c.numar
                """, new String[]{"ID", "ID stație EV", "ID tip", "Stație EV", "Conector", "Tip", "Curent", "Putere kW", "Activ", "Ocupat", "Încărcare din", "Energie kWh", "Tarif sesiune"}, stationId);
    }

    // Returneaza echipamentul propriu sau null; tipul este ales numai de codul serviciului, nu ca SQL din client.
    public Map<String, Object> find(String type, long id, long stationId) {
        String sql = switch (type) {
            case "pompe" -> "SELECT * FROM POMPA WHERE id_pompa=? AND id_statie=?";
            case "rezervoare" -> "SELECT * FROM REZERVOR WHERE id_rezervor=? AND id_statie=?";
            case "statii-ev" -> "SELECT * FROM STATIE_EV WHERE id_statie_ev=? AND id_statie=?";
            case "duze" ->
                    "SELECT d.* FROM DUZA d JOIN POMPA p ON p.id_pompa=d.id_pompa WHERE d.id_duza=? AND p.id_statie=?";
            case "conectori" ->
                    "SELECT c.* FROM CONECTOR c JOIN STATIE_EV s ON s.id_statie_ev=c.id_statie_ev WHERE c.id_conector=? AND s.id_statie=?";
            default -> null;
        };
        if (sql == null) {
            return null;
        }
        var rows = jdbc.queryForList(sql, id, stationId);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    // Verifica numarul unic din statie sau din parintele echipamentului, inainte de scriere.
    public boolean duplicate(String type, long parentId, int number, long id) {
        String sql = switch (type) {
            case "pompe" -> "SELECT COUNT(*) FROM POMPA WHERE id_statie=? AND numar=? AND id_pompa<>?";
            case "rezervoare" -> "SELECT COUNT(*) FROM REZERVOR WHERE id_statie=? AND numar=? AND id_rezervor<>?";
            case "statii-ev" -> "SELECT COUNT(*) FROM STATIE_EV WHERE id_statie=? AND numar=? AND id_statie_ev<>?";
            case "duze" -> "SELECT COUNT(*) FROM DUZA WHERE id_pompa=? AND numar=? AND id_duza<>?";
            case "conectori" -> "SELECT COUNT(*) FROM CONECTOR WHERE id_statie_ev=? AND numar=? AND id_conector<>?";
            default -> null;
        };
        return sql == null || jdbc.queryForObject(sql, Long.class, parentId, number, id) > 0;
    }

    // Verifica daca un tip de carburant activ poate fi asignat unui rezervor.
    public boolean fuelExists(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM TIP_CARBURANT WHERE id_tip_carburant=? AND activ=TRUE", Long.class, id) > 0;
    }

    // Verifica daca tipul de conector ales este activ.
    public boolean connectorTypeExists(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM TIP_CONECTOR WHERE id_tip_conector=? AND activ=TRUE", Long.class, id) > 0;
    }

    // Istoricul unei duze impiedica mutarea acesteia la alta pompa sau renumerotarea ei.
    public boolean nozzleHistory(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ALIMENTARE WHERE id_duza=?", Long.class, id) > 0;
    }

    // Istoricul unui conector impiedica mutarea sau schimbarea tipului si a numarului.
    public boolean connectorHistory(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM INCARCARE_EV WHERE id_conector=?", Long.class, id) > 0;
    }

    // O incarcare in desfasurare trebuie terminata inainte de reconfigurarea conectorului sau a parintelui.
    public boolean charging(long id, boolean parent) {
        return jdbc.queryForObject(parent
                ? "SELECT COUNT(*) FROM INCARCARE_EV i JOIN CONECTOR c ON c.id_conector=i.id_conector WHERE c.id_statie_ev=? AND i.data_ora_sfarsit IS NULL"
                : "SELECT COUNT(*) FROM INCARCARE_EV WHERE id_conector=? AND data_ora_sfarsit IS NULL", Long.class, id) > 0;
    }

    // Pompele si statiile EV cu istoric nu pot fi renumerotate, pentru a pastra sursa bonurilor.
    public boolean parentHistory(long id, boolean electric) {
        return jdbc.queryForObject(electric
                ? "SELECT COUNT(*) FROM INCARCARE_EV i JOIN CONECTOR c ON c.id_conector=i.id_conector WHERE c.id_statie_ev=?"
                : "SELECT COUNT(*) FROM ALIMENTARE a JOIN DUZA d ON d.id_duza=a.id_duza WHERE d.id_pompa=?", Long.class, id) > 0;
    }

    // Salveaza pompa sau statia EV; cele doua SQL-uri raman explicite.
    public void saveNumber(long stationId, long id, AdminRequest.Numar value, boolean electric) {
        if (id == 0) {
            inserts.execute(electric ? "INSERT INTO STATIE_EV(id_statie,numar,activ) VALUES(?,?,?)"
                    : "INSERT INTO POMPA(id_statie,numar,activ) VALUES(?,?,?)", stationId, value.getNumar(), value.isActiv());
        } else {
            jdbc.update(electric ? "UPDATE STATIE_EV SET numar=?,activ=? WHERE id_statie_ev=? AND id_statie=?"
                    : "UPDATE POMPA SET numar=?,activ=? WHERE id_pompa=? AND id_statie=?", value.getNumar(), value.isActiv(), id, stationId);
        }
    }

    // Salveaza duza dupa verificarea pompei si rezervorului din aceeasi statie.
    public void saveNozzle(long id, AdminRequest.Duza value) {
        if (id == 0) {
            inserts.execute("INSERT INTO DUZA(id_pompa,id_rezervor,numar,activ) VALUES(?,?,?,?)", value.getPompaId(), value.getRezervorId(), value.getNumar(), value.isActiv());
        } else {
            jdbc.update("UPDATE DUZA SET id_pompa=?,id_rezervor=?,numar=?,activ=? WHERE id_duza=?", value.getPompaId(), value.getRezervorId(), value.getNumar(), value.isActiv(), id);
        }
    }

    // Stocul este initializat la creare; editarile ulterioare nu il rescriu.
    public void saveTank(long stationId, long id, AdminRequest.Rezervor value) {
        if (id == 0) {
            inserts.execute("INSERT INTO REZERVOR(id_statie,id_tip_carburant,numar,capacitate_max,stoc_curent,nivel_minim) VALUES(?,?,?,?,?,?)",
                    stationId, value.getCarburantId(), value.getNumar(), value.getCapacitate(), value.getStocInitial(), value.getMinim());
        } else {
            jdbc.update("UPDATE REZERVOR SET id_tip_carburant=?,numar=?,capacitate_max=?,nivel_minim=? WHERE id_rezervor=? AND id_statie=?",
                    value.getCarburantId(), value.getNumar(), value.getCapacitate(), value.getMinim(), id, stationId);
        }
    }

    // Salveaza conectorul dupa verificarile de apartenenta si de ocupare.
    public void saveConnector(long id, AdminRequest.Conector value) {
        if (id == 0) {
            inserts.execute("INSERT INTO CONECTOR(id_statie_ev,id_tip_conector,numar,putere_kw,activ) VALUES(?,?,?,?,?)",
                    value.getStatieEvId(), value.getTipConectorId(), value.getNumar(), value.getPutere(), value.isActiv());
        } else {
            jdbc.update("UPDATE CONECTOR SET id_statie_ev=?,id_tip_conector=?,numar=?,putere_kw=?,activ=? WHERE id_conector=?",
                    value.getStatieEvId(), value.getTipConectorId(), value.getNumar(), value.getPutere(), value.isActiv(), id);
        }
    }
}
