import core.AppController;
import model.Prayer;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.PrayerTimesPanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.ZoneId;
import javax.swing.JFrame;

public class ClockTest {

    public static void main(String[] args) {
        // le moteur du temps
        AppController controller = new AppController();

        // les deux panneaux
        ClockPanel horloge = new ClockPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        tableau.setPreferredSize(new Dimension(0, 120));

        // le calculateur (valeurs de Rabat, angles du Maroc)
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
        tableau.setPrieres(calc.calculate(LocalDate.of(2026, 11, 2)));

        // la fenêtre
        JFrame fenetre = new JFrame("test");
        fenetre.setSize(800, 300);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.add(horloge, BorderLayout.CENTER);
        fenetre.add(tableau, BorderLayout.SOUTH);

        // l'horloge reçoit l'heure du moteur
        controller.addListener(horloge);

        fenetre.setVisible(true);
        controller.start();
    }
}