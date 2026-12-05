import core.AppController;
import model.Prayer;
import model.Settings;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SettingsManager;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class TestMainFrame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Settings settings = new SettingsManager().load();
            LanguageManager lang = new LanguageManager(settings.getLanguage());
            AppController controller = new AppController();

            // Calcul des prières (angles provisoires, à confirmer avec A)
            PrayerTimesCalculator calc = new PrayerTimesCalculator(
                    settings.getLatitude(), settings.getLongitude(),
                    ZoneId.of("Africa/Casablanca"), 19, 17);
            List<Prayer> prieres = calc.calculate(LocalDate.now());

            MainFrame frame = new MainFrame(controller, settings, lang, prieres);
            frame.setVisible(true);
            controller.start();
        });
    }
}