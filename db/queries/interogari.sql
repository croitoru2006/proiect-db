

-- Q01. Conturile angajatilor activi care se pot autentifica.
SELECT a.id_angajat, a.utilizator, a.parola_hash, UPPER(a.functie) AS rol, a.id_statie
FROM ANGAJAT a
LEFT JOIN STATIE s ON s.id_statie = a.id_statie
WHERE a.activ = TRUE AND (a.functie = 'admin' OR s.activ = TRUE)
ORDER BY a.utilizator;

-- Q02. Lista angajatilor pentru admin.
SELECT a.id_angajat, a.id_statie, s.denumire AS statie, a.functie,
       a.nume, a.prenume, a.cnp, a.utilizator, a.telefon, a.email, a.data_angajare, a.activ
FROM ANGAJAT a
LEFT JOIN STATIE s ON s.id_statie = a.id_statie
ORDER BY a.activ DESC, s.denumire, a.functie, a.nume, a.prenume;

-- Q03. Bonurile valide, totalul si suma platita.
SELECT b.id_bon, b.id_statie, b.numar_bon, b.data_ora,
       CONCAT(a.nume, ' ', a.prenume) AS angajat,
       COALESCE(l.total_bon, 0) AS total_bon,
       COALESCE(l.baza_impozabila, 0) AS baza_impozabila,
       COALESCE(l.tva, 0) AS tva,
       COALESCE(p.total_platit, 0) AS total_platit,
       COALESCE(l.total_bon, 0) - COALESCE(p.total_platit, 0) AS diferenta
FROM BON b
JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
LEFT JOIN (
    SELECT id_bon, SUM(valoare) AS total_bon,
           SUM(baza_impozabila) AS baza_impozabila, SUM(valoare_tva) AS tva
    FROM v_bon_complet GROUP BY id_bon
) l ON l.id_bon = b.id_bon
LEFT JOIN (
    SELECT id_bon, SUM(suma) AS total_platit FROM TRANZACTIE GROUP BY id_bon
) p ON p.id_bon = b.id_bon
WHERE b.stare = 'valid'
ORDER BY b.data_ora DESC, b.id_bon DESC;

-- Q04. Alimentarile si incarcarile care pot fi incasate.
SELECT tip, id_vanzare, id_statie, numar_echipament, numar_duza, produs,
       cantitate, unitate, pret_unitar, valoare, data_ora, stare, id_incident
FROM v_vanzari
WHERE stare IN ('neplatita', 'incident')
ORDER BY data_ora, tip, id_vanzare;

-- Q05. Stocurile rezervoarelor si alertele de nivel minim.
SELECT * FROM v_stoc_rezervoare
WHERE statie_activa = TRUE
ORDER BY alerta DESC, denumire_statie, numar;

-- Q06. Preturile valabile azi, pentru carburant si EV.
SELECT 'CARBURANT' AS tip, pc.id_statie, pc.id_tip_carburant,
       tc.denumire AS produs, pc.pret AS pret_unitar, tc.tva_procent, pc.data_inceput
FROM PRET_CARBURANT pc
JOIN STATIE s ON s.id_statie = pc.id_statie
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = pc.id_tip_carburant
WHERE s.activ = TRUE AND tc.activ = TRUE
  AND pc.data_inceput <= CURRENT_DATE()
  AND (pc.data_sfarsit IS NULL OR pc.data_sfarsit >= CURRENT_DATE())
UNION ALL
SELECT 'EV', pe.id_statie, NULL, 'Incarcare EV', pe.pret_kwh, pe.tva_procent, pe.data_inceput
FROM PRET_EV pe
JOIN STATIE s ON s.id_statie = pe.id_statie
WHERE s.activ = TRUE
  AND pe.data_inceput <= CURRENT_DATE()
  AND (pe.data_sfarsit IS NULL OR pe.data_sfarsit >= CURRENT_DATE())
ORDER BY id_statie, tip, id_tip_carburant;

-- Q07. Liniile comenzilor care nu sunt inca livrate complet.
SELECT * FROM v_comenzi_linii
WHERE stare = 'plasata'
ORDER BY data_comanda, id_comanda, id_linie_comanda;

