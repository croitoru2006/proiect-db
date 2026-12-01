package ro.fuelflow.client.session;

import ro.fuelflow.client.models.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Pastreaza sesiunea curenta; ClientApplication injecteaza aceeasi instanta in controllere.
public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private volatile Session session;

    // LoginPanelController inregistreaza aici sesiunea primita dupa autentificare.
    public void startSession(Session session) {

        this.session = session;

        logger.info("Sesiune inițializată");
    }

    // Returneaza sesiunea catre TaskRunner pentru a ignora raspunsurile unui login vechi.
    public Session getSession() {
        return session;
    }

    // Returneaza componentelor clientului daca exista o sesiune activa.
    public boolean isLoggedIn() {
        return session != null;
    }

    // ClientApplication elimina identitatea la logout sau la expirarea accesului.
    public void clearSession() {
        session = null;
        logger.info("Sesiune închisă");
    }

}
