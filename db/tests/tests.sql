
-- T01. Nu se pot adauga doi angajati cu acelasi CNP.
-- rezultat asteptat: eroare 1062.
START TRANSACTION;
INSERT INTO ANGAJAT (id_statie, functie, nume, prenume, cnp, data_angajare, utilizator, parola_hash)
VALUES (1, 'casier', 'Test', 'Duplicat', '1900101123456', CURRENT_DATE(), 'test_cnp', 'hash_test');
ROLLBACK;

-- T02. Numele angajatului este obligatoriu.
-- rezultat asteptat: eroare 1048.
START TRANSACTION;
INSERT INTO ANGAJAT (id_statie, functie, nume, prenume, cnp, data_angajare, utilizator, parola_hash)
VALUES (1, 'casier', NULL, 'Test', '1990101123456', CURRENT_DATE(), 'test_nume', 'hash_test');
ROLLBACK;

-- T03. Casierul trebuie sa aiba statie.
-- rezultat asteptat: eroare de CHECK.
START TRANSACTION;
INSERT INTO ANGAJAT (id_statie, functie, nume, prenume, cnp, data_angajare, utilizator, parola_hash)
VALUES (NULL, 'casier', 'Test', 'Statie', '1990101123457', CURRENT_DATE(), 'test_statie', 'hash_test');
ROLLBACK;

-- T04. Incidentul trebuie legat de o alimentare sau o incarcare.
-- rezultat asteptat: eroare de CHECK.
START TRANSACTION;
INSERT INTO INCIDENT_NEPLATA (id_alimentare, id_incarcare, id_angajat, nr_inmatriculare, data_ora)
VALUES (NULL, NULL, 1, 'TEST 001', NOW());
ROLLBACK;

-- T05. Bonul mixt are totalul corect si este platit integral.
-- rezultat asteptat: corect = 1 la ambele verificari.
SELECT SUM(valoare) = 440.48 AS corect FROM v_bon_complet WHERE id_bon = 1;
SELECT SUM(suma) = 440.48 AS corect FROM TRANZACTIE WHERE id_bon = 1;

-- T06. Alimentarea scade stocul si preia pretul din baza.
-- rezultat asteptat: corect = 1 la ambele verificari.
START TRANSACTION;
SELECT stoc_curent INTO @stoc_initial FROM REZERVOR WHERE id_rezervor = 1;
INSERT INTO ALIMENTARE (id_duza, id_tip_carburant, data_ora, litri, pret_litru, tva_procent)
VALUES (1, 1, NOW(), 10, 0, 0);
SET @id_alimentare = LAST_INSERT_ID();
SELECT stoc_curent = @stoc_initial - 10 AS corect FROM REZERVOR WHERE id_rezervor = 1;
SELECT pret_litru = 6.45 AND tva_procent = 19 AS corect
FROM ALIMENTARE WHERE id_alimentare = @id_alimentare;
ROLLBACK;

-- T07. Alimentarea nu poate avea zero litri.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO ALIMENTARE (id_duza, id_tip_carburant, data_ora, litri, pret_litru, tva_procent)
VALUES (1, 1, NOW(), 0, 6.45, 19);
ROLLBACK;

-- T08. Alimentarea nu poate consuma mai mult decat stocul disponibil.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO ALIMENTARE (id_duza, id_tip_carburant, data_ora, litri, pret_litru, tva_procent)
VALUES (1, 1, NOW(), 999999, 6.45, 19);
ROLLBACK;

-- T09. Carburantul alimentarii trebuie sa corespunda rezervorului.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO ALIMENTARE (id_duza, id_tip_carburant, data_ora, litri, pret_litru, tva_procent)
VALUES (1, 2, NOW(), 10, 6.10, 19);
ROLLBACK;

-- T10. Un conector nu poate avea doua incarcari in desfasurare.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO INCARCARE_EV (id_conector, data_ora_start, kwh, pret_kwh, tva_procent)
VALUES (11, NOW(), 0, 0, 0);
ROLLBACK;

-- T11. O incarcare neterminata nu poate fi asociata unui bon.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
UPDATE INCARCARE_EV SET id_bon = 1 WHERE id_incarcare = 5;
ROLLBACK;

-- T12. O incarcare finalizata apare intre vanzarile neplatite.
-- rezultat asteptat: corect = 1.
START TRANSACTION;
UPDATE INCARCARE_EV SET data_ora_sfarsit = '2025-10-08 13:00:00', kwh = 25
WHERE id_incarcare = 5;
SELECT stare = 'neplatita' AS corect
FROM v_vanzari WHERE tip = 'INCARCARE_EV' AND id_vanzare = 5;
ROLLBACK;

-- T13. Pretul unei incarcari deja inregistrate nu se modifica.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
UPDATE INCARCARE_EV SET pret_kwh = 10 WHERE id_incarcare = 1;
ROLLBACK;

-- T14. Ultima transa completeaza comanda si creste stocul.
-- rezultat asteptat: corect = 1 la ambele verificari.
START TRANSACTION;
SELECT stoc_curent INTO @stoc_initial FROM REZERVOR WHERE id_rezervor = 3;
INSERT INTO LIVRARE (id_comanda, data_livrare) VALUES (2, CURRENT_DATE());
SET @id_livrare = LAST_INSERT_ID();
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 3, 3, 1000, 5.25);
SELECT stare = 'livrata' AS corect FROM COMANDA WHERE id_comanda = 2;
SELECT stoc_curent = @stoc_initial + 1000 AS corect FROM REZERVOR WHERE id_rezervor = 3;
ROLLBACK;

