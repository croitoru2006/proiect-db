package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.AdminOptions;
import ro.fuelflow.server.dto.admin.TabelResponse;
import ro.fuelflow.server.repositories.CatalogRepository;

// Verificarile datelor de referinta; erorile normale sunt mesaje scurte, fara exceptii proprii.
@Service
public class CatalogService {

    private static final Logger logger = LoggerFactory.getLogger(CatalogService.class);
    private final CatalogRepository catalog;

    // Spring injecteaza SQL-ul de catalog; validarea campurilor este facuta de Spring MVC.
    public CatalogService(CatalogRepository catalog) {
        this.catalog = catalog;
    }

    // Listele sunt expuse controllerului prin serviciul domeniului.
    public AdminOptions options(Long stationId) {
        return catalog.options(stationId);
    }

    public TabelResponse stations() {
        return catalog.stations();
    }

    public TabelResponse suppliers() {
        return catalog.suppliers();
    }

    public TabelResponse fuels() {
        return catalog.fuels();
    }

    public TabelResponse connectorTypes() {
        return catalog.connectorTypes();
    }

    // Creeaza sau modifica o statie, fara stergerea datelor istorice.
    @Transactional
    public String station(long id, AdminRequest.Statie request) {
        if (id != 0 && !catalog.stationExists(id)) {
            return "Stația nu mai există.";
        }
        catalog.saveStation(id, request);
        logger.info("Statie {} salvata, activ={}", id, request.isActiv());
        return null;
    }

    // Verifica unicitatea CUI-ului inainte de salvarea furnizorului.
    @Transactional
    public String supplier(long id, AdminRequest.Furnizor request) {
        if (id != 0 && !catalog.exists("furnizori", id)) {
            return "Furnizorul nu mai există.";
        }
        if (catalog.duplicateSupplier(id, request.getCui())) {
            return "Există deja un furnizor cu acest CUI.";
        }
        catalog.saveSupplier(id, request);
        logger.info("Furnizor {} salvat, activ={}", id, request.isActiv());
        return null;
    }

    // Salveaza procentele de catalog, fara a rescrie preturile sau vanzarile istorice.
    @Transactional
    public String fuel(long id, AdminRequest.Carburant request) {
        if (id != 0 && !catalog.exists("carburanti", id)) {
            return "Carburantul nu mai există.";
        }
        if (catalog.duplicateFuel(id, request.getDenumire(), request.getCod())) {
            return "Denumirea sau codul carburantului este deja folosit.";
        }
        catalog.saveFuel(id, request);
        logger.info("Carburant {} salvat, activ={}", id, request.isActiv());
        return null;
    }

    // Salveaza tipul de conector si starea sa logica.
    @Transactional
    public String connectorType(long id, AdminRequest.TipConector request) {
        if (id != 0 && !catalog.exists("tipuri-conector", id)) {
            return "Tipul de conector nu mai există.";
        }
        catalog.saveConnectorType(id, request);
        logger.info("Tip conector {} salvat, activ={}", id, request.isActiv());
        return null;
    }
}
