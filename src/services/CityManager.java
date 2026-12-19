package services;   // ce fichier est dans le dossier src/services

import model.City;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Lit la liste des villes dans src/resources/data/cities.txt. Une ligne = une ville, de deux formats possibles :
//   complet :  identifiant;nom français;nom anglais;nom arabe;latitude;longitude;fuseau
//   simple  :  nom;latitude;longitude;fuseau          (le même nom pour toutes les langues)
public class CityManager {

    private static final String FICHIER_PAR_DEFAUT = "src/resources/data/cities.txt";

    private final String chemin;

    public CityManager() {
        this(FICHIER_PAR_DEFAUT);
    }

    public CityManager(String chemin) {
        this.chemin = chemin;
    }

    // Renvoie toutes les villes du fichier (jamais une liste vide).
    public List<City> load() {
        List<City> villes = new ArrayList<>();

        try {
            for (String ligne : Files.readAllLines(Paths.get(chemin), StandardCharsets.UTF_8)) {
                String propre = ligne.trim();
                // On ignore les lignes vides et les commentaires (qui commencent par #)
                if (propre.isEmpty() || propre.startsWith("#")) {
                    continue;   // "continue" passe directement à la ligne suivante
                }
                City ville = lireLigne(propre);
                if (ville != null) {
                    villes.add(ville);
                }
            }
        } catch (IOException e) {
            System.err.println("Liste des villes introuvable : " + chemin);
        }

        // Fichier absent ou vide : on garde au moins une ville pour que la liste fonctionne.
        if (villes.isEmpty()) {
            villes.add(new City("Fes", "Fès", "Fes", "فاس", 34.03, -5.00, "Africa/Casablanca"));
        }
        return villes;
    }

    // Transforme une ligne en objet City ; null si la ligne est invalide.
    private City lireLigne(String ligne) {
        String[] parties = ligne.split(";");   // coupe la ligne à chaque point-virgule
        try {
            if (parties.length == 7) {
                return new City(
                        parties[0].trim(), parties[1].trim(), parties[2].trim(), parties[3].trim(),
                        Double.parseDouble(parties[4].trim()),
                        Double.parseDouble(parties[5].trim()),
                        parties[6].trim());
            }
            if (parties.length == 4) {
                return new City(
                        parties[0].trim(),
                        Double.parseDouble(parties[1].trim()),
                        Double.parseDouble(parties[2].trim()),
                        parties[3].trim());
            }
        } catch (NumberFormatException e) {
            // latitude ou longitude qui n'est pas un nombre : on retombe sur "invalide"
        }
        return null;
    }
}