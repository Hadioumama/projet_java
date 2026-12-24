import core.AppController;
import model.Settings;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SettingsManager;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import java.io.File;
import java.time.DateTimeException;
import java.time.ZoneId;

public class MainTest {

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

        // 3. Créer le calculateur des heures de prière.
        // Il reçoit seulement la position et les angles : PrayerDisplay s'occupe ensuite
        // des ajustements, du facteur de l'Asr et du calcul de chaque jour.
        
        PrayerTimesCalculator calculateur = new PrayerTimesCalculator(
                settings.getLatitude(),
                settings.getLongitude(),
                lireFuseau(settings.getTimeZone()),
                settings.getFajrAngle(),
                settings.getIshaAngle());
 // ============================================
// TEST TEMPORAIRE : RAPPEL ET TOUS LES ÉTATS
// ============================================
final int MINUTES_AVANT_PRIERE_TEST =1;
final int DUREE_RAPPEL_TEST = 30;
final int DELAI_IQAMA_TEST = 3;
final int DUREE_PRIERE_TEST = 2;
// Récupération de la prochaine prière
ZoneId zone = lireFuseau(settings.getTimeZone());
java.time.LocalDateTime maintenant = java.time.LocalDateTime.now(zone);
model.Prayer suivante =services.ReminderRules.prochainePriereAvecAdhan(calculateur.calculate(java.time.LocalDate.now(zone)),maintenant );
if (suivante == null) {   // après l'Isha : on rejoue l'Isha d'aujourd'hui
    java.util.List<model.Prayer> jour = calculateur.calculate(java.time.LocalDate.now(zone));
    suivante = jour.get(jour.size() - 1);
}
if (suivante != null) {
    java.time.LocalDateTime heureCible =  maintenant.plusMinutes(2);
    int decalage = (int) java.time.Duration.between(suivante.getTime(), heureCible ).toMinutes();

    settings.setAdjustment(suivante.getType().ordinal(),  decalage );
    settings.setIqama( suivante.getType().ordinal(), DELAI_IQAMA_TEST);
}
        // 4. Créer le moteur de temps et la fenêtre, puis démarrer
        AppController controller = new AppController();

        SwingUtilities.invokeLater(() -> {
            MainFrame fenetre = new MainFrame(controller, settings, lang, calculateur);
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
