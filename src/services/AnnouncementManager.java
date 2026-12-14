package services;   // ce fichier est dans le dossier src/services

import model.Slide;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Lit et écrit deux listes dans des fichiers texte (une ligne = un élément) :
//  - announcements.txt : les annonces du texte défilant
//  - slides.txt        : les diapositives (un texte, ou le chemin d'une image)
// Même idée que SettingsManager, mais pour des listes au lieu de paramètres.
public class AnnouncementManager {

    private static final String FICHIER_ANNONCES = "announcements.txt";
    private static final String FICHIER_SLIDES = "slides.txt";

    private final String fichierAnnonces;
    private final String fichierSlides;

    public AnnouncementManager() {
        this(FICHIER_ANNONCES, FICHIER_SLIDES);
    }

    public AnnouncementManager(String fichierAnnonces, String fichierSlides) {
        this.fichierAnnonces = fichierAnnonces;
        this.fichierSlides = fichierSlides;
    }

    // ---------- Annonces du texte défilant ----------

    public List<String> loadAnnouncements() {
        // Premier lancement : le fichier n'existe pas encore, on propose deux exemples
        if (!Files.exists(Paths.get(fichierAnnonces))) {
            List<String> exemples = new ArrayList<>();
            exemples.add("Bienvenue à la mosquée");
            exemples.add("Veuillez éteindre vos téléphones");
            return exemples;
        }
        return lireLignes(fichierAnnonces);
    }

    public boolean saveAnnouncements(List<String> annonces) {
        return ecrireLignes(fichierAnnonces, annonces);
    }

    // ---------- Diapositives ----------

    public List<Slide> loadSlides() {
        List<String> lignes;
        if (!Files.exists(Paths.get(fichierSlides))) {
            lignes = new ArrayList<>();
            lignes.add("Bienvenue à la mosquée");   // exemple du premier lancement
        } else {
            lignes = lireLignes(fichierSlides);
        }

        // Chaque ligne devient un objet Slide
        List<Slide> slides = new ArrayList<>();
        for (String ligne : lignes) {
            slides.add(new Slide(ligne));
        }
        return slides;
    }

    public boolean saveSlides(List<Slide> slides) {
        List<String> lignes = new ArrayList<>();
        for (Slide s : slides) {
            lignes.add(s.getContent());
        }
        return ecrireLignes(fichierSlides, lignes);
    }

    // Efface les deux fichiers : au prochain chargement, on retrouve les exemples du premier lancement.
    public void reset() {
        try {
            Files.deleteIfExists(Paths.get(fichierAnnonces));
            Files.deleteIfExists(Paths.get(fichierSlides));
        } catch (IOException e) {
            System.err.println("Réinitialisation impossible : " + e.getMessage());
        }
    }

    // ---------- Méthodes privées de lecture et d'écriture ----------

    // Lire toutes les lignes d'un fichier, sans les lignes vides.
    private List<String> lireLignes(String chemin) {
        List<String> resultat = new ArrayList<>();
        try {
            for (String ligne : Files.readAllLines(Paths.get(chemin), StandardCharsets.UTF_8)) {
                String propre = ligne.trim();
                if (!propre.isEmpty()) {
                    resultat.add(propre);
                }
            }
        } catch (IOException e) {
            // fichier illisible : on renvoie simplement une liste vide
        }
        return resultat;
    }

    // Écrire une ligne par élément. Renvoie true si l'écriture a réussi.
    private boolean ecrireLignes(String chemin, List<String> lignes) {
        try {
            Files.write(Paths.get(chemin), lignes, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("Sauvegarde impossible : " + e.getMessage());
            return false;
        }
    }
}