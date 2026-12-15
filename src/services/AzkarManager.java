package services;   // ce fichier est dans le dossier src/services

import model.Slide;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Lit les azkar dans src/resources/data/azkar.txt : une ligne = une diapositive.
// Les lignes vides et celles qui commencent par # sont ignorées.
public class AzkarManager {

    private static final String FICHIER_PAR_DEFAUT = "src/resources/data/azkar.txt";

    private final String chemin;

    public AzkarManager() {
        this(FICHIER_PAR_DEFAUT);
    }

    public AzkarManager(String chemin) {
        this.chemin = chemin;
    }

    // Renvoie les azkar sous forme de diapositives (liste vide si le fichier est absent)
    public List<Slide> load() {
        List<Slide> azkar = new ArrayList<>();
        try {
            for (String ligne : Files.readAllLines(Paths.get(chemin), StandardCharsets.UTF_8)) {
                String propre = ligne.trim();
                if (!propre.isEmpty() && !propre.startsWith("#")) {
                    azkar.add(new Slide(propre));
                }
            }
        } catch (IOException e) {
            System.err.println("Fichier des azkar introuvable : " + chemin);
        }
        return azkar;
    }
}