import core.AzkarSession;
import core.StateManager;
import model.City;
import model.Prayer;
import model.Settings;
import model.Slide;
import services.AnnouncementManager;
import services.AuthService;
import services.AzkarManager;
import services.CityManager;
import services.LanguageManager;
import services.SettingsManager;
import ui.DatePanel;
import ui.PrayerTimesPanel;

import java.awt.ComponentOrientation;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.TreeSet;

// Vérifications automatiques de la partie "paramètres, compte, annonces, villes, langues".
// Aucun outil à installer : on lance ce programme comme un autre, et il dit ce qui marche ou pas.
// Les fichiers de test sont créés dans un dossier temporaire : tes vrais fichiers ne sont pas touchés.
public class SelfCheck {

    private static int reussies = 0;
    private static int echouees = 0;
    private static Path dossier;   // dossier temporaire pour les fichiers de test

    public static void main(String[] args) throws Exception {
        dossier = Files.createTempDirectory("selfcheck");

        testParametres();
        testCompteAdmin();
        testAnnonces();
        testVilles();
        testDiapositives();
        testAzkar();
        testPanneaux();
        testLangues();

        System.out.println();
        System.out.println(reussies + " vérifications réussies, " + echouees + " échouées");
        if (echouees > 0) {
            System.exit(1);
        }
    }

    // Affiche OK ou ECHEC pour une vérification
    private static void verifier(String nom, boolean condition) {
        if (condition) {
            reussies++;
            System.out.println("  OK     " + nom);
        } else {
            echouees++;
            System.out.println("  ECHEC  " + nom);
        }
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("== " + texte);
    }

    // ---------- Settings et SettingsManager ----------

    private static void testParametres() throws IOException {
        titre("Paramètres (Settings + SettingsManager)");

        Path fichier = dossier.resolve("settings.properties");
        SettingsManager gestionnaire = new SettingsManager(fichier.toString());

        Settings s = new Settings();
        s.setMosqueName("Mosquée Test");
        s.setCity("Rabat");
        s.setLatitude(34.02);
        s.setLongitude(-6.84);
        s.setTimeZone("Africa/Casablanca");
        s.setFajrAngle(18.5);
        s.setIshaAngle(17.5);
        s.setLanguage("ar");
        s.setBackgroundPath("C:\\Users\\test\\photo.png");
        s.setLogoPath("C:\\Users\\test\\logo.png");
        s.setAsrFactor(2.0);
        s.setReminderMinutes(20);
        s.setReminderSeconds(8);
        s.setAdjustment(Settings.DOHR, 3);
        s.setIqama(Settings.FAJR, 30);

        verifier("la sauvegarde réussit", gestionnaire.save(s));

        Settings r = gestionnaire.load();
        verifier("nom avec accent conservé", "Mosquée Test".equals(r.getMosqueName()));
        verifier("ville conservée", "Rabat".equals(r.getCity()));
        verifier("latitude et longitude conservées", r.getLatitude() == 34.02 && r.getLongitude() == -6.84);
        verifier("fuseau horaire conservé", "Africa/Casablanca".equals(r.getTimeZone()));
        verifier("angles conservés", r.getFajrAngle() == 18.5 && r.getIshaAngle() == 17.5);
        verifier("langue conservée", "ar".equals(r.getLanguage()));
        verifier("chemin Windows conservé (antislash et deux-points)",
                "C:\\Users\\test\\photo.png".equals(r.getBackgroundPath()));
        verifier("logo conservé", "C:\\Users\\test\\logo.png".equals(r.getLogoPath()));
        verifier("facteur de l'Asr conservé", r.getAsrFactor() == 2.0);
        verifier("rappel conservé", r.getReminderMinutes() == 20 && r.getReminderSeconds() == 8);
        verifier("ajustement du Dohr conservé", r.getAdjustment(Settings.DOHR) == 3);
        verifier("iqama du Fajr conservée", r.getIqama(Settings.FAJR) == 30);

        Settings defaut = new SettingsManager(dossier.resolve("absent.properties").toString()).load();
        verifier("fichier absent : valeurs par défaut", "Fes".equals(defaut.getCity()));

        Files.writeString(dossier.resolve("mauvais.properties"),
                "latitude=abc\nadjustment.2=xyz\nreminderMinutes=\n");
        Settings mauvais = new SettingsManager(dossier.resolve("mauvais.properties").toString()).load();
        verifier("latitude invalide : valeur par défaut", mauvais.getLatitude() == 34.03);
        verifier("ajustement invalide : valeur par défaut", mauvais.getAdjustment(2) == 0);
        verifier("nombre vide : valeur par défaut", mauvais.getReminderMinutes() == 15);

        Settings borne = new Settings();
        borne.setReminderMinutes(-5);
        borne.setReminderSeconds(0);
        borne.setAsrFactor(7.0);
        verifier("minutes négatives refusées", borne.getReminderMinutes() == 0);
        verifier("durée de rappel au moins 1 seconde", borne.getReminderSeconds() == 1);
        verifier("facteur de l'Asr limité à 1 ou 2", borne.getAsrFactor() == 2.0);
    }

