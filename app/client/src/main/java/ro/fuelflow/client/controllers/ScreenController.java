package ro.fuelflow.client.controllers;

// Contract pentru controllerele ecranelor afisate de Navigation.
// Ecranul este construit o singura data; start/stop controleaza numai activitatea lui.
public interface ScreenController {
    // Activeaza cererile si actualizarea periodica la intrarea in ecran.
    void start();

    // Opreste actualizarea si invalideaza rezultatele intarziate la iesire.
    void stop();
}
