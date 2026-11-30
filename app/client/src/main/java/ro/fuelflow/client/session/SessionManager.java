package ro.fuelflow.client.session;

import ro.fuelflow.client.models.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private volatile Session session;

    public SessionManager() {

    }

    public void startSession(Session session) {

        this.session = session;

        logger.info("Sesiune inițializată");
    }

    public Session getSession() {
        return session;
    }

    public String getToken() {
        Session currentSession = session;
        return currentSession == null ? null : currentSession.getToken();
    }

    public boolean isLoggedIn() {
        return session != null;
    }

    public void clearSession() {
        session = null;
        logger.info("Sesiune închisă");
    }

}