    // ---------- AuthService ----------

    private static void testCompteAdmin() throws IOException {
        titre("Compte administrateur (AuthService)");

        Path fichier = dossier.resolve("admin.properties");
        AuthService auth = new AuthService(fichier.toString());

        verifier("aucun compte au départ", !auth.compteExiste());
        verifier("connexion impossible sans compte", !auth.login("admin", "admin"));
        verifier("mot de passe trop court refusé", !auth.creerCompte("admin", "abc"));
        verifier("identifiant vide refusé", !auth.creerCompte("   ", "motdepasse"));
        verifier("création du compte", auth.creerCompte("admin", "secret123"));
        verifier("le compte existe ensuite", auth.compteExiste());
        verifier("connexion correcte", auth.login("admin", "secret123"));
        verifier("mauvais mot de passe refusé", !auth.login("admin", "secret124"));
        verifier("mauvais identifiant refusé", !auth.login("root", "secret123"));
        verifier("identifiant et mot de passe null refusés", !auth.login(null, null));
        verifier("un deuxième compte ne remplace pas le premier", !auth.creerCompte("pirate", "pirate123"));
        verifier("le premier compte fonctionne toujours", auth.login("admin", "secret123"));

        String contenu = Files.readString(fichier);
        verifier("le mot de passe n'est pas écrit en clair dans le fichier", !contenu.contains("secret123"));
    }

    // ---------- AnnouncementManager ----------

    private static void testAnnonces() {
        titre("Annonces et diapositives (AnnouncementManager)");

        AnnouncementManager gestionnaire = new AnnouncementManager(
                dossier.resolve("annonces.txt").toString(),
                dossier.resolve("slides.txt").toString());

        verifier("premier lancement : deux annonces d'exemple", gestionnaire.loadAnnouncements().size() == 2);
        verifier("premier lancement : une diapositive d'exemple", gestionnaire.loadSlides().size() == 1);

        List<String> annonces = List.of("Première annonce", "مرحبا بكم", "Troisième annonce");
        verifier("sauvegarde des annonces", gestionnaire.saveAnnouncements(annonces));
        List<String> relues = gestionnaire.loadAnnouncements();
        verifier("3 annonces relues", relues.size() == 3);
        verifier("texte arabe conservé", "مرحبا بكم".equals(relues.get(1)));

        List<Slide> slides = new ArrayList<>();
        slides.add(new Slide("Bonjour"));
        slides.add(new Slide("C:\\images\\affiche.png"));
        verifier("sauvegarde des diapositives", gestionnaire.saveSlides(slides));
        List<Slide> slidesRelues = gestionnaire.loadSlides();
        verifier("2 diapositives relues", slidesRelues.size() == 2);
        verifier("la 2e est reconnue comme une image", slidesRelues.get(1).isImage());

        gestionnaire.saveAnnouncements(new ArrayList<>());
        verifier("liste vide enregistrée : elle reste vide", gestionnaire.loadAnnouncements().isEmpty());

        gestionnaire.reset();
        verifier("après la réinitialisation : exemples de retour", gestionnaire.loadAnnouncements().size() == 2);
    }

    // ---------- CityManager ----------

