package model;   // ce fichier est dans le dossier src/model

// Une ville de la liste : son nom, sa position et son fuseau horaire.
// C'est un modèle, comme Prayer et Slide : il range des données, il ne calcule rien.
public class City {

    private final String name;
    private final double latitude;
    private final double longitude;
    private final String timeZone;   // ex : "Africa/Casablanca"

    public City(String name, double latitude, double longitude, String timeZone) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timeZone = timeZone;
    }

    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getTimeZone() { return timeZone; }

    // Une liste déroulante (JComboBox) affiche le résultat de toString() pour chaque élément :
    // on veut y voir le nom de la ville.
    @Override
    public String toString() {
        return name;
    }
}