-- Q08. Incidentele de neplata care nu sunt rezolvate.
SELECT * FROM v_incidente
WHERE incident_activ = TRUE
ORDER BY data_ora DESC, id_incident DESC;

-- Q09. Achizitiile de carburant, de la cele mai recente.
SELECT c.id_statie, lc.id_tip_carburant, tc.denumire,
       l.data_livrare, ll.pret_achizitie, tc.adaos_procent, tc.tva_procent
FROM LINIE_LIVRARE ll
JOIN LIVRARE l ON l.id_livrare = ll.id_livrare
JOIN COMANDA c ON c.id_comanda = l.id_comanda
JOIN LINIE_COMANDA lc ON lc.id_linie_comanda = ll.id_linie_comanda
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = lc.id_tip_carburant
ORDER BY l.data_livrare DESC, l.id_livrare DESC, ll.id_linie_livrare DESC;

-- Q10. Vanzarile incasate pe zi, statie si produs.
SELECT b.id_statie, s.denumire AS statie, DATE(b.data_ora) AS zi,
       l.tip, l.id_tip_carburant, l.produs, l.unitate,
       SUM(l.cantitate) AS cantitate, SUM(l.valoare) AS total,
       SUM(l.baza_impozabila) AS baza_impozabila, SUM(l.valoare_tva) AS tva
FROM BON b
JOIN STATIE s ON s.id_statie = b.id_statie
JOIN v_bon_complet l ON l.id_bon = b.id_bon
GROUP BY b.id_statie, s.denumire, DATE(b.data_ora), l.tip, l.id_tip_carburant, l.produs, l.unitate
ORDER BY zi DESC, statie, l.tip, l.produs;

-- Q11. Ultima achizitie pe statie si carburant, cu pretul sugerat.
SELECT c.id_statie, s.denumire AS statie, lc.id_tip_carburant, tc.denumire AS carburant,
       l.data_livrare, ll.id_linie_livrare, ll.pret_achizitie, tc.adaos_procent, tc.tva_procent,
       ROUND(ll.pret_achizitie * (1 + tc.adaos_procent / 100)
             * (1 + tc.tva_procent / 100), 2) AS pret_sugerat
FROM LINIE_LIVRARE ll
JOIN LIVRARE l ON l.id_livrare = ll.id_livrare
JOIN COMANDA c ON c.id_comanda = l.id_comanda
JOIN STATIE s ON s.id_statie = c.id_statie
JOIN LINIE_COMANDA lc ON lc.id_linie_comanda = ll.id_linie_comanda
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = lc.id_tip_carburant
WHERE s.activ = TRUE AND tc.activ = TRUE
  AND NOT EXISTS (
      SELECT 1
      FROM LINIE_LIVRARE ll2
      JOIN LIVRARE l2 ON l2.id_livrare = ll2.id_livrare
      JOIN COMANDA c2 ON c2.id_comanda = l2.id_comanda
      JOIN LINIE_COMANDA lc2 ON lc2.id_linie_comanda = ll2.id_linie_comanda
      WHERE c2.id_statie = c.id_statie AND lc2.id_tip_carburant = lc.id_tip_carburant
        AND (l2.data_livrare, l2.id_livrare, ll2.id_linie_livrare)
            > (l.data_livrare, l.id_livrare, ll.id_linie_livrare)
  )
ORDER BY s.denumire, tc.denumire, c.id_statie, lc.id_tip_carburant;

-- Q12. Activitatea angajatilor pe zi si statie.
SELECT b.id_statie, s.denumire AS statie, b.id_angajat,
       CONCAT(a.nume, ' ', a.prenume) AS angajat, DATE(b.data_ora) AS zi,
       COUNT(*) AS numar_bonuri, COALESCE(SUM(l.total_bon), 0) AS total_vanzari,
       COALESCE(SUM(l.baza_impozabila), 0) AS baza_impozabila,
       COALESCE(SUM(l.tva), 0) AS tva
