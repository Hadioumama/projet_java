
import core.AppController;
import model.Settings;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Settings settings = new Settings();

            LanguageManager lang =
                    new LanguageManager(settings.getLanguage());

            ZoneId zone = ZoneId.of("Africa/Casablanca");

            PrayerTimesCalculator calculator =
                    new PrayerTimesCalculator(
                            settings.getLatitude(),
                            settings.getLongitude(),
                            zone,
                            18.0,
                            17.0
                    );

            LocalDate aujourdHui = LocalDate.now(zone);

            List<Prayer> prieres =
                    calculator.calculate(aujourdHui);

            AppController controller = new AppController();

            MainFrame frame =
                    new MainFrame(controller, settings, lang, prieres);

            frame.setVisible(true);

            controller.start();
        });
    }
}
