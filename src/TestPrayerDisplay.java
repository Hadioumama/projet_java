import core.AppController;
import model.Settings;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import ui.PrayerDisplay;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.ZoneId;
import javax.swing.JFrame;

public class TestPrayerDisplay {
    public static void main(String[] args) {
        Settings settings = new Settings();
        AppController controller = new AppController();
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
         
        ClockPanel horloge = new ClockPanel();
        horloge.setPreferredSize(new Dimension(0, 150));
        controller.addListener(horloge);
         java.time.LocalDateTime normale = null;
for (model.Prayer p : calc.calculate(java.time.LocalDate.now())) {
    if (p.getType() == model.Prayer.Type.DOHR) normale = p.getTime();
}
int decalage = (int) java.time.Duration.between(normale, java.time.LocalDateTime.now().plusMinutes(3)).toMinutes();
settings.setAdjustment(Settings.DOHR, decalage);
settings.setIqama(Settings.DOHR, 1);
        PrayerDisplay affichage = new PrayerDisplay(
                controller, calc, new LanguageManager("fr"), settings);

        JFrame fenetre = new JFrame("Test PrayerDisplay");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(1000, 700);
        fenetre.add(horloge, BorderLayout.NORTH);
        fenetre.add(affichage, BorderLayout.CENTER);
        fenetre.setVisible(true);
        controller.start();      // en dernier
    }

}