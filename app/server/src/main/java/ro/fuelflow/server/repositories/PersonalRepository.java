package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;

// Q02 si scrierile conturilor; hash-urile parolelor nu sunt returnate catre client.
@Repository
public class PersonalRepository {

    private final JdbcTemplate jdbc;
    private final SqlTabel tables;
    private final SqlInsert inserts;

    // Spring injecteaza accesul SQL, conversia de prezentare si cheile generate.
    public PersonalRepository(JdbcTemplate jdbc, SqlTabel tables, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.tables = tables;
        this.inserts = inserts;
    }

    // Returneaza angajatii unei statii sau ai retelei; datele de autentificare raman pe server.
    public TabelResponse list(Long stationId) {
        return tables.query("""
                SELECT a.id_angajat AS id,a.id_statie AS statieId,COALESCE(s.denumire,'Retea') AS statie,
                       a.functie,a.nume,a.prenume,a.cnp,a.telefon,a.email,a.data_angajare AS dataAngajare,
                       a.utilizator,a.activ
                FROM ANGAJAT a LEFT JOIN STATIE s ON s.id_statie=a.id_statie
                WHERE (? IS NULL OR a.id_statie=?)
                ORDER BY a.activ DESC,statie,a.functie,a.nume,a.prenume
                """, new String[]{"ID", "ID stație", "Stație", "Funcție", "Nume", "Prenume", "CNP", "Telefon", "Email", "Angajare", "Utilizator", "Activ"}, stationId, stationId);
    }

    // Returneaza daca utilizatorul sau CNP-ul este deja folosit de alt cont.
    public boolean duplicate(long id, String username, String cnp) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ANGAJAT WHERE (utilizator=? OR cnp=?) AND id_angajat<>?",
                Long.class, username.strip(), cnp, id) > 0;
    }

    // Blocheaza contul editat si returneaza functia lui, sau null daca ID-ul nu exista.
    public String lockRole(long id) {
        var rows = jdbc.queryForList("SELECT functie FROM ANGAJAT WHERE id_angajat=? FOR UPDATE", String.class, id);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    // Blocheaza administratorii activi pentru a evita dezactivarea simultana a ultimelor conturi.
    public long lockAdmins() {
        return jdbc.queryForList("SELECT id_angajat FROM ANGAJAT WHERE functie='admin' AND activ=TRUE ORDER BY id_angajat FOR UPDATE", Long.class).size();
    }

    // Un administrator deja inactiv nu trebuie confundat cu ultimul cont activ al retelei.
    public boolean activeAdmin(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ANGAJAT WHERE id_angajat=? AND functie='admin' AND activ=TRUE", Long.class, id) > 0;
    }

    // Verifica statia asignata unui cont; un cont activ trebuie sa lucreze intr-o statie activa.
    public boolean stationExists(long id, boolean active) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM STATIE WHERE id_statie=? AND (?=FALSE OR activ=TRUE)", Long.class, id, active) > 0;
    }

    // Creeaza contul cu hash BCrypt sau pastreaza parola veche daca editarea nu o schimba.
    public void save(long id, AdminRequest.Angajat value, String passwordHash) {
        Object[] fields = {value.getStatieId(), value.getFunctie(), value.getNume().strip(), value.getPrenume().strip(),
                value.getCnp(), value.getTelefon(), value.getEmail(), value.getDataAngajare(), value.getUtilizator().strip(), value.isActiv()};
        if (id == 0) {
            inserts.execute("""
                    INSERT INTO ANGAJAT(id_statie,functie,nume,prenume,cnp,telefon,email,data_angajare,utilizator,activ,parola_hash)
                    VALUES(?,?,?,?,?,?,?,?,?,?,?)
                    """, fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7], fields[8], fields[9], passwordHash);
        } else {
            jdbc.update("""
                    UPDATE ANGAJAT SET id_statie=?,functie=?,nume=?,prenume=?,cnp=?,telefon=?,email=?,data_angajare=?,
                    utilizator=?,activ=?,parola_hash=COALESCE(?,parola_hash) WHERE id_angajat=?
                    """, fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7], fields[8], fields[9], passwordHash, id);
        }
    }
}
