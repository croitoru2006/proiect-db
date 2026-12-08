package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.admin.AdminOptions;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;

import java.util.List;

// Datele de referinta ale retelei: Q13, Q14, Q15 si Q20, cu scrieri SQL parametrizate.
@Repository
public class CatalogRepository {

    private final JdbcTemplate jdbc;
    private final SqlTabel tables;
    private final SqlInsert inserts;

    // Spring injecteaza accesul SQL si conversia tabelara de prezentare.
    public CatalogRepository(JdbcTemplate jdbc, SqlTabel tables, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.tables = tables;
        this.inserts = inserts;
    }

    // Q13: returneaza statiile active si inactive, fara stergerea istoricului.
    public TabelResponse stations() {
        return tables.query("""
                SELECT id_statie AS id, denumire, localitate, judet, strada, numar, telefon, cui, activ
                FROM STATIE ORDER BY activ DESC, denumire, id_statie
                """, new String[]{"ID", "Stație", "Localitate", "Județ", "Stradă", "Număr", "Telefon", "CUI", "Activ"});
    }

    // Creeaza sau modifica statia; ID-ul 0 reprezinta o inregistrare noua.
    public void saveStation(long id, AdminRequest.Statie value) {
        Object[] fields = {value.getDenumire().strip(), value.getLocalitate().strip(), value.getJudet().strip(),
                value.getStrada().strip(), value.getNumar().strip(), value.getTelefon(), value.getCui().strip(), value.isActiv()};
        if (id == 0) {
            inserts.execute("INSERT INTO STATIE(denumire,localitate,judet,strada,numar,telefon,cui,activ) VALUES(?,?,?,?,?,?,?,?)", fields);
        } else {
            jdbc.update("UPDATE STATIE SET denumire=?,localitate=?,judet=?,strada=?,numar=?,telefon=?,cui=?,activ=? WHERE id_statie=?",
                    fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7], id);
        }
    }

    // Q14: furnizorii sunt comuni tuturor statiilor; nu sunt creati de casier sau manager.
    public TabelResponse suppliers() {
        return tables.query("""
                SELECT id_furnizor AS id, denumire, cui, telefon, email, localitate, judet, strada, numar, activ
                FROM FURNIZOR ORDER BY activ DESC, denumire, id_furnizor
                """, new String[]{"ID", "Furnizor", "CUI", "Telefon", "Email", "Localitate", "Județ", "Stradă", "Număr", "Activ"});
    }

    // Returneaza daca CUI-ul apartine deja altui furnizor.
    public boolean duplicateSupplier(long id, String cui) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM FURNIZOR WHERE cui=? AND id_furnizor<>?", Long.class, cui.strip(), id) > 0;
    }

    // Salveaza datele furnizorului pastrand legaturile cu comenzile vechi.
    public void saveSupplier(long id, AdminRequest.Furnizor value) {
        Object[] fields = {value.getDenumire().strip(), value.getCui().strip(), value.getTelefon(), value.getEmail(),
                value.getLocalitate().strip(), value.getJudet().strip(), value.getStrada(), value.getNumar(), value.isActiv()};
        if (id == 0) {
            inserts.execute("INSERT INTO FURNIZOR(denumire,cui,telefon,email,localitate,judet,strada,numar,activ) VALUES(?,?,?,?,?,?,?,?,?)", fields);
        } else {
            jdbc.update("UPDATE FURNIZOR SET denumire=?,cui=?,telefon=?,email=?,localitate=?,judet=?,strada=?,numar=?,activ=? WHERE id_furnizor=?",
                    fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7], fields[8], id);
        }
    }

    // Q15: tipurile de carburant, adaosul si TVA-ul administrate exclusiv de admin.
    public TabelResponse fuels() {
        return tables.query("""
                SELECT id_tip_carburant AS id, denumire, cod, adaos_procent AS adaos, tva_procent AS tva, activ
                FROM TIP_CARBURANT ORDER BY activ DESC, denumire
                """, new String[]{"ID", "Carburant", "Cod", "Adaos %", "TVA %", "Activ"});
    }

    // Previne un cod sau o denumire duplicata inainte de scriere.
    public boolean duplicateFuel(long id, String name, String code) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM TIP_CARBURANT WHERE (denumire=? OR cod=?) AND id_tip_carburant<>?",
                Long.class, name.strip(), code.strip(), id) > 0;
    }

    // Modifica numai tipul si procentele curente; preturile aplicate vanzarilor raman inghetate.
    public void saveFuel(long id, AdminRequest.Carburant value) {
        if (id == 0) {
            inserts.execute("INSERT INTO TIP_CARBURANT(denumire,cod,adaos_procent,tva_procent,activ) VALUES(?,?,?,?,?)",
                    value.getDenumire().strip(), value.getCod().strip(), value.getAdaos(), value.getTva(), value.isActiv());
        } else {
            jdbc.update("UPDATE TIP_CARBURANT SET denumire=?,cod=?,adaos_procent=?,tva_procent=?,activ=? WHERE id_tip_carburant=?",
                    value.getDenumire().strip(), value.getCod().strip(), value.getAdaos(), value.getTva(), value.isActiv(), id);
        }
    }

    // Q20: tipurile de conector si curentul lor, separat de echipamentele unei statii.
    public TabelResponse connectorTypes() {
        return tables.query("SELECT id_tip_conector AS id, denumire, curent, activ FROM TIP_CONECTOR ORDER BY activ DESC,denumire",
                new String[]{"ID", "Tip conector", "Curent", "Activ"});
    }

    // Salveaza tipul unui conector; dezactivarea nu sterge conectorii sau incarcările vechi.
    public void saveConnectorType(long id, AdminRequest.TipConector value) {
        if (id == 0) {
            inserts.execute("INSERT INTO TIP_CONECTOR(denumire,curent,activ) VALUES(?,?,?)", value.getDenumire().strip(), value.getCurent(), value.isActiv());
        } else {
            jdbc.update("UPDATE TIP_CONECTOR SET denumire=?,curent=?,activ=? WHERE id_tip_conector=?", value.getDenumire().strip(), value.getCurent(), value.isActiv(), id);
        }
    }

    // Returneaza optiunile formularelor; referintele la echipamente raman in statia selectata.
    public AdminOptions options(Long stationId) {
        return new AdminOptions(
                choices("SELECT id_statie AS id, CONCAT(denumire,CASE WHEN activ THEN '' ELSE ' (inactiva)' END) AS nume FROM STATIE ORDER BY denumire"),
                choices("SELECT id_tip_carburant AS id, CONCAT(denumire,CASE WHEN activ THEN '' ELSE ' (inactiv)' END) AS nume FROM TIP_CARBURANT ORDER BY activ DESC,denumire"),
                choices("SELECT id_tip_conector AS id, CONCAT(denumire,' · ',curent,CASE WHEN activ THEN '' ELSE ' (inactiv)' END) AS nume FROM TIP_CONECTOR ORDER BY activ DESC,denumire"),
                choices("SELECT id_pompa AS id, CONCAT('Pompa ',numar) AS nume FROM POMPA WHERE id_statie=? ORDER BY numar", stationId),
                choices("SELECT r.id_rezervor AS id,CONCAT('R',r.numar,' · ',t.denumire) AS nume FROM REZERVOR r JOIN TIP_CARBURANT t ON t.id_tip_carburant=r.id_tip_carburant WHERE r.id_statie=? ORDER BY r.numar", stationId),
                choices("SELECT id_statie_ev AS id,CONCAT('Statie EV ',numar) AS nume FROM STATIE_EV WHERE id_statie=? ORDER BY numar", stationId));
    }

    // Spring mapeaza listele mici de ID si denumire folosite numai de formulare.
    private List<AdminOptions.Optiune> choices(String sql, Object... parameters) {
        return jdbc.query(sql, new DataClassRowMapper<>(AdminOptions.Optiune.class), parameters);
    }

    // Verifica existenta unei statii pentru datele conturilor.
    public boolean stationExists(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM STATIE WHERE id_statie=?", Long.class, id) > 0;
    }

    // Verifica un ID de catalog prin SQL fix, pentru a refuza editarile unor randuri inexistente.
    public boolean exists(String type, long id) {
        String sql = switch (type) {
            case "furnizori" -> "SELECT COUNT(*) FROM FURNIZOR WHERE id_furnizor=?";
            case "carburanti" -> "SELECT COUNT(*) FROM TIP_CARBURANT WHERE id_tip_carburant=?";
            case "tipuri-conector" -> "SELECT COUNT(*) FROM TIP_CONECTOR WHERE id_tip_conector=?";
            default -> null;
        };
        return sql != null && jdbc.queryForObject(sql, Long.class, id) > 0;
    }
}
