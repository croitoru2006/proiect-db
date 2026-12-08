package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;
import ro.fuelflow.server.repositories.PersonalRepository;

import java.nio.charset.StandardCharsets;

// Conturi, parole si asignarea la statie; nu modifica bonurile sau istoricul angajatilor.
@Service
public class PersonalService {

    private static final Logger logger = LoggerFactory.getLogger(PersonalService.class);
    private final PersonalRepository employees;
    private final PasswordEncoder passwords;

    // Spring injecteaza SQL-ul personalului si acelasi encoder BCrypt folosit la autentificare.
    public PersonalService(PersonalRepository employees, PasswordEncoder passwords) {
        this.employees = employees;
        this.passwords = passwords;
    }

    public TabelResponse list(Long stationId) {
        return employees.list(stationId);
    }

    // Returneaza o problema de formular sau null dupa salvare; parola nu este logata.
    @Transactional
    public String save(long id, AdminRequest.Angajat request) {
        long activeAdmins = employees.lockAdmins();
        String oldRole = id == 0 ? null : employees.lockRole(id);
        if (id != 0 && oldRole == null) {
            return "Angajatul nu mai există.";
        }
        if ("admin".equals(oldRole) && employees.activeAdmin(id) && (!request.isActiv() || !"admin".equals(request.getFunctie())) && activeAdmins <= 1) {
            return "Trebuie să rămână cel puțin un administrator activ.";
        }
        if ("admin".equals(request.getFunctie())) {
            request.setStatieId(null);
        } else if (request.getStatieId() == null || !employees.stationExists(request.getStatieId(), request.isActiv())) {
            return "Alege o stație validă pentru casier sau manager.";
        }
        if (employees.duplicate(id, request.getUtilizator(), request.getCnp())) {
            return "Utilizatorul sau CNP-ul este deja folosit.";
        }
        String password = request.getParola();
        if (id == 0 && (password == null || password.isBlank())) {
            return "Parola este obligatorie pentru un cont nou.";
        }
        String hash = null;
        if (password != null && !password.isEmpty()) {
            if (password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                return "Parola trebuie să conțină text și să aibă cel mult 72 de octeți.";
            }
            hash = passwords.encode(password);
        }
        employees.save(id, request, hash);
        logger.info("Cont {} salvat, functie={}, statie={}, activ={}", id, request.getFunctie(), request.getStatieId(), request.isActiv());
        return null;
    }
}
