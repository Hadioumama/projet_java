import core.AppController;
import core.DayWatcher;
import core.StateManager;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.IqamaPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.time.ZoneId;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class TestApplication {

    // 0 en fonctionnement normal. Pour le test B (voir plus bas), mettre 700.
    private static final int SUPPLEMENT_IQAMA = 700;

    public static void main(String[] args) {
        AppController controller = new AppController();
        LanguageManager langue = new LanguageManager("fr");
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);

        // les panneaux et le gestionnaire d'états
        ClockPanel horloge = new ClockPanel();
        NextPrayerPanel compteARebours = new NextPrayerPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        IqamaPanel iqama = new IqamaPanel();
        StateManager etats = new StateManager();

        compteARebours.setPreferredSize(new Dimension(0, 120));
        tableau.setPreferredSize(new Dimension(0, 120));
        compteARebours.setLanguageManager(langue);
        tableau.setLanguageManager(langue);
        iqama.setLanguageManager(langue);

        // les délais d'iqama (plus tard : lus dans Settings)
        etats.setDelaiIqama(Prayer.Type.FAJR, 25 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.DOHR, 15 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.ASR, 15 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.MGRB, 10 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.ISHA, 15 + SUPPLEMENT_IQAMA);

        // les trois écrans
        JPanel normal = new JPanel(new BorderLayout());
        normal.add(compteARebours, BorderLayout.NORTH);
        normal.add(horloge, BorderLayout.CENTER);
        normal.add(tableau, BorderLayout.SOUTH);

        JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);

        CardLayout cartes = new CardLayout();
        JPanel conteneur = new JPanel(cartes);
        conteneur.add(normal, "NORMAL");
        conteneur.add(iqama, "IQAMA");
        conteneur.add(ecranPriere, "PRAYER");

        JFrame fenetre = new JFrame("Test application");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(900, 500);
        fenetre.add(conteneur);

        // l'écouteur d'état, inscrit AVANT le démarrage
        etats.addStateListener((etat, priere) -> {
            if (etat == StateManager.State.IQAMA) {
                iqama.setIqama(priere, etats.getFinIqama());
            }
            cartes.show(conteneur, etat.name());
        });

        // le rafraîchissement : démarrage ET changement de jour
        DayWatcher guetteur = new DayWatcher(jour -> {
            System.out.println("RAFRAICHISSEMENT pour " + jour);
            tableau.setPrieres(calc.calculate(jour));
            List<Prayer> troisJours = calc.calculateJours(jour.minusDays(1), 3);
            compteARebours.setPrieres(troisJours);
            etats.setPrieres(troisJours);
        });

        // l'ordre d'inscription compte : le guetteur remplit les listes d'abord
        controller.addListener(guetteur);
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(horloge);
        controller.addListener(compteARebours);

        fenetre.setVisible(true);
        controller.start();      // en dernier
    }
}