FROM BON b
JOIN STATIE s ON s.id_statie = b.id_statie
JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
LEFT JOIN (
    SELECT id_bon, SUM(valoare) AS total_bon,
           SUM(baza_impozabila) AS baza_impozabila, SUM(valoare_tva) AS tva
    FROM v_bon_complet GROUP BY id_bon
) l ON l.id_bon = b.id_bon
WHERE b.stare = 'valid'
GROUP BY b.id_statie, s.denumire, b.id_angajat, a.nume, a.prenume, DATE(b.data_ora)
ORDER BY zi DESC, statie, a.nume, a.prenume, b.id_angajat;

-- Q13. Lista statiilor pentru administrare.
SELECT id_statie, denumire, localitate, judet, strada, numar, telefon, cui, activ
FROM STATIE
ORDER BY activ DESC, denumire, id_statie;

-- Q14. Lista furnizorilor pentru administrare si aprovizionare.
SELECT id_furnizor, denumire, cui, telefon, email, localitate, judet, strada, numar, activ
FROM FURNIZOR
ORDER BY activ DESC, denumire, id_furnizor;

-- Q15. Tipurile de carburant, adaosul si TVA-ul.
SELECT id_tip_carburant, cod, denumire, adaos_procent, tva_procent, activ
FROM TIP_CARBURANT
ORDER BY activ DESC, denumire, id_tip_carburant;

-- Q16. Pompele si statiile de care apartin.
SELECT p.id_pompa, p.id_statie, s.denumire AS statie, s.activ AS statie_activa,
       p.numar, p.activ
FROM POMPA p
JOIN STATIE s ON s.id_statie = p.id_statie
ORDER BY s.denumire, p.numar, p.id_pompa;

-- Q17. Duzele, pompele si rezervoarele asociate.
SELECT d.id_duza, p.id_statie, s.denumire AS statie, p.id_pompa, p.numar AS numar_pompa,
       d.numar AS numar_duza, d.id_rezervor, r.numar AS numar_rezervor,
       r.id_statie AS id_statie_rezervor, r.id_tip_carburant, tc.denumire AS carburant,
       r.stoc_curent, tc.activ AS carburant_activ,
       d.activ, p.activ AS pompa_activa, s.activ AS statie_activa
FROM DUZA d
JOIN POMPA p ON p.id_pompa = d.id_pompa
JOIN STATIE s ON s.id_statie = p.id_statie
JOIN REZERVOR r ON r.id_rezervor = d.id_rezervor
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = r.id_tip_carburant
ORDER BY s.denumire, p.numar, d.numar, d.id_duza;

-- Q18. Echipamentele EV si statiile de care apartin.
SELECT se.id_statie_ev, se.id_statie, s.denumire AS statie,
       se.numar, se.activ, s.activ AS statie_activa
FROM STATIE_EV se
JOIN STATIE s ON s.id_statie = se.id_statie
ORDER BY s.denumire, se.numar, se.id_statie_ev;

-- Q19. Conectorii EV, tipurile si starea de ocupare.
SELECT c.id_conector, se.id_statie, s.denumire AS statie,
       se.id_statie_ev, se.numar AS numar_statie_ev, c.numar AS numar_conector,
       c.id_tip_conector, tc.denumire AS tip_conector, tc.curent, c.putere_kw,
       c.activ, se.activ AS statie_ev_activa, s.activ AS statie_activa, tc.activ AS tip_activ,
       inc_curenta.id_incarcare, inc_curenta.data_ora_start, inc_curenta.kwh,
       inc_curenta.pret_kwh AS pret_sesiune, inc_curenta.tva_procent AS tva_sesiune,
       inc_curenta.id_incarcare IS NOT NULL AS ocupat
FROM CONECTOR c
JOIN STATIE_EV se ON se.id_statie_ev = c.id_statie_ev
JOIN STATIE s ON s.id_statie = se.id_statie
JOIN TIP_CONECTOR tc ON tc.id_tip_conector = c.id_tip_conector
LEFT JOIN INCARCARE_EV inc_curenta ON inc_curenta.id_conector = c.id_conector
    AND inc_curenta.data_ora_sfarsit IS NULL
ORDER BY s.denumire, se.numar, c.numar, c.id_conector;

