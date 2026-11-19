USE BENZINARII;

DELIMITER //

-- T01. Inregistreaza alimentarea si scade stocul.
CREATE TRIGGER trg_alimentare_insert BEFORE INSERT ON ALIMENTARE
FOR EACH ROW
BEGIN
    DECLARE v_rezervor INT DEFAULT NULL;
    DECLARE v_carburant INT;
    DECLARE v_pret DECIMAL(10,2);
    DECLARE v_tva DECIMAL(5,2);

    IF NEW.id_bon IS NOT NULL OR NEW.litri IS NULL OR NEW.litri <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Alimentarea noua trebuie sa fie neplatita, cu litri pozitivi.';
    END IF;

    SELECT r.id_rezervor, r.id_tip_carburant, pc.pret, tc.tva_procent
    INTO v_rezervor, v_carburant, v_pret, v_tva
    FROM DUZA d
    JOIN POMPA p ON p.id_pompa = d.id_pompa
    JOIN REZERVOR r ON r.id_rezervor = d.id_rezervor AND r.id_statie = p.id_statie
    JOIN STATIE s ON s.id_statie = p.id_statie
    JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = r.id_tip_carburant
    JOIN PRET_CARBURANT pc ON pc.id_statie = p.id_statie AND pc.id_tip_carburant = r.id_tip_carburant
    WHERE d.id_duza = NEW.id_duza AND d.activ = TRUE AND p.activ = TRUE
      AND s.activ = TRUE AND tc.activ = TRUE
      AND pc.data_inceput <= DATE(NEW.data_ora)
      AND (pc.data_sfarsit IS NULL OR pc.data_sfarsit >= DATE(NEW.data_ora));

    IF v_rezervor IS NULL OR NEW.id_tip_carburant IS NULL OR NEW.id_tip_carburant <> v_carburant THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Duza, carburantul sau pretul alimentarii este invalid.';
    END IF;

    SET NEW.pret_litru = v_pret;
    SET NEW.tva_procent = v_tva;

    UPDATE REZERVOR SET stoc_curent = stoc_curent - NEW.litri
    WHERE id_rezervor = v_rezervor AND id_tip_carburant = v_carburant AND stoc_curent >= NEW.litri;
    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stoc insuficient sau carburant schimbat.';
    END IF;
END //

