

-- Q01. Conturile angajatilor activi care se pot autentifica.
SELECT a.id_angajat, a.utilizator, a.parola_hash, UPPER(a.functie) AS rol, a.id_statie
FROM ANGAJAT a
LEFT JOIN STATIE s ON s.id_statie = a.id_statie
WHERE a.activ = TRUE AND (a.functie = 'admin' OR s.activ = TRUE)
ORDER BY a.utilizator;

-- Q02. Lista angajatilor pentru admin.
SELECT a.id_angajat, a.id_statie, s.denumire AS statie, a.functie,
       a.nume, a.prenume, a.utilizator, a.telefon, a.email, a.data_angajare, a.activ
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
-- calculam separat liniile si platile, ca sa nu multiplicam sumele.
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
