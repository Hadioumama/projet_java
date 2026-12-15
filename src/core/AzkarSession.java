package core;

public package core;   // ce fichier est dans le dossier src/core

import model.Prayer;

import java.time.LocalDateTime;

// Décide QUAND afficher les azkar : pendant quelques minutes, juste après la fin de la prière.
// Elle ne connaît pas Swing : elle se contente de prévenir MainFrame (début et fin) avec deux actions.
//
// Elle écoute deux choses :
//   - les changements d'état de l'écran (NORMAL, IQAMA, PRAYER), envoyés par StateManager ;
//   - le temps (une seconde à la fois), envoyé par AppController.
public class AzkarSession implements StateManager.StateListener, ClockListener {

    private final int dureeMinutes;     // durée d'affichage des azkar
    private final Runnable auDebut;     // action à faire quand les azkar commencent
    private final Runnable aLaFin;      // action à faire quand ils se terminent

    private StateManager.State etatPrecedent = StateManager.State.NORMAL;
    private LocalDateTime dernierInstant = null;   // la dernière seconde reçue
    private LocalDateTime fin = null;              // null = pas d'azkar en cours

    public AzkarSession(int dureeMinutes, Runnable auDebut, Runnable aLaFin) {
        this.dureeMinutes = dureeMinutes;
        this.auDebut = auDebut;
        this.aLaFin = aLaFin;
    }

    public boolean estEnCours() {
        return fin != null;
    }

    // Appelée par StateManager chaque fois que l'état de l'écran change
    @Override
    public void onStateChanged(StateManager.State etat, Prayer prayer) {
        // La prière vient de se terminer = on passait de PRAYER à NORMAL
        boolean priereTerminee = etatPrecedent == StateManager.State.PRAYER
                && etat == StateManager.State.NORMAL;
        etatPrecedent = etat;

        if (priereTerminee) {
            LocalDateTime maintenant = (dernierInstant != null) ? dernierInstant : LocalDateTime.now();
            fin = maintenant.plusMinutes(dureeMinutes);
            auDebut.run();   // run() exécute l'action reçue
        } else if (etat != StateManager.State.NORMAL) {
            terminer();      // une nouvelle iqama ou prière commence : les azkar s'arrêtent
        }
    }

    // Appelée chaque seconde par AppController
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        dernierInstant = dateActuelle;
        if (fin != null && !dateActuelle.isBefore(fin)) {
            terminer();   // la durée est écoulée
        }
    }

    private void terminer() {
        if (fin != null) {
            fin = null;
            aLaFin.run();
        }
    }
} {
    
}