-- T02. Inregistreaza incarcarea EV.
CREATE TRIGGER trg_incarcare_insert BEFORE INSERT ON INCARCARE_EV
FOR EACH ROW
BEGIN
    DECLARE v_conector INT DEFAULT NULL;
    DECLARE v_pret DECIMAL(10,2) DEFAULT NULL;
    DECLARE v_tva DECIMAL(5,2);

    IF NEW.id_bon IS NOT NULL OR NEW.kwh IS NULL OR NEW.kwh < 0
       OR (NEW.data_ora_sfarsit IS NOT NULL AND
           (NEW.data_ora_sfarsit < NEW.data_ora_start OR NEW.kwh <= 0)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Incarcarea noua are bon, cantitate sau interval invalid.';
    END IF;

    SELECT id_conector INTO v_conector FROM CONECTOR
    WHERE id_conector = NEW.id_conector AND activ = TRUE FOR UPDATE;
    IF v_conector IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Conector inexistent sau inactiv.';
    END IF;
    IF NEW.data_ora_sfarsit IS NULL AND EXISTS (
        SELECT 1 FROM INCARCARE_EV WHERE id_conector = NEW.id_conector AND data_ora_sfarsit IS NULL
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Conectorul are deja o incarcare in desfasurare.';
    END IF;

    SELECT pe.pret_kwh, pe.tva_procent INTO v_pret, v_tva
    FROM CONECTOR c
    JOIN STATIE_EV se ON se.id_statie_ev = c.id_statie_ev
    JOIN STATIE s ON s.id_statie = se.id_statie
    JOIN PRET_EV pe ON pe.id_statie = se.id_statie
    WHERE c.id_conector = NEW.id_conector AND se.activ = TRUE AND s.activ = TRUE
      AND pe.data_inceput <= DATE(NEW.data_ora_start)
      AND (pe.data_sfarsit IS NULL OR pe.data_sfarsit >= DATE(NEW.data_ora_start));
    IF v_pret IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Statia EV este inactiva sau pretul lipseste.';
    END IF;

    SET NEW.pret_kwh = v_pret;
    SET NEW.tva_procent = v_tva;
END //

-- T03. Verifica linia de livrare si creste stocul.
CREATE TRIGGER trg_livrare_insert BEFORE INSERT ON LINIE_LIVRARE
FOR EACH ROW
BEGIN
    DECLARE v_comanda INT DEFAULT NULL;
    DECLARE v_statie INT;
    DECLARE v_carburant INT;
    DECLARE v_comandat DECIMAL(12,3);
    DECLARE v_livrat DECIMAL(12,3);

    IF NEW.cantitate_primita IS NULL OR NEW.cantitate_primita <= 0
       OR NEW.pret_achizitie IS NULL OR NEW.pret_achizitie <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cantitatea si pretul de achizitie trebuie sa fie pozitive.';
    END IF;

    SELECT c.id_comanda, c.id_statie, lc.id_tip_carburant, lc.cantitate_comandata
    INTO v_comanda, v_statie, v_carburant, v_comandat
    FROM LIVRARE l
    JOIN COMANDA c ON c.id_comanda = l.id_comanda
    JOIN LINIE_COMANDA lc ON lc.id_comanda = c.id_comanda
    JOIN STATIE s ON s.id_statie = c.id_statie
    JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
    WHERE l.id_livrare = NEW.id_livrare AND lc.id_linie_comanda = NEW.id_linie_comanda
      AND c.stare = 'plasata' AND l.data_livrare >= c.data_comanda
      AND s.activ = TRUE AND f.activ = TRUE
    FOR UPDATE;
    IF v_comanda IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Comanda sau linia de livrare nu este valida.';
    END IF;

    SELECT COALESCE(SUM(cantitate_primita), 0) INTO v_livrat
    FROM LINIE_LIVRARE WHERE id_linie_comanda = NEW.id_linie_comanda;
    IF v_livrat + NEW.cantitate_primita > v_comandat THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cantitatea livrata depaseste cantitatea comandata.';
    END IF;

    UPDATE REZERVOR SET stoc_curent = stoc_curent + NEW.cantitate_primita
    WHERE id_rezervor = NEW.id_rezervor AND id_statie = v_statie
      AND id_tip_carburant = v_carburant
      AND stoc_curent + NEW.cantitate_primita <= capacitate_max;
    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Rezervor incompatibil sau capacitate depasita.';
    END IF;
END //

-- T04. Marcheaza comanda livrata cand toate liniile sunt complete.
CREATE TRIGGER trg_comanda_livrata AFTER INSERT ON LINIE_LIVRARE
FOR EACH ROW
BEGIN
    DECLARE v_comanda INT;
    SELECT id_comanda INTO v_comanda FROM LINIE_COMANDA
    WHERE id_linie_comanda = NEW.id_linie_comanda;

    IF NOT EXISTS (
        SELECT 1 FROM v_comenzi_linii WHERE id_comanda = v_comanda AND cantitate_ramasa > 0
    ) THEN
        UPDATE COMANDA SET stare = 'livrata' WHERE id_comanda = v_comanda AND stare = 'plasata';
    END IF;
END //

-- T05. Anuleaza bonul fara sa modifice stocul.
CREATE TRIGGER trg_bon_anulat AFTER UPDATE ON BON
FOR EACH ROW
BEGIN
    IF OLD.stare = 'anulat' AND NEW.stare = 'valid' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un bon anulat nu poate fi reactivat.';
    END IF;

    IF OLD.stare = 'valid' AND NEW.stare = 'anulat' THEN
        UPDATE INCIDENT_NEPLATA i JOIN ALIMENTARE al ON al.id_alimentare = i.id_alimentare
        SET i.stare = 'deschis' WHERE al.id_bon = NEW.id_bon AND i.stare = 'recuperat';
        UPDATE INCIDENT_NEPLATA i JOIN INCARCARE_EV inc ON inc.id_incarcare = i.id_incarcare
        SET i.stare = 'deschis' WHERE inc.id_bon = NEW.id_bon AND i.stare = 'recuperat';

        UPDATE ALIMENTARE SET id_bon = NULL WHERE id_bon = NEW.id_bon;
        UPDATE INCARCARE_EV SET id_bon = NULL WHERE id_bon = NEW.id_bon;
    END IF;
END //

-- T06. Verifica actualizarea si finalizarea unei incarcari.
CREATE TRIGGER trg_incarcare_update BEFORE UPDATE ON INCARCARE_EV
FOR EACH ROW
BEGIN
    IF NEW.id_conector <> OLD.id_conector OR NEW.data_ora_start <> OLD.data_ora_start
       OR NEW.pret_kwh <> OLD.pret_kwh OR NEW.tva_procent <> OLD.tva_procent THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Conectorul, inceputul, pretul si TVA nu se modifica.';
    END IF;
    IF NEW.kwh < 0 OR (NEW.data_ora_sfarsit IS NOT NULL AND
       (NEW.data_ora_sfarsit < NEW.data_ora_start OR NEW.kwh <= 0)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cantitate sau interval EV invalid.';
    END IF;
    IF NEW.id_bon IS NOT NULL AND NEW.data_ora_sfarsit IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'O incarcare neterminata nu poate fi incasata.';
    END IF;
    IF OLD.data_ora_sfarsit IS NOT NULL AND
       (NEW.data_ora_sfarsit IS NULL OR NEW.data_ora_sfarsit <> OLD.data_ora_sfarsit OR NEW.kwh <> OLD.kwh) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cantitatea si sfarsitul incarcarii finalizate nu se modifica.';
    END IF;
END //

DELIMITER ;