package services;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public class LanguageManager {

    private static final String DOSSIER = "src/resources/i18n/";
    private static final String LANGUE_PAR_DEFAUT = "fr";

    private final Properties textes = new Properties();         // langue choisie
    private final Properties textesSecours = new Properties();  // français
    private String language;

    public LanguageManager(String language) {
        charger(textesSecours, LANGUE_PAR_DEFAUT);
        setLanguage(language);
    }

    // Changer de langue
    public void setLanguage(String language) {
        this.language = language;
        textes.clear();
        charger(textes, language);
    }

    public String getLanguage() {
        return language;
    }

    // Donner le texte correspondant à une clé
    public String get(String key) {
        String texte = textes.getProperty(key);
        if (texte == null) {
            texte = textesSecours.getProperty(key);   // sinon, on prend le français
        }
        if (texte == null) {
            return "[" + key + "]";                   // clé inconnue : visible, sans planter
        }
        return texte;
    }

    // Les langues qui s'écrivent de droite à gauche
    public boolean isRightToLeft() {
        return language.equals("ar") || language.equals("fa") || language.equals("ur");
    }

    // Lire un fichier de langue dans un objet Properties
    private void charger(Properties p, String langue) {
        try (BufferedReader in = Files.newBufferedReader(
                Paths.get(DOSSIER + langue + ".properties"), StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException e) {
            System.err.println("Langue introuvable : " + langue);
        }
    }
}