    private static void testVilles() throws IOException {
        titre("Liste des villes (CityManager)");

        Path fichier = dossier.resolve("cities.txt");
        Files.writeString(fichier,
                "# commentaire\n"
                + "Fes;34.03;-5.00;Africa/Casablanca\n"
                + "Mauvaise;abc;1;Europe/Paris\n"
                + "Trop;1;2\n"
                + "\n"
                + "Paris;48.85;2.35;Europe/Paris\n");

        List<City> villes = new CityManager(fichier.toString()).load();
        verifier("2 villes valides sur 6 lignes", villes.size() == 2);
        verifier("première ville : Fes", villes.get(0).getName().equals("Fes"));
        verifier("position et fuseau lus", villes.get(1).getLatitude() == 48.85
                && "Europe/Paris".equals(villes.get(1).getTimeZone()));

        List<City> parDefaut = new CityManager(dossier.resolve("absent.txt").toString()).load();
        verifier("fichier absent : une ville par défaut", parDefaut.size() == 1);

        // Format complet : un nom par langue
        Path complet = dossier.resolve("cities-complet.txt");
        Files.writeString(complet,
                "Fes;Fès;Fes;فاس;34.03;-5.0;Africa/Casablanca\n"
                + "Paris;Paris;Paris;باريس;48.85;2.35;Europe/Paris\n"
                + "Mauvaise;a;b;c;abc;1;UTC\n");
        List<City> completes = new CityManager(complet.toString()).load();
        verifier("format complet : 2 villes valides sur 3 lignes", completes.size() == 2);
        verifier("nom en français", "Fès".equals(completes.get(0).getName("fr")));
        verifier("nom en arabe", "فاس".equals(completes.get(0).getName("ar")));
        verifier("langue inconnue : le français", "Fès".equals(completes.get(0).getName("de")));
        verifier("l'identifiant ne change pas avec la langue", "Fes".equals(completes.get(0).getName()));
        verifier("format simple : le même nom pour toutes les langues", "Fes".equals(villes.get(0).getName("ar")));
    }

    // ---------- Slide ----------

    private static void testDiapositives() {
        titre("Diapositives (Slide)");

        verifier("PNG reconnu comme image", new Slide("a.png").isImage());
        verifier("JPG en majuscules reconnu", new Slide("PHOTO.JPG").isImage());
        verifier("JPEG reconnu", new Slide("a.jpeg").isImage());
        verifier("un texte n'est pas une image", !new Slide("Bienvenue").isImage());
        verifier("lien https reconnu", new Slide("https://exemple.com").isLink());
        verifier("un mot qui commence par http n'est pas un lien", !new Slide("httpbin").isLink());
        verifier("contenu null accepté", new Slide(null).getContent().isEmpty());
    }

    // ---------- Azkar après la prière ----------

    private static void testAzkar() throws IOException {
        titre("Azkar après la prière (AzkarManager + StateManager + AzkarSession)");

        // 1. Lecture du fichier des azkar
        Path fichier = dossier.resolve("azkar.txt");
        Files.writeString(fichier, "# commentaire\nسبحان الله\n\nالحمد لله\n");
        List<Slide> azkar = new AzkarManager(fichier.toString()).load();
        verifier("2 azkar lus (commentaire et ligne vide ignorés)", azkar.size() == 2);
        verifier("texte arabe conservé", "سبحان الله".equals(azkar.get(0).getContent()));
        verifier("fichier absent : liste vide",
                new AzkarManager(dossier.resolve("absent.txt").toString()).load().isEmpty());

        // 2. Scénario : adhan du Dohr à 13:00, iqama 15 min, prière 10 min, azkar 5 min
        LocalDateTime dohr = LocalDateTime.of(2026, 12, 14, 13, 0);
        StateManager etats = new StateManager();
        etats.setPrieres(List.of(new Prayer(Prayer.Type.DOHR, dohr)));
        etats.setDelaiIqama(Prayer.Type.DOHR, 15);

        int[] compteurs = {0, 0};   // [0] = nombre de débuts d'azkar, [1] = nombre de fins
        AzkarSession session = new AzkarSession(5, () -> compteurs[0]++, () -> compteurs[1]++);
        etats.addStateListener(session);

        boolean enCoursPendantPriere = false;
        boolean enCoursPendantAzkar = false;
        boolean termineApres = false;
        // On simule le temps seconde par seconde, comme AppController : l'état d'abord, puis les azkar.
        for (LocalDateTime t = dohr.minusMinutes(1); t.isBefore(dohr.plusMinutes(40)); t = t.plusSeconds(1)) {
            etats.onSecondChanged(t);
            session.onSecondChanged(t);
            if (t.equals(dohr.plusMinutes(20))) {
                enCoursPendantPriere = session.estEnCours();
            }
            if (t.equals(dohr.plusMinutes(27))) {
                enCoursPendantAzkar = session.estEnCours();
            }
            if (t.equals(dohr.plusMinutes(35))) {
                termineApres = !session.estEnCours();
            }
        }
        verifier("pas d'azkar pendant l'iqama et la prière (13:20)", !enCoursPendantPriere);
        verifier("azkar en cours juste après la prière (13:27)", enCoursPendantAzkar);
        verifier("azkar terminés au bout de 5 minutes (13:35)", termineApres);
        verifier("le début des azkar est signalé une seule fois", compteurs[0] == 1);
        verifier("la fin des azkar est signalée une seule fois", compteurs[1] == 1);

        // 3. Deux prières qui s'enchaînent : pas d'azkar entre les deux
        LocalDateTime maghrib = LocalDateTime.of(2026, 12, 14, 18, 0);
        StateManager etats2 = new StateManager();
        etats2.setPrieres(List.of(
                new Prayer(Prayer.Type.MGRB, maghrib),
                new Prayer(Prayer.Type.ISHA, maghrib.plusMinutes(20))));
        etats2.setDelaiIqama(Prayer.Type.MGRB, 10);
        etats2.setDelaiIqama(Prayer.Type.ISHA, 10);

        int[] compteurs2 = {0, 0};
        AzkarSession session2 = new AzkarSession(5, () -> compteurs2[0]++, () -> compteurs2[1]++);
        etats2.addStateListener(session2);
        for (LocalDateTime t = maghrib.minusMinutes(1); t.isBefore(maghrib.plusMinutes(35)); t = t.plusSeconds(1)) {
            etats2.onSecondChanged(t);
            session2.onSecondChanged(t);
        }
        verifier("Maghrib puis Isha enchaînées : aucun azkar entre les deux", compteurs2[0] == 0);
    }

