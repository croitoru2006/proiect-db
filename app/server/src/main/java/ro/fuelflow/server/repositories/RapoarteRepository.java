package ro.fuelflow.server.repositories;

import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.admin.TabelResponse;

import java.time.LocalDate;

// Q10/Q12/Q22-Q25 si V05, filtrate parametrizat dupa statie si interval inclusiv.
@Repository
public class RapoarteRepository {

    private final SqlTabel tables;

    // Spring injecteaza conversia comuna a rezultatelor SELECT, fara generare dinamica de SQL.
    public RapoarteRepository(SqlTabel tables) {
        this.tables = tables;
    }

    // Q10: vanzarile valide pe zi, statie si produs, cu cantitatile separate pe unitati.
    public TabelResponse sales(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                        SELECT DATE(v.data_ora) AS zi,s.denumire AS statie,v.produs,v.unitate,COUNT(*) AS vanzari,
                               SUM(v.cantitate) AS cantitate,SUM(v.valoare) AS total,
                               SUM(v.baza_impozabila) AS baza,SUM(v.valoare_tva) AS tva
                        FROM v_bon_complet v JOIN STATIE s ON s.id_statie=v.id_statie
                        WHERE (? IS NULL OR v.id_statie=?) AND v.data_ora>=? AND v.data_ora<?
                        GROUP BY DATE(v.data_ora),v.id_statie,s.denumire,v.tip,v.produs,v.unitate
                        ORDER BY zi DESC,statie,v.produs
                        """, new String[]{"Zi", "Stație", "Produs", "Unitate", "Vânzări", "Cantitate", "Total", "Bază", "TVA"},
                station, station, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Q12: activitatea angajatilor din interval; platile mixte nu dubleaza bonurile.
    public TabelResponse activity(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                        SELECT DATE(b.data_ora) AS zi,s.denumire AS statie,CONCAT(a.nume,' ',a.prenume) AS angajat,
                               COUNT(*) AS bonuri,COALESCE(SUM(p.total),0) AS total
                        FROM BON b JOIN STATIE s ON s.id_statie=b.id_statie JOIN ANGAJAT a ON a.id_angajat=b.id_angajat
                        LEFT JOIN (SELECT id_bon,SUM(suma) AS total FROM TRANZACTIE GROUP BY id_bon) p ON p.id_bon=b.id_bon
                        WHERE b.stare='valid' AND (? IS NULL OR b.id_statie=?) AND b.data_ora>=? AND b.data_ora<?
                        GROUP BY DATE(b.data_ora),b.id_statie,s.denumire,a.id_angajat,a.nume,a.prenume ORDER BY zi DESC,statie,angajat
                        """, new String[]{"Zi", "Stație", "Angajat", "Bonuri", "Încasări"},
                station, station, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Q23: istoricul include bonurile anulate, marcate separat fata de totalurile financiare valide.
    public TabelResponse receipts(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                        SELECT b.id_bon AS id,s.denumire AS statie,b.numar_bon AS numar,b.data_ora AS data,
                               CONCAT(a.nume,' ',a.prenume) AS angajat,b.stare,
                               COALESCE(SUM(CASE WHEN t.metoda='numerar' THEN t.suma ELSE 0 END),0) AS numerar,
                               COALESCE(SUM(CASE WHEN t.metoda='card' THEN t.suma ELSE 0 END),0) AS card,
                               COALESCE(SUM(t.suma),0) AS total
                        FROM BON b JOIN STATIE s ON s.id_statie=b.id_statie JOIN ANGAJAT a ON a.id_angajat=b.id_angajat
                        LEFT JOIN TRANZACTIE t ON t.id_bon=b.id_bon
                        WHERE (? IS NULL OR b.id_statie=?) AND b.data_ora>=? AND b.data_ora<?
                        GROUP BY b.id_bon ORDER BY b.data_ora DESC,b.id_bon DESC
                        """, new String[]{"ID", "Stație", "Bon", "Data", "Angajat", "Stare", "Numerar", "Card", "Total înregistrat"},
                station, station, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Q25: tranzactiile sunt consultabile individual, cu starea bonului caruia ii apartin.
    public TabelResponse payments(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                        SELECT t.id_tranzactie AS id,s.denumire AS statie,b.numar_bon AS bon,b.data_ora AS data,
                               b.stare,t.metoda,t.suma
                        FROM TRANZACTIE t JOIN BON b ON b.id_bon=t.id_bon JOIN STATIE s ON s.id_statie=b.id_statie
                        WHERE (? IS NULL OR b.id_statie=?) AND b.data_ora>=? AND b.data_ora<?
                        ORDER BY b.data_ora DESC,b.id_bon DESC,t.id_tranzactie
                        """, new String[]{"ID", "Stație", "Bon", "Data", "Stare bon", "Metodă", "Sumă"},
                station, station, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    // Q22: descarcarile reale, cu factura, rezervor si cost, fara dublarea antetelor de livrare.
    public TabelResponse deliveries(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                SELECT l.id_livrare AS id,s.denumire AS statie,l.id_comanda AS comanda,l.data_livrare AS data,
                       f.denumire AS furnizor,l.nr_aviz AS aviz,l.nr_factura AS factura,r.numar AS rezervor,
                       t.denumire AS produs,ll.cantitate_primita AS cantitate,ll.pret_achizitie AS cost,
                       ROUND(ll.cantitate_primita*ll.pret_achizitie,2) AS valoare
                FROM LIVRARE l JOIN COMANDA c ON c.id_comanda=l.id_comanda JOIN STATIE s ON s.id_statie=c.id_statie
                JOIN FURNIZOR f ON f.id_furnizor=c.id_furnizor JOIN LINIE_LIVRARE ll ON ll.id_livrare=l.id_livrare
                JOIN REZERVOR r ON r.id_rezervor=ll.id_rezervor JOIN LINIE_COMANDA lc ON lc.id_linie_comanda=ll.id_linie_comanda
                JOIN TIP_CARBURANT t ON t.id_tip_carburant=lc.id_tip_carburant
                WHERE (? IS NULL OR c.id_statie=?) AND l.data_livrare>=? AND l.data_livrare<=?
                ORDER BY l.data_livrare DESC,l.id_livrare DESC,ll.id_linie_livrare
                """, new String[]{"Livrare", "Stație", "Comandă", "Data", "Furnizor", "Aviz", "Factură", "Rezervor", "Carburant", "Cantitate, l", "Cost/l", "Valoare"}, station, station, from, to);
    }

    // V05/Q08: incidentele raportate in interval, cu plata separata de starea administrativa.
    public TabelResponse incidents(Long station, LocalDate from, LocalDate to) {
        return tables.query("""
                        SELECT v.id_incident AS id,s.denumire AS statie,v.data_ora AS data,v.angajat,v.nr_inmatriculare AS inmatriculare,
                               v.produs,v.valoare_datorata AS valoare,v.stare,v.stare_vanzare AS plata,v.descriere
                        FROM v_incidente v JOIN STATIE s ON s.id_statie=v.id_statie
                        WHERE (? IS NULL OR v.id_statie=?) AND v.data_ora>=? AND v.data_ora<? ORDER BY v.data_ora DESC,v.id_incident DESC
                        """, new String[]{"ID", "Stație", "Data", "Angajat", "Înmatriculare", "Produs", "Valoare", "Stare", "Plată", "Descriere"},
                station, station, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }
}
