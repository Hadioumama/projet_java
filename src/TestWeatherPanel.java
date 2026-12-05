import core.AppController;
import model.Settings;
import services.LanguageManager;
import services.SettingsManager;
import ui.WeatherPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TestWeatherPanel {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Settings settings = new SettingsManager().load();
            LanguageManager lang = new LanguageManager(settings.getLanguage());
            AppController controller = new AppController();

            WeatherPanel panneau = new WeatherPanel(settings, lang);
            controller.addListener(panneau);

            JFrame fenetre = new JFrame("test meteo");
            fenetre.add(panneau);
            fenetre.setSize(350, 450);
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setVisible(true);

            controller.start();
        });
    }
}