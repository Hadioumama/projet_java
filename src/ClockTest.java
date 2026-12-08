
import core.AppController;
import core.StateManager;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import javax.swing.JFrame;

public class ClockTest {

    public static void main(String[] args) {
        // le moteur du temps
        AppController controller = new AppController();
//calcule des priere de jour
       
        // les deux panneaux
        ClockPanel horloge = new ClockPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        tableau.setPreferredSize(new Dimension(0, 120));

        // le calculateur (valeurs de Rabat, angles du Maroc)
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
        List<Prayer> prieres = calc.calculate(LocalDate.of(2026, 12, 8));      
          tableau.setPrieres(prieres);
        // la fenêtre
        JFrame fenetre = new JFrame("test");
        fenetre.setSize(800, 300);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.add(horloge, BorderLayout.CENTER);
       
        // l'horloge reçoit l'heure du moteur
        controller.addListener(horloge);

        fenetre.setVisible(true);
        controller.start();
        
NextPrayerPanel compteARebours = new NextPrayerPanel();
compteARebours.setPreferredSize(new Dimension(0, 120));
List<Prayer> deuxJours = new ArrayList<>(calc.calculate(LocalDate.now()));
deuxJours.addAll(calc.calculate(LocalDate.now().plusDays(1)));
compteARebours.setPrieres(deuxJours);

controller.addListener(compteARebours);

// Initialiser immédiatement le compte à rebours
compteARebours.onSecondChanged(LocalDateTime.now());
LanguageManager langue = new LanguageManager("fr");
compteARebours.setLanguageManager(langue);
tableau.setLanguageManager(langue);
fenetre.add(compteARebours, BorderLayout.NORTH);
fenetre.add(tableau, BorderLayout.SOUTH);

fenetre.pack();
fenetre.setLocationRelativeTo(null);
fenetre.setVisible(true);
StateManager etats = new StateManager();
LocalDate jour = LocalDate.of(2026, 12, 8);
List<Prayer> listeEtats = new ArrayList<>(calc.calculate(jour));
listeEtats.addAll(calc.calculate(jour.plusDays(1)));
etats.setPrieres(listeEtats);
etats.setDelaiIqama(Prayer.Type.FAJR, 25);
etats.setDelaiIqama(Prayer.Type.DOHR, 15);
etats.setDelaiIqama(Prayer.Type.ASR, 15);
etats.setDelaiIqama(Prayer.Type.MGRB, 10);
etats.setDelaiIqama(Prayer.Type.ISHA, 15);
etats.addStateListener((etat, priere) ->
    System.out.println("CHANGEMENT : " + etat + " "
        + (priere == null ? "aucune" : priere.getType())));

etats.onSecondChanged(jour.atTime(4, 0, 0));
etats.onSecondChanged(jour.atTime(5, 46, 0));
etats.onSecondChanged(jour.atTime(6, 10, 59));
etats.onSecondChanged(jour.atTime(6, 11, 0));
etats.onSecondChanged(jour.atTime(6, 11, 30));
etats.onSecondChanged(jour.atTime(6, 20, 59));
etats.onSecondChanged(jour.atTime(6, 21, 0));
etats.onSecondChanged(jour.atTime(7, 30, 0));
etats.onSecondChanged(jour.atTime(12, 20, 0));
etats.onSecondChanged(jour.atTime(12, 34, 0));
etats.onSecondChanged(jour.atTime(17, 30, 0));
etats.onSecondChanged(jour.atTime(22, 0, 0));
etats.addStateListener((etat, priere) ->
    System.out.println("CHANGEMENT : " + etat + " "
        + (priere == null ? "aucune" : priere.getType())));
}

}