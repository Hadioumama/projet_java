package services;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class WeatherService {

    // Les prévisions d'un jour
    public record Day(LocalDate date, double tempMax, double tempMin, int code) { }

    private static final String CACHE_FILE = "weather-cache.properties";

    // Point d'entrée : internet d'abord, sinon la copie locale
    public List<Day> load(double latitude, double longitude) {
        List<Day> jours = telecharger(latitude, longitude);
        if (!jours.isEmpty()) {
            sauverCache(jours);
            return jours;
        }
        return lireCache();
    }

    // Transforme le code météo en clé de texte (langues dans i18n)
    public static String cleTexte(int code) {
        if (code <= 1) return "weather.clear";
        if (code <= 3) return "weather.cloudy";
        if (code == 45 || code == 48) return "weather.fog";
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return "weather.snow";
        if (code >= 95) return "weather.storm";
        return "weather.rain";
    }

    // ---------- 1. Téléchargement ----------

    private List<Day> telecharger(double latitude, double longitude) {
        String adresse = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&timezone=auto&forecast_days=7";
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpRequest requete = HttpRequest.newBuilder(URI.create(adresse))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> reponse =
                    client.send(requete, HttpResponse.BodyHandlers.ofString());

            if (reponse.statusCode() != 200) {
                return new ArrayList<>();
            }
            return analyser(reponse.body());
        } catch (IOException | InterruptedException | RuntimeException e) {
            return new ArrayList<>();   // pas d'internet, ou réponse inattendue
        }
    }

    // ---------- Lecture du texte JSON ----------

    private List<Day> analyser(String json) {
        int debut = json.indexOf("\"daily\":{");
        if (debut < 0) {
            return new ArrayList<>();
        }
        String daily = json.substring(debut);   // on ne garde que le bloc des jours

        String[] dates = extraire(daily, "time");
        String[] max = extraire(daily, "temperature_2m_max");
        String[] min = extraire(daily, "temperature_2m_min");
        String[] codes = extraire(daily, "weather_code");

        List<Day> jours = new ArrayList<>();
        for (int i = 0; i < dates.length; i++) {
            jours.add(new Day(
                    LocalDate.parse(dates[i]),
                    Double.parseDouble(max[i]),
                    Double.parseDouble(min[i]),
                    (int) Double.parseDouble(codes[i])));
        }
        return jours;
    }

    // "temperature_2m_max":[12.5,14.1,...]  ->  {"12.5", "14.1", ...}
    private String[] extraire(String texte, String cle) {
        int debut = texte.indexOf("\"" + cle + "\":[");
        if (debut < 0) {
            throw new IllegalArgumentException("Clé absente : " + cle);
        }
        debut = texte.indexOf('[', debut) + 1;
        int fin = texte.indexOf(']', debut);
        String contenu = texte.substring(debut, fin).replace("\"", "");
        return contenu.split(",");
    }

    // ---------- 2. Copie locale (hors-ligne) ----------

    private void sauverCache(List<Day> jours) {
        Properties p = new Properties();
        p.setProperty("count", String.valueOf(jours.size()));
        for (int i = 0; i < jours.size(); i++) {
            Day d = jours.get(i);
            p.setProperty("date." + i, d.date().toString());
            p.setProperty("max." + i, String.valueOf(d.tempMax()));
            p.setProperty("min." + i, String.valueOf(d.tempMin()));
            p.setProperty("code." + i, String.valueOf(d.code()));
        }
        try (BufferedWriter out = Files.newBufferedWriter(
                Paths.get(CACHE_FILE), StandardCharsets.UTF_8)) {
            p.store(out, "Copie locale de la meteo");
        } catch (IOException e) {
            System.err.println("Cache météo non sauvegardé : " + e.getMessage());
        }
    }

    private List<Day> lireCache() {
        List<Day> jours = new ArrayList<>();
        Properties p = new Properties();
        try (BufferedReader in = Files.newBufferedReader(
                Paths.get(CACHE_FILE), StandardCharsets.UTF_8)) {
            p.load(in);

            int nombre = Integer.parseInt(p.getProperty("count", "0"));
            LocalDate aujourdhui = LocalDate.now();
            for (int i = 0; i < nombre; i++) {
                LocalDate date = LocalDate.parse(p.getProperty("date." + i));
                if (date.isBefore(aujourdhui)) {
                    continue;   // jour déjà passé : on l'ignore
                }
                jours.add(new Day(
                        date,
                        Double.parseDouble(p.getProperty("max." + i)),
                        Double.parseDouble(p.getProperty("min." + i)),
                        Integer.parseInt(p.getProperty("code." + i))));
            }
        } catch (IOException | RuntimeException e) {
            return new ArrayList<>();   // pas de copie, ou copie abîmée
        }
        return jours;
    }
}