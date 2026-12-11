import core.AppController;
import core.StateManager;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SoundAlert;
import ui.ClockPanel;
import ui.IqamaPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class TestEtats {

    public static void main(String[] args) {
        // le moteur du temps (un seul pour toute l'application)
        AppController controller = new AppController();
        LanguageManager langue = new LanguageManager("fr");

        // les prières réelles pour les panneaux d'affichage
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
        List<Prayer> aujourdhui = calc.calculate(LocalDate.now());
        List<Prayer> deuxJours = new ArrayList<>(aujourdhui);
        deuxJours.addAll(calc.calculate(LocalDate.now().plusDays(1)));

        // les panneaux
        ClockPanel horloge = new ClockPanel();
        NextPrayerPanel compteARebours = new NextPrayerPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        IqamaPanel iqama = new IqamaPanel();
        StateManager etats = new StateManager();
        SoundAlert sons=new SoundAlert();
        compteARebours.setPreferredSize(new Dimension(0, 120));
        tableau.setPreferredSize(new Dimension(0, 120));
        compteARebours.setLanguageManager(langue);
        tableau.setLanguageManager(langue);
        iqama.setLanguageManager(langue);
        compteARebours.setPrieres(deuxJours);
        tableau.setPrieres(aujourdhui);

        // l'écran « normal » et l'écran de prière
        JPanel normal = new JPanel(new BorderLayout());
        normal.add(compteARebours, BorderLayout.NORTH);
        normal.add(horloge, BorderLayout.CENTER);
        normal.add(tableau, BorderLayout.SOUTH);

        JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);

        // les trois cartes, nommées comme les valeurs de l'enum State
        CardLayout cartes = new CardLayout();
        JPanel conteneur = new JPanel(cartes);
        conteneur.add(normal, "NORMAL");
        conteneur.add(iqama, "IQAMA");
        conteneur.add(ecranPriere, "PRAYER");

        JFrame fenetre = new JFrame("Test des états");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(800, 450);
        fenetre.add(conteneur);

        // données accélérées : l'adhan a lieu dans 10 secondes
        LocalDateTime adhan = LocalDateTime.now().minusSeconds(20).withNano(0);
        etats.setPrieres(List.of(new Prayer(Prayer.Type.DOHR, adhan)));
        etats.setDelaiIqama(Prayer.Type.DOHR, 1);
        etats.setDureePriere(1);

        // l'écouteur d'état, AVANT le démarrage
        etats.addStateListener((etat, priere) -> {
            if (etat == StateManager.State.IQAMA) {
                iqama.setIqama(priere, etats.getFinIqama());
                
            }
            cartes.show(conteneur, etat.name());
            sons.onStateChanged(etat, priere, etats.getInstantCourant(), etats.getFinIqama());
        });

        // ordre d'inscription : l'état AVANT l'iqama
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(horloge);
        controller.addListener(compteARebours);

        fenetre.setVisible(true);
        controller.start();      // en dernier
    }
}