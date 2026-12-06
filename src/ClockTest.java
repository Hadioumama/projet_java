
import core.AppController;
import model.Prayer;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;

import java.time.ZoneId;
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
        List<Prayer> prieres = calc.calculate(LocalDate.of(2026,12, 6));      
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
compteARebours.setPrieres(prieres);

compteARebours.onSecondChanged(LocalDateTime.of(2026, 12, 6, 4, 0));    // FAJR
compteARebours.onSecondChanged(LocalDateTime.of(2026, 12, 6, 10, 0));   // DOHR
compteARebours.onSecondChanged(LocalDateTime.of(2026, 12, 6, 16, 0));   // MGRB
compteARebours.onSecondChanged(LocalDateTime.of(2026, 12, 6, 22, 0));   // aucune

}
}