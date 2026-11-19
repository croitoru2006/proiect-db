USE BENZINARII;

SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

-- V01. Alimentarile si incarcarile EV, cu valoarea si starea lor.
CREATE VIEW v_vanzari AS
SELECT 'ALIMENTARE' COLLATE utf8mb4_unicode_ci AS tip, al.id_alimentare AS id_vanzare,
       p.id_statie, p.numar AS numar_echipament, d.numar AS numar_duza,
       al.id_tip_carburant, tc.denumire AS produs, al.data_ora, al.id_bon,
       al.litri AS cantitate, 'l' AS unitate, al.pret_litru AS pret_unitar, al.tva_procent,
       ROUND(al.litri * al.pret_litru, 2) AS valoare, i.id_incident,
       CASE WHEN b.stare = 'valid' THEN 'platita'
            WHEN i.stare IN ('deschis', 'anuntata politia') THEN 'incident'
            WHEN i.stare = 'inchis' THEN 'inchisa'
            ELSE 'neplatita' END COLLATE utf8mb4_unicode_ci AS stare
FROM ALIMENTARE al
JOIN DUZA d ON d.id_duza = al.id_duza
JOIN POMPA p ON p.id_pompa = d.id_pompa
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = al.id_tip_carburant
LEFT JOIN BON b ON b.id_bon = al.id_bon
LEFT JOIN INCIDENT_NEPLATA i ON i.id_alimentare = al.id_alimentare
UNION ALL
SELECT 'INCARCARE_EV' COLLATE utf8mb4_unicode_ci, inc.id_incarcare,
       se.id_statie, se.numar, c.numar,
       NULL, 'Incarcare EV', inc.data_ora_start, inc.id_bon,
       inc.kwh, 'kWh', inc.pret_kwh, inc.tva_procent,
       ROUND(inc.kwh * inc.pret_kwh, 2), i.id_incident,
       CASE WHEN b.stare = 'valid' THEN 'platita'
            WHEN inc.data_ora_sfarsit IS NULL THEN 'in_desfasurare'
            WHEN i.stare IN ('deschis', 'anuntata politia') THEN 'incident'
            WHEN i.stare = 'inchis' THEN 'inchisa'
            ELSE 'neplatita' END COLLATE utf8mb4_unicode_ci
FROM INCARCARE_EV inc
JOIN CONECTOR c ON c.id_conector = inc.id_conector
JOIN STATIE_EV se ON se.id_statie_ev = c.id_statie_ev
LEFT JOIN BON b ON b.id_bon = inc.id_bon
LEFT JOIN INCIDENT_NEPLATA i ON i.id_incarcare = inc.id_incarcare;

-- V02. Liniile bonului.
CREATE VIEW v_bon_complet AS
SELECT b.id_bon, b.id_statie, s.denumire AS denumire_statie, s.cui,
       s.localitate, s.strada, s.numar AS numar_adresa,
       b.id_angajat, CONCAT(a.nume, ' ', a.prenume) AS angajat,
       b.numar_bon, b.data_ora, v.tip, v.id_vanzare,
       v.numar_echipament, v.numar_duza, v.id_tip_carburant, v.produs,
       v.cantitate, v.unitate, v.pret_unitar, v.tva_procent, v.valoare,
       ROUND(v.valoare / (1 + v.tva_procent / 100), 2) AS baza_impozabila,
       v.valoare - ROUND(v.valoare / (1 + v.tva_procent / 100), 2) AS valoare_tva
FROM BON b
JOIN STATIE s ON s.id_statie = b.id_statie
JOIN ANGAJAT a ON a.id_angajat = b.id_angajat
JOIN v_vanzari v ON v.id_bon = b.id_bon AND v.id_statie = b.id_statie
WHERE b.stare = 'valid';

-- V03. Stocurile rezervoarelor si alertele de nivel minim.
CREATE VIEW v_stoc_rezervoare AS
SELECT r.id_rezervor, r.id_statie, s.denumire AS denumire_statie,
       s.activ AS statie_activa, r.numar, r.id_tip_carburant, tc.denumire AS carburant,
       r.capacitate_max, r.stoc_curent, r.nivel_minim,
       r.capacitate_max - r.stoc_curent AS spatiu_disponibil,
       GREATEST(r.nivel_minim - r.stoc_curent, 0) AS lipsa_la_minim,
       r.stoc_curent < r.nivel_minim AS alerta
FROM REZERVOR r
JOIN STATIE s ON s.id_statie = r.id_statie
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = r.id_tip_carburant;

-- V04. Cantitatile comandate, livrate si ramase pe fiecare linie.
CREATE VIEW v_comenzi_linii AS
SELECT c.id_comanda, c.id_statie, s.denumire AS denumire_statie,
       f.denumire AS furnizor, c.data_comanda, c.stare,
       lc.id_linie_comanda, lc.id_tip_carburant, tc.denumire AS carburant,
       lc.cantitate_comandata,
       COALESCE(ll.cantitate_livrata, 0) AS cantitate_livrata,
       GREATEST(lc.cantitate_comandata - COALESCE(ll.cantitate_livrata, 0), 0) AS cantitate_ramasa
FROM COMANDA c
JOIN STATIE s ON s.id_statie = c.id_statie
JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
JOIN LINIE_COMANDA lc ON lc.id_comanda = c.id_comanda
JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = lc.id_tip_carburant
LEFT JOIN (
    SELECT id_linie_comanda, SUM(cantitate_primita) AS cantitate_livrata
    FROM LINIE_LIVRARE
    GROUP BY id_linie_comanda
) ll ON ll.id_linie_comanda = lc.id_linie_comanda;

-- V05. Incidentele si vanzarile pentru care au fost deschise.
CREATE VIEW v_incidente AS
SELECT i.id_incident, v.id_statie, v.tip, v.id_vanzare,
       v.numar_echipament, v.numar_duza, v.produs, v.valoare AS valoare_datorata,
       i.id_angajat, CONCAT(a.nume, ' ', a.prenume) AS angajat,
       i.nr_inmatriculare, i.descriere, i.data_ora, i.stare,
       v.stare AS stare_vanzare,
       i.stare IN ('deschis', 'anuntata politia') AND v.stare <> 'platita' AS incident_activ
FROM INCIDENT_NEPLATA i
JOIN v_vanzari v ON v.id_incident = i.id_incident
JOIN ANGAJAT a ON a.id_angajat = i.id_angajat;
