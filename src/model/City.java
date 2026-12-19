package model;   // ce fichier est dans le dossier src/model

// Une ville de la liste : son nom dans chaque langue, sa position et son fuseau horaire.
// C'est un modèle, comme Prayer et Slide : il range des données, il ne calcule rien.
public class City {

    private final String key;       // identifiant stable, écrit dans settings.properties (ex : "Fes")
    private final String nomFr;
    private final String nomEn;
    private final String nomAr;
    private final double latitude;
    private final double longitude;
    private final String timeZone;  // ex : "Africa/Casablanca"

    // Version simple : un seul nom, utilisé pour toutes les langues
    public City(String name, double latitude, double longitude, String timeZone) {
        this(name, name, name, name, latitude, longitude, timeZone);
    }

    // Version complète : un nom par langue
    public City(String key, String nomFr, String nomEn, String nomAr,
                double latitude, double longitude, String timeZone) {
        this.key = key;
        this.nomFr = nomFr;
        this.nomEn = nomEn;
        this.nomAr = nomAr;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timeZone = timeZone;
    }

    // L'identifiant de la ville (c'est lui qui est enregistré dans les paramètres)
    public String getName() { return key; }

    // Le nom à AFFICHER dans une langue donnée ("fr", "en" ou "ar").
    // Si le nom manque, ou si la langue est inconnue, on prend le français, puis l'identifiant.
    public String getName(String langue) {
        String nom;
        if ("ar".equals(langue)) {
            nom = nomAr;
        } else if ("en".equals(langue)) {
            nom = nomEn;
        } else {
            nom = nomFr;
        }
        return (nom == null || nom.isEmpty()) ? key : nom;
    }

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getTimeZone() { return timeZone; }

    @Override
    public String toString() {
        return key;
    }
}