    // ---------- Dessin des panneaux ----------

    // On dessine le panneau dans une image en mémoire (pas besoin de fenêtre) :
    // si le dessin plante, le test le dit.
    private static void testPanneaux() {
        titre("Dessin des panneaux (sans fenêtre)");

        BufferedImage image = new BufferedImage(1200, 250, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        PrayerTimesPanel tableau = new PrayerTimesPanel();
        tableau.setLanguageManager(new LanguageManager("fr"));
        tableau.setSize(1200, 250);

        // Au démarrage de l'application, le tableau est dessiné AVANT le premier calcul : liste vide
        boolean videSansErreur = true;
        try {
            tableau.paint(g);
        } catch (RuntimeException e) {
            videSansErreur = false;
            System.out.println("           erreur : " + e);
        }
        verifier("tableau des prières vide : dessin sans erreur (pas de division par zéro)", videSansErreur);

        LocalDateTime jour = LocalDateTime.of(2026, 12, 14, 0, 0);
        Prayer.Type[] types = {Prayer.Type.FAJR, Prayer.Type.SHRQ, Prayer.Type.DOHR,
                Prayer.Type.ASR, Prayer.Type.MGRB, Prayer.Type.ISHA};
        int[] heures = {5, 7, 12, 14, 17, 18};
        List<Prayer> six = new ArrayList<>();
        for (int i = 0; i < types.length; i++) {
            six.add(new Prayer(types[i], jour.withHour(heures[i]).withMinute(30)));
        }
        tableau.setPrieres(six);
        tableau.onSecondChanged(jour.withHour(13));   // la prochaine prière est l'Asr : sa carte est dorée

        boolean pleinSansErreur = true;
        try {
            tableau.paint(g);   // de gauche à droite
            tableau.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            tableau.paint(g);   // de droite à gauche (arabe)
        } catch (RuntimeException e) {
            pleinSansErreur = false;
            System.out.println("           erreur : " + e);
        }
        verifier("tableau avec 6 prières : dessin sans erreur dans les deux sens de lecture", pleinSansErreur);

        // Les textes de date du bandeau (15 décembre 2026 + 1 jour = 7 Rajab 1448)
        LocalDate jourTest = LocalDate.of(2026, 12, 16);
        String fr = DatePanel.texteGregorien(jourTest, "fr");
        String en = DatePanel.texteGregorien(jourTest, "en");
        String ar = DatePanel.texteGregorien(jourTest, "ar");
        verifier("date en français : commence par une majuscule", fr.startsWith("Mercredi") && fr.contains("2026"));
        verifier("date en anglais", en.startsWith("Wednesday") && en.contains("December"));
        verifier("date en arabe : mois en arabe, chiffres latins", ar.contains("ديسمبر") && ar.contains("2026"));
        verifier("date hijri en français", DatePanel.texteHijri(jourTest, "fr").equalsIgnoreCase("7 rajab 1448"));
        verifier("date hijri en anglais", "7 Rajab 1448".equals(DatePanel.texteHijri(jourTest, "en")));
        verifier("date hijri en arabe : le mois est traduit", DatePanel.texteHijri(jourTest, "ar").contains("رجب"));

        boolean bandeauSansErreur = true;
        try {
            BufferedImage bande = new BufferedImage(1400, 80, BufferedImage.TYPE_INT_RGB);
            Graphics2D gb = bande.createGraphics();
            DatePanel bandeau = new DatePanel(new Settings(), new LanguageManager("ar"));
            bandeau.setSize(1400, 80);
            bandeau.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            bandeau.paint(gb);
            bandeau.setSize(300, 80);   // très étroit : les textes doivent rétrécir sans erreur
            bandeau.paint(gb);
            gb.dispose();
        } catch (RuntimeException e) {
            bandeauSansErreur = false;
            System.out.println("           erreur : " + e);
        }
        verifier("bandeau de date : dessin sans erreur (arabe, et très étroit)", bandeauSansErreur);

        // Le logo : on fabrique une petite image, puis on dessine le bandeau avec
        try {
            File fichierLogo = dossier.resolve("logo.png").toFile();
            BufferedImage petit = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
            ImageIO.write(petit, "png", fichierLogo);

            Settings avecLogo = new Settings();
            avecLogo.setLogoPath(fichierLogo.getAbsolutePath());
            DatePanel bandeauLogo = new DatePanel(avecLogo, new LanguageManager("fr"));
            bandeauLogo.setSize(1400, 80);
            BufferedImage toile = new BufferedImage(1400, 80, BufferedImage.TYPE_INT_RGB);
            Graphics2D gl = toile.createGraphics();
            bandeauLogo.paint(gl);
            gl.dispose();

            Rectangle zone = bandeauLogo.zoneLogo();
            verifier("le logo est dessiné dans une zone non vide", !zone.isEmpty());

            int[] clics = {0};
            bandeauLogo.setOnLogoDoubleClick(() -> clics[0]++);
            int milieuX = zone.x + zone.width / 2;
            int milieuY = zone.y + zone.height / 2;
            bandeauLogo.dispatchEvent(new MouseEvent(bandeauLogo, MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(), 0, milieuX, milieuY, 2, false));
            verifier("double-clic sur le logo : l'action est déclenchée", clics[0] == 1);

            bandeauLogo.dispatchEvent(new MouseEvent(bandeauLogo, MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(), 0, milieuX, milieuY, 1, false));
            verifier("un seul clic sur le logo : rien ne se passe", clics[0] == 1);

            bandeauLogo.dispatchEvent(new MouseEvent(bandeauLogo, MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(), 0, 1300, milieuY, 2, false));
            verifier("double-clic ailleurs que sur le logo : rien ne se passe", clics[0] == 1);

            DatePanel sansLogo = new DatePanel(new Settings(), new LanguageManager("fr"));
            sansLogo.setSize(1400, 80);
            sansLogo.paint(toile.createGraphics());
            verifier("sans logo : aucune zone cliquable", sansLogo.zoneLogo().isEmpty());
        } catch (java.io.IOException e) {
            verifier("test du logo (création de l'image)", false);
        }
        g.dispose();
    }

    // ---------- Fichiers de langue ----------

    private static void testLangues() throws IOException {
        titre("Fichiers de langue (src/resources/i18n)");

        Properties fr = lire("src/resources/i18n/fr.properties");
        if (fr == null) {
            verifier("fr.properties trouvé (lance SelfCheck depuis la racine du projet)", false);
            return;
        }

        for (String langue : new String[] {"en", "ar"}) {
            Properties autre = lire("src/resources/i18n/" + langue + ".properties");
            if (autre == null) {
                verifier(langue + ".properties trouvé", false);
                continue;
            }

            // Les clés du français qui n'existent pas dans l'autre langue : texte non traduit
            TreeSet<String> manquantes = new TreeSet<>();
            for (String cle : fr.stringPropertyNames()) {
                if (!autre.containsKey(cle)) {
                    manquantes.add(cle);
                }
            }
            verifier(langue + " : toutes les clés du français sont traduites", manquantes.isEmpty());
            for (String cle : manquantes) {
                System.out.println("           manque dans " + langue + " : " + cle);
            }

            // Les clés de l'autre langue qui n'existent pas en français
            TreeSet<String> enTrop = new TreeSet<>();
            for (String cle : autre.stringPropertyNames()) {
                if (!fr.containsKey(cle)) {
                    enTrop.add(cle);
                }
            }
            verifier(langue + " : aucune clé absente du français", enTrop.isEmpty());
            for (String cle : enTrop) {
                System.out.println("           absente de fr : " + cle);
            }
        }
    }

    // Lit un fichier .properties en UTF-8 ; renvoie null s'il est introuvable
    private static Properties lire(String chemin) {
        Properties p = new Properties();
        try (BufferedReader in = Files.newBufferedReader(Paths.get(chemin), StandardCharsets.UTF_8)) {
            p.load(in);
            return p;
        } catch (IOException e) {
            return null;
        }
    }
}