-- T15. O comanda este completa numai dupa livrarea ambelor tipuri de carburant.
-- rezultat asteptat: corect = 1 inainte si dupa a doua livrare.
START TRANSACTION;
INSERT INTO COMANDA (id_comanda, id_statie, id_angajat, id_furnizor, data_comanda)
VALUES (9001, 1, 1, 1, CURRENT_DATE());
INSERT INTO LINIE_COMANDA (id_linie_comanda, id_comanda, id_tip_carburant, cantitate_comandata)
VALUES (9001, 9001, 1, 100), (9002, 9001, 2, 100);
INSERT INTO LIVRARE (id_comanda, data_livrare) VALUES (9001, CURRENT_DATE());
SET @id_livrare = LAST_INSERT_ID();
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 9001, 1, 100, 5);
SELECT stare = 'plasata' AS corect FROM COMANDA WHERE id_comanda = 9001;
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 9002, 2, 100, 5);
SELECT stare = 'livrata' AS corect FROM COMANDA WHERE id_comanda = 9001;
ROLLBACK;

-- T16. Livrarea nu poate depasi cantitatea ramasa de primit.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO LIVRARE (id_comanda, data_livrare) VALUES (2, CURRENT_DATE());
SET @id_livrare = LAST_INSERT_ID();
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 3, 3, 1001, 5.25);
ROLLBACK;

-- T17. Rezervorul livrarii trebuie sa apartina statiei comenzii.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO LIVRARE (id_comanda, data_livrare) VALUES (2, CURRENT_DATE());
SET @id_livrare = LAST_INSERT_ID();
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 3, 1, 10, 5.25);
ROLLBACK;

-- T18. Livrarea nu poate depasi capacitatea rezervorului.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
INSERT INTO COMANDA (id_comanda, id_statie, id_angajat, id_furnizor, data_comanda)
VALUES (9003, 1, 1, 1, CURRENT_DATE());
INSERT INTO LINIE_COMANDA (id_linie_comanda, id_comanda, id_tip_carburant, cantitate_comandata)
VALUES (9003, 9003, 1, 20000);
INSERT INTO LIVRARE (id_comanda, data_livrare) VALUES (9003, CURRENT_DATE());
SET @id_livrare = LAST_INSERT_ID();
INSERT INTO LINIE_LIVRARE (id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
VALUES (@id_livrare, 9003, 1, 10000, 5);
ROLLBACK;

-- T19. Anularea bonului elibereaza vanzarile, fara sa creasca stocul.
-- rezultat asteptat: corect = 1 la toate verificarile.
START TRANSACTION;
SELECT stoc_curent INTO @stoc_initial FROM REZERVOR WHERE id_rezervor = 1;
UPDATE BON SET stare = 'anulat' WHERE id_bon = 1;
SELECT COUNT(*) = 0 AS corect FROM v_vanzari WHERE id_bon = 1;
SELECT stoc_curent = @stoc_initial AS corect FROM REZERVOR WHERE id_rezervor = 1;
SELECT COUNT(*) = 2 AS corect FROM TRANZACTIE WHERE id_bon = 1;
ROLLBACK;

-- T20. Anularea recuperarii redeschide incidentul.
-- rezultat asteptat: corect = 1.
START TRANSACTION;
UPDATE BON SET stare = 'anulat' WHERE id_bon = 5;
SELECT stare = 'deschis' AS corect FROM INCIDENT_NEPLATA WHERE id_incident = 3;
ROLLBACK;

-- T21. Pretul nou de carburant se salveaza fara sa modifice alimentarile vechi.
-- rezultat asteptat: corect = 1 la toate verificarile.
START TRANSACTION;
CALL sp_seteaza_pret_carb(1, 1, 7.00, CURRENT_DATE());
SELECT COUNT(*) = 1 AS corect FROM PRET_CARBURANT
WHERE id_statie = 1 AND id_tip_carburant = 1 AND data_sfarsit IS NULL;
SELECT pret = 7.00 AS corect FROM PRET_CARBURANT
WHERE id_statie = 1 AND id_tip_carburant = 1 AND data_inceput = CURRENT_DATE();
SELECT pret_litru = 6.45 AS corect FROM ALIMENTARE WHERE id_alimentare = 1;
ROLLBACK;

-- T22. Pretul EV nou nu modifica pretul incarcarilor vechi.
-- rezultat asteptat: corect = 1 la ambele verificari.
START TRANSACTION;
CALL sp_seteaza_pret_ev(1, 2, 10, 19, 2.62, CURRENT_DATE());
SELECT pret_kwh = 2.62 AS corect FROM PRET_EV
WHERE id_statie = 1 AND data_inceput = CURRENT_DATE();
SELECT pret_kwh = 2.36 AS corect FROM INCARCARE_EV WHERE id_incarcare = 1;
ROLLBACK;

-- T23. Pretul carburantului nu poate fi negativ.
-- rezultat asteptat: eroare 1644.
START TRANSACTION;
CALL sp_seteaza_pret_carb(1, 1, -1, CURRENT_DATE());
ROLLBACK;

-- T24. Doua preturi succesive nu pot incepe in aceeasi zi.
-- rezultat asteptat: eroare 1644 la al doilea CALL.
START TRANSACTION;
CALL sp_seteaza_pret_carb(1, 1, 7.00, CURRENT_DATE());
CALL sp_seteaza_pret_carb(1, 1, 8.00, CURRENT_DATE());
ROLLBACK;