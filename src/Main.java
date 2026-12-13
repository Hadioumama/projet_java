import core.AppController;
import model.Prayer;
import model.Settings;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SettingsManager;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import java.io.File;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Main {

    private static final String FUSEAU_PAR_DEFAUT = "Africa/Casablanca";

    public static void main(String[] args) {

        // 1. Charger les paramètres (valeurs par défaut si le fichier n'existe pas)
        SettingsManager settingsManager = new SettingsManager();
        Settings settings = settingsManager.load();

        // Premier lancement : on crée le fichier pour pouvoir le modifier à la main
        if (!new File("settings.properties").exists()) {
            settingsManager.save(settings);
        }

        // 2. Charger la langue
        LanguageManager lang = new LanguageManager(settings.getLanguage());

        // 3. Calculer les heures de prière du jour
        PrayerTimesCalculator calculateur = new PrayerTimesCalculator(
                settings.getLatitude(),
                settings.getLongitude(),
                lireFuseau(settings.getTimeZone()),
                settings.getFajrAngle(),
                settings.getIshaAngle());

        // Les 6 premières valeurs de Prayer.Type suivent le même ordre que Settings
        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            calculateur.setAjustement(Prayer.Type.values()[i], settings.getAdjustment(i));
        }
        List<Prayer> prieres = calculateur.calculate(LocalDate.now());

        // 4. Créer le moteur de temps et la fenêtre, puis démarrer
        AppController controller = new AppController();

        SwingUtilities.invokeLater(() -> {
            MainFrame fenetre = new MainFrame(controller, settings, lang, prieres);
            fenetre.setVisible(true);
            controller.start();
        });
    }

    // Convertir le texte du fuseau en ZoneId ; si invalide : fuseau du Maroc
    private static ZoneId lireFuseau(String nom) {
        try {
            return ZoneId.of(nom);
        } catch (DateTimeException e) {
            System.err.println("Fuseau horaire invalide : " + nom);
            return ZoneId.of(FUSEAU_PAR_DEFAUT);
        }
    }
}