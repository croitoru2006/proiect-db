USE BENZINARII;

DELIMITER //

-- P01. Schimbarea pretului carburantului.
CREATE PROCEDURE sp_seteaza_pret_carb (
    IN p_id_statie INT, IN p_id_tip_carburant INT,
    IN p_pret DECIMAL(10,2), IN p_data_inceput DATE
)
BEGIN
    DECLARE v_statie INT DEFAULT NULL;
    DECLARE v_ultima_data DATE;

    IF p_pret IS NULL OR p_pret <= 0 OR p_data_inceput IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pretul si data sunt obligatorii; pretul trebuie sa fie pozitiv.';
    END IF;

    SELECT id_statie INTO v_statie FROM STATIE
    WHERE id_statie = p_id_statie AND activ = TRUE FOR UPDATE;

    IF v_statie IS NULL OR NOT EXISTS (
        SELECT 1 FROM TIP_CARBURANT WHERE id_tip_carburant = p_id_tip_carburant AND activ = TRUE
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Statia sau carburantul nu este activ.';
    END IF;

    SELECT MAX(data_inceput) INTO v_ultima_data FROM PRET_CARBURANT
    WHERE id_statie = p_id_statie AND id_tip_carburant = p_id_tip_carburant;
    IF p_data_inceput <= v_ultima_data THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Data noua trebuie sa fie dupa inceputul ultimului pret.';
    END IF;

    UPDATE PRET_CARBURANT SET data_sfarsit = DATE_SUB(p_data_inceput, INTERVAL 1 DAY)
    WHERE id_statie = p_id_statie AND id_tip_carburant = p_id_tip_carburant AND data_sfarsit IS NULL;

    INSERT INTO PRET_CARBURANT (id_statie, id_tip_carburant, pret, data_inceput)
    VALUES (p_id_statie, p_id_tip_carburant, p_pret, p_data_inceput);
END //

-- P02. Schimbarea pretului EV.
CREATE PROCEDURE sp_seteaza_pret_ev (
    IN p_id_statie INT, IN p_cost_kwh DECIMAL(10,2),
    IN p_adaos_procent DECIMAL(5,2), IN p_tva_procent DECIMAL(5,2),
    IN p_pret_kwh DECIMAL(10,2), IN p_data_inceput DATE
)
BEGIN
    DECLARE v_statie INT DEFAULT NULL;
    DECLARE v_ultima_data DATE;

    IF p_cost_kwh IS NULL OR p_cost_kwh <= 0 OR p_pret_kwh IS NULL OR p_pret_kwh <= 0
       OR p_adaos_procent IS NULL OR p_adaos_procent < 0
       OR p_tva_procent IS NULL OR p_tva_procent NOT BETWEEN 0 AND 100 OR p_data_inceput IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Costul, pretul, procentele sau data sunt invalide.';
    END IF;

    SELECT id_statie INTO v_statie FROM STATIE
    WHERE id_statie = p_id_statie AND activ = TRUE FOR UPDATE;
    IF v_statie IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Statia nu este activa.';
    END IF;

    SELECT MAX(data_inceput) INTO v_ultima_data FROM PRET_EV WHERE id_statie = p_id_statie;
    IF p_data_inceput <= v_ultima_data THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Data noua trebuie sa fie dupa inceputul ultimului pret.';
    END IF;

    UPDATE PRET_EV SET data_sfarsit = DATE_SUB(p_data_inceput, INTERVAL 1 DAY)
    WHERE id_statie = p_id_statie AND data_sfarsit IS NULL;

    INSERT INTO PRET_EV (id_statie, cost_kwh, adaos_procent, tva_procent, pret_kwh, data_inceput)
    VALUES (p_id_statie, p_cost_kwh, p_adaos_procent, p_tva_procent, p_pret_kwh, p_data_inceput);
END //

DELIMITER ;