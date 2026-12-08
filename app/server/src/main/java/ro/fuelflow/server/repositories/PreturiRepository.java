package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;

import java.time.LocalDate;

// Q06/Q09/Q11/Q21 pentru preturi si achizitii; scrierile folosesc numai procedurile P01/P02 existente.
@Repository
public class PreturiRepository {

    private final JdbcTemplate jdbc;
    private final SqlTabel tables;

    // Spring injecteaza JDBC si conversia datelor consultabile in tabele.
    public PreturiRepository(JdbcTemplate jdbc, SqlTabel tables) {
        this.jdbc = jdbc;
        this.tables = tables;
    }

    // Q06: tarifele aplicabile astazi in statia selectata.
    public TabelResponse current(long stationId) {
        return tables.query("""
                SELECT 'CARBURANT' AS tip,t.denumire AS produs,'l' AS unitate,p.pret AS pret,t.tva_procent AS tva,p.data_inceput AS inceput
                FROM PRET_CARBURANT p JOIN TIP_CARBURANT t ON t.id_tip_carburant=p.id_tip_carburant
                WHERE p.id_statie=? AND t.activ=TRUE AND p.data_inceput<=CURRENT_DATE
                  AND (p.data_sfarsit IS NULL OR p.data_sfarsit>=CURRENT_DATE)
                UNION ALL
                SELECT 'EV','Incarcare EV','kWh',p.pret_kwh,p.tva_procent,p.data_inceput
                FROM PRET_EV p WHERE p.id_statie=? AND p.data_inceput<=CURRENT_DATE
                  AND (p.data_sfarsit IS NULL OR p.data_sfarsit>=CURRENT_DATE)
                ORDER BY tip,produs
                """, new String[]{"Tip", "Produs", "Unitate", "Preț", "TVA %", "Din data"}, stationId, stationId);
    }

    // Q21: istoricul complet, inclusiv perioadele programate pentru viitor.
    public TabelResponse history(long stationId) {
        return tables.query("""
                SELECT 'CARBURANT' AS tip,p.id_pret AS id,t.denumire AS produs,p.pret AS pret,
                       NULL AS cost,NULL AS adaos,NULL AS tva,p.data_inceput AS inceput,p.data_sfarsit AS sfarsit
                FROM PRET_CARBURANT p JOIN TIP_CARBURANT t ON t.id_tip_carburant=p.id_tip_carburant WHERE p.id_statie=?
                UNION ALL
                SELECT 'EV',p.id_pret_ev,'Incarcare EV',p.pret_kwh,p.cost_kwh,p.adaos_procent,p.tva_procent,p.data_inceput,p.data_sfarsit
                FROM PRET_EV p WHERE p.id_statie=?
                ORDER BY inceput DESC,tip,produs
                """, new String[]{"Tip", "ID", "Produs", "Preț", "Cost", "Adaos %", "TVA %", "Din data", "Până la"}, stationId, stationId);
    }

    // Q11: ultima factura pe carburant si pretul sugerat, fara a confirma automat tariful.
    public TabelResponse suggested(long stationId) {
        return tables.query("""
                SELECT lc.id_tip_carburant AS carburantId,t.denumire AS produs,l.data_livrare AS data,
                       ll.pret_achizitie AS cost,t.adaos_procent AS adaos,t.tva_procent AS tva,
                       ROUND(ll.pret_achizitie*(1+t.adaos_procent/100)*(1+t.tva_procent/100),2) AS pretSugerat
                FROM LINIE_LIVRARE ll JOIN LIVRARE l ON l.id_livrare=ll.id_livrare
                JOIN COMANDA c ON c.id_comanda=l.id_comanda
                JOIN LINIE_COMANDA lc ON lc.id_linie_comanda=ll.id_linie_comanda
                JOIN TIP_CARBURANT t ON t.id_tip_carburant=lc.id_tip_carburant
                WHERE c.id_statie=? AND t.activ=TRUE AND NOT EXISTS (
                    SELECT 1 FROM LINIE_LIVRARE ll2 JOIN LIVRARE l2 ON l2.id_livrare=ll2.id_livrare
                    JOIN COMANDA c2 ON c2.id_comanda=l2.id_comanda
                    JOIN LINIE_COMANDA lc2 ON lc2.id_linie_comanda=ll2.id_linie_comanda
                    WHERE c2.id_statie=c.id_statie AND lc2.id_tip_carburant=lc.id_tip_carburant
                      AND (l2.data_livrare,l2.id_livrare,ll2.id_linie_livrare)>(l.data_livrare,l.id_livrare,ll.id_linie_livrare)
                ) ORDER BY t.denumire
                """, new String[]{"ID carburant", "Carburant", "Ultima livrare", "Cost/l", "Adaos %", "TVA %", "Preț sugerat"}, stationId);
    }

    // Q09: costurile de achizitie din facturi, separate de preturile de vanzare.
    public TabelResponse purchases(long stationId) {
        return tables.query("""
                SELECT l.id_livrare AS id,l.data_livrare AS data,f.denumire AS furnizor,t.denumire AS produs,
                       ll.cantitate_primita AS cantitate,ll.pret_achizitie AS cost,l.nr_factura AS factura
                FROM LINIE_LIVRARE ll JOIN LIVRARE l ON l.id_livrare=ll.id_livrare JOIN COMANDA c ON c.id_comanda=l.id_comanda
                JOIN FURNIZOR f ON f.id_furnizor=c.id_furnizor JOIN LINIE_COMANDA lc ON lc.id_linie_comanda=ll.id_linie_comanda
                JOIN TIP_CARBURANT t ON t.id_tip_carburant=lc.id_tip_carburant
                WHERE c.id_statie=? ORDER BY l.data_livrare DESC,l.id_livrare DESC,ll.id_linie_livrare
                """, new String[]{"Livrare", "Data", "Furnizor", "Carburant", "Cantitate, l", "Cost/l", "Factură"}, stationId);
    }

    // Returneaza inceputul celei mai recente perioade pentru verificarea cronologiei.
    public LocalDate lastDate(long stationId, Long fuelId) {
        return fuelId == null
                ? jdbc.queryForObject("SELECT MAX(data_inceput) FROM PRET_EV WHERE id_statie=?", LocalDate.class, stationId)
                : jdbc.queryForObject("SELECT MAX(data_inceput) FROM PRET_CARBURANT WHERE id_statie=? AND id_tip_carburant=?", LocalDate.class, stationId, fuelId);
    }

    // Executa exact P01 sau P02; nu exista INSERT/UPDATE direct in tabelele de preturi.
    public void change(long stationId, AdminRequest.Pret request) {
        if ("CARBURANT".equals(request.getTip())) {
            jdbc.update("CALL sp_seteaza_pret_carb(?,?,?,?)", stationId, request.getCarburantId(), request.getPret(), request.getInceput());
        } else {
            jdbc.update("CALL sp_seteaza_pret_ev(?,?,?,?,?,?)", stationId, request.getCost(), request.getAdaos(), request.getTva(), request.getPret(), request.getInceput());
        }
    }
}
