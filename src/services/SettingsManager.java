package services;
//écrire les paramètres dans le fichier settings.properties et les relire au lancement
import model.Settings;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public class SettingsManager {

    private final String filePath;

    public SettingsManager() {
        this("settings.properties");
    }

    public SettingsManager(String filePath) {
        this.filePath = filePath;
    }

    // Lire le fichier ; si absent ou illisible : valeurs par défaut
    public Settings load() {
        Settings s = new Settings();
        Properties p = new Properties();

        try (BufferedReader in = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException e) {
            return s;
        }

        s.setCity(p.getProperty("city", s.getCity()));
        s.setLanguage(p.getProperty("language", s.getLanguage()));
        s.setLatitude(lireDouble(p, "latitude", s.getLatitude()));
        s.setLongitude(lireDouble(p, "longitude", s.getLongitude()));

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            s.setAdjustment(i, lireInt(p, "adjustment." + i, s.getAdjustment(i)));
            s.setIqama(i, lireInt(p, "iqama." + i, s.getIqama(i)));
        }
        return s;
    }

    // Écrire le fichier ; renvoie true si ça a réussi
    public boolean save(Settings s) {
        Properties p = new Properties();
        p.setProperty("city", s.getCity());
        p.setProperty("language", s.getLanguage());
        p.setProperty("latitude", String.valueOf(s.getLatitude()));
        p.setProperty("longitude", String.valueOf(s.getLongitude()));

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            p.setProperty("adjustment." + i, String.valueOf(s.getAdjustment(i)));
            p.setProperty("iqama." + i, String.valueOf(s.getIqama(i)));
        }

        try (BufferedWriter out = Files.newBufferedWriter(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            p.store(out, "Parametres de l'application");
            return true;
        } catch (IOException e) {
            System.err.println("Sauvegarde impossible : " + e.getMessage());
            return false;
        }
    }

    // Lire un entier ; si absent ou invalide : valeur par défaut
    private int lireInt(Properties p, String cle, int defaut) {
        try {
            return Integer.parseInt(p.getProperty(cle));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    private double lireDouble(Properties p, String cle, double defaut) {
        try {
            return Double.parseDouble(p.getProperty(cle));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }
}