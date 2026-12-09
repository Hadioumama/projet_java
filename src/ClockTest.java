
import core.AppController;
import core.StateManager;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.IqamaPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;

public class ClockTest {

    public static void main(String[] args) {

        // 1. Création du moteur du temps
        AppController controller = new AppController();

        // 2. Création du calculateur de prières
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650,
                ZoneId.of("Africa/Casablanca"), 19, 17);

        LocalDate jour = LocalDate.of(2026, 12, 8);

        // 3. Création de la langue
        LanguageManager langue = new LanguageManager("fr");

        // 4. Création des panneaux
        ClockPanel horloge = new ClockPanel();

        PrayerTimesPanel tableau = new PrayerTimesPanel();
        tableau.setPreferredSize(new Dimension(0, 120));
        tableau.setPrieres(calc.calculate(jour));
        tableau.setLanguageManager(langue);

        NextPrayerPanel compteARebours = new NextPrayerPanel();
        compteARebours.setPreferredSize(new Dimension(0, 120));

        List<Prayer> deuxJours =
                new ArrayList<>(calc.calculate(jour));
        deuxJours.addAll(calc.calculate(jour.plusDays(1)));

        compteARebours.setPrieres(deuxJours);
        compteARebours.setLanguageManager(langue);

        // 5. Enregistrement des panneaux auprès du contrôleur
        controller.addListener(horloge);
        controller.addListener(compteARebours);

        // 6. Création de la fenêtre principale
        JFrame fenetre = new JFrame("Application de prière");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        fenetre.setLayout(new BorderLayout());
        fenetre.add(compteARebours, BorderLayout.NORTH);
        fenetre.add(horloge, BorderLayout.CENTER);
        fenetre.add(tableau, BorderLayout.SOUTH);

        fenetre.setSize(800, 400);
        fenetre.setLocationRelativeTo(null);

        // 7. Création du StateManager
        StateManager etats = new StateManager();

        List<Prayer> listeEtats =
                new ArrayList<>(calc.calculate(jour));
        listeEtats.addAll(calc.calculate(jour.plusDays(1)));

        etats.setPrieres(listeEtats);

        // Configuration des délais d'Iqama
        etats.setDelaiIqama(Prayer.Type.FAJR, 25);
        etats.setDelaiIqama(Prayer.Type.DOHR, 15);
        etats.setDelaiIqama(Prayer.Type.ASR, 15);
        etats.setDelaiIqama(Prayer.Type.MGRB, 10);
        etats.setDelaiIqama(Prayer.Type.ISHA, 15);

        // 8. Création du panneau Iqama
        IqamaPanel iqama = new IqamaPanel();
        iqama.setLanguageManager(langue);

        // 9. Création de la fenêtre indépendante Iqama
        JFrame fenetreIqama = new JFrame("Test Iqama");
        fenetreIqama.setSize(600, 300);
        fenetreIqama.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // IMPORTANT : ajouter le panneau dans la fenêtre
        fenetreIqama.add(iqama);

        fenetreIqama.setLocationRelativeTo(null);

        // 10. Écouteur des changements d'état
        etats.addStateListener((etat, priere) -> {

            System.out.println("CHANGEMENT : " + etat + " "
                    + (priere == null ? "aucune" : priere.getType()));

            if (etat == StateManager.State.IQAMA) {
                iqama.setIqama(priere, etats.getFinIqama());
            }
        });

        // 11. Enregistrer le panneau Iqama auprès du contrôleur
        controller.addListener(iqama);

        // 12. Afficher les fenêtres
        fenetre.setVisible(true);
        fenetreIqama.setVisible(true);

        // 13. Tests des différents instants
        LocalDateTime t1 = jour.atTime(4, 0, 0);
        etats.onSecondChanged(t1);
        iqama.onSecondChanged(t1);

        LocalDateTime t2 = jour.atTime(5, 46, 0);
        etats.onSecondChanged(t2);
        iqama.onSecondChanged(t2);

        LocalDateTime t3 = jour.atTime(5, 50, 30);
        etats.onSecondChanged(t3);
        iqama.onSecondChanged(t3);

        LocalDateTime t4 = jour.atTime(6, 10, 59);
        etats.onSecondChanged(t4);
        iqama.onSecondChanged(t4);

        LocalDateTime t5 = jour.atTime(6, 11, 0);
        etats.onSecondChanged(t5);
        iqama.onSecondChanged(t5);

        LocalDateTime t6 = jour.atTime(12, 20, 0);
        etats.onSecondChanged(t6);
        iqama.onSecondChanged(t6);

        // 14. Démarrer le contrôleur après toute la configuration
        controller.start();
    }
}