-- Q20. Tipurile de conectori EV.
SELECT id_tip_conector, denumire, curent, activ
FROM TIP_CONECTOR
ORDER BY activ DESC, denumire, id_tip_conector;

-- Q21. Istoricul preturilor de carburant si EV.
SELECT 'CARBURANT' AS tip, pc.id_pret, pc.id_statie, s.denumire AS statie,
       pc.id_tip_carburant, tc.denumire AS produs, 'l' AS unitate, pc.pret AS pret_unitar,
       NULL AS cost_unitar, NULL AS adaos_procent, NULL AS tva_procent,
       pc.data_inceput, pc.data_sfarsit
FROM PRET_CARBURANT pc
JOIN STATIE s ON s.id_statie = pc.id_statie
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = pc.id_tip_carburant
UNION ALL
SELECT 'EV', pe.id_pret_ev, pe.id_statie, s.denumire,
       NULL, 'Incarcare EV', 'kWh', pe.pret_kwh,
       pe.cost_kwh, pe.adaos_procent, pe.tva_procent,
       pe.data_inceput, pe.data_sfarsit
FROM PRET_EV pe
JOIN STATIE s ON s.id_statie = pe.id_statie
ORDER BY id_statie, tip, id_tip_carburant, data_inceput DESC, id_pret DESC;

-- Q22. Istoricul livrarilor si al descarcarilor in rezervoare.
SELECT l.id_livrare, l.id_comanda, c.id_statie, s.denumire AS statie,
       f.denumire AS furnizor, l.data_livrare, l.nr_aviz, l.nr_factura,
       ll.id_linie_livrare, ll.id_linie_comanda, ll.id_rezervor, r.numar AS numar_rezervor,
       lc.id_tip_carburant, tc.denumire AS carburant, ll.cantitate_primita, ll.pret_achizitie,
       ROUND(ll.cantitate_primita * ll.pret_achizitie, 2) AS valoare_achizitie
FROM LIVRARE l
JOIN COMANDA c ON c.id_comanda = l.id_comanda
JOIN STATIE s ON s.id_statie = c.id_statie
JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
LEFT JOIN LINIE_LIVRARE ll ON ll.id_livrare = l.id_livrare
LEFT JOIN LINIE_COMANDA lc ON lc.id_linie_comanda = ll.id_linie_comanda
LEFT JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = lc.id_tip_carburant
LEFT JOIN REZERVOR r ON r.id_rezervor = ll.id_rezervor
ORDER BY l.data_livrare DESC, l.id_livrare DESC, ll.id_linie_livrare;

-- Q23. Istoricul bonurilor valide si anulate, cu platile inregistrate.
SELECT b.id_bon, b.id_statie, s.denumire AS statie, b.numar_bon, b.data_ora, b.stare,
       b.id_angajat, CONCAT(a.nume, ' ', a.prenume) AS angajat,
       COALESCE(p.numerar, 0) AS numerar, COALESCE(p.card, 0) AS card,
       COALESCE(p.total_inregistrat, 0) AS total_inregistrat
FROM BON b
JOIN STATIE s ON s.id_statie = b.id_statie
JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
LEFT JOIN (
    SELECT id_bon, SUM(CASE WHEN metoda = 'numerar' THEN suma ELSE 0 END) AS numerar,
           SUM(CASE WHEN metoda = 'card' THEN suma ELSE 0 END) AS card,
           SUM(suma) AS total_inregistrat
    FROM TRANZACTIE GROUP BY id_bon
) p ON p.id_bon = b.id_bon
ORDER BY b.data_ora DESC, b.id_bon DESC;

-- Q24. Liniile bonurilor valide, pentru consultarea bonului.
SELECT * FROM v_bon_complet
ORDER BY data_ora DESC, id_bon DESC, tip, id_vanzare;

-- Q25. Detaliile platilor asociate bonurilor.
SELECT t.id_tranzactie, t.id_bon, b.id_statie, b.numar_bon,
       b.data_ora AS data_ora_bon, b.stare AS stare_bon, t.metoda, t.suma
FROM TRANZACTIE t
JOIN BON b ON b.id_bon = t.id_bon
ORDER BY b.data_ora DESC, b.id_bon DESC, t.id_tranzactie;
