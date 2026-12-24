package model;

public class Settings {

    // Numéro de chaque prière (même ordre que TAWKIT et que Prayer.Type)
    public static final int FAJR = 0;
    public static final int SHRQ = 1;   // lever du soleil
    public static final int DOHR = 2;
    public static final int ASSR = 3;
    public static final int MGRB = 4;
    public static final int ISHA = 5;
    public static final int NB_PRIERES = 6;

    private String mosqueName;
    private String city;
    private double latitude;
    private double longitude;
    private String timeZone;     // ex : "Africa/Casablanca"
    private double fajrAngle;    // angle du soleil sous l'horizon pour le Fajr
    private double ishaAngle;    // idem pour l'Isha
    private String language;
    private String backgroundPath;   // chemin de l'image de fond ("" = fond noir)
    private String logoPath;         // chemin du logo de la mosquée ("" = pas de logo)
    private int reminderMinutes;     // le rappel démarre X minutes avant chaque prière
    private int reminderSeconds;     // durée d'affichage du rappel, en secondes
    private double asrFactor;        // calcul de l'Asr : 1.0 (standard) ou 2.0 (hanafite)
    private int[] adjustments;   // ajustement en minutes, une case par prière
    private int[] iqama;         // délai d'iqama en minutes, une case par prière

    // Valeurs par défaut (premier lancement, ou fichier absent)
    public Settings() {
        this.mosqueName = "Ma Mosquée";
        this.city = "Fes";
        this.latitude = 34.03;
        this.longitude = -5.00;
        this.timeZone = "Africa/Casablanca";
        this.fajrAngle = 19.0;
        this.ishaAngle = 17.0;
        this.language = "fr";
        this.backgroundPath = "";
        this.logoPath = "";
        this.reminderMinutes = 15;
        this.reminderSeconds = 12;
        this.asrFactor = 1.0;
        this.adjustments = new int[NB_PRIERES];   // six 0
        this.iqama = new int[NB_PRIERES];
        iqama[FAJR] = 25;
        iqama[DOHR] = 15;
        iqama[ASSR] = 15;
        iqama[MGRB] = 10;
        iqama[ISHA] = 15;
    }

    // Getters
    public String getMosqueName() { return mosqueName; }
    public String getCity() { return city; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getTimeZone() { return timeZone; }
    public double getFajrAngle() { return fajrAngle; }
    public double getIshaAngle() { return ishaAngle; }
    public String getLanguage() { return language; }
    public String getBackgroundPath() { return backgroundPath; }
    public String getLogoPath() { return logoPath; }
    public int getReminderMinutes() { return reminderMinutes; }
    public int getReminderSeconds() { return reminderSeconds; }
    public double getAsrFactor() { return asrFactor; }
    public int getAdjustment(int prayer) { return adjustments[prayer]; }
    public int getIqama(int prayer) { return iqama[prayer]; }

    // Setters
    public void setMosqueName(String mosqueName) { this.mosqueName = mosqueName; }
    public void setCity(String city) { this.city = city; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setTimeZone(String timeZone) { this.timeZone = timeZone; }
    public void setFajrAngle(double fajrAngle) { this.fajrAngle = fajrAngle; }
    public void setIshaAngle(double ishaAngle) { this.ishaAngle = ishaAngle; }
    public void setLanguage(String language) { this.language = language; }
    public void setBackgroundPath(String backgroundPath) {
        this.backgroundPath = (backgroundPath == null) ? "" : backgroundPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = (logoPath == null) ? "" : logoPath;
    }

    // Math.max(0, x) : on refuse les valeurs négatives
    public void setReminderMinutes(int reminderMinutes) {
        this.reminderMinutes = Math.max(0, reminderMinutes);
    }

    // Au moins 1 seconde, sinon le rappel ne serait jamais visible
    public void setReminderSeconds(int reminderSeconds) {
        this.reminderSeconds = Math.max(1, reminderSeconds);
    }

    // Seules deux valeurs existent : 1.0 ou 2.0
    public void setAsrFactor(double asrFactor) {
        this.asrFactor = (asrFactor >= 1.5) ? 2.0 : 1.0;
    }
    public void setAdjustment(int prayer, int minutes) { adjustments[prayer] = minutes; }
    public void setIqama(int prayer, int minutes) { iqama[prayer] = minutes; }
}