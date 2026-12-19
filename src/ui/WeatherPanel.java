package ui;

import core.ClockListener;
import model.City;
import model.Settings;
import services.CityManager;
import services.LanguageManager;
import services.WeatherService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeatherPanel extends JPanel implements ClockListener {

    private static final int MINUTES_ENTRE_ESSAIS = 10;

    // Les couleurs de la carte et des icônes, rangées au même endroit
    private static final Color FOND_CARTE = new Color(12, 14, 20, 200);   // noir bleuté, un peu transparent
    private static final Color OR = new Color(255, 200, 60);
    private static final Color CHAUD = new Color(255, 170, 90);          // température maximale
    private static final Color FROID = new Color(130, 195, 255);         // température minimale
    private static final Color SOLEIL = new Color(255, 196, 55);
    private static final Color NUAGE_CLAIR = new Color(215, 222, 235);
    private static final Color NUAGE_SOMBRE = new Color(140, 150, 168);
    private static final Color PLUIE = new Color(90, 165, 255);
    private static final Color ECLAIR = new Color(255, 214, 60);

    private final Settings settings;
    private final LanguageManager lang;
    private final WeatherService service = new WeatherService();
    private final List<City> villes = new CityManager().load();   // pour traduire le nom de la ville

    private final JLabel titre = new JLabel("", SwingConstants.CENTER);
    private final JPanel liste = new JPanel(new GridLayout(0, 1, 0, 0));
    private final JLabel credit = new JLabel("", SwingConstants.CENTER);

    private LocalDateTime dernierEssai = null;   // dernière demande de mise à jour
    private boolean aDesDonnees = false;         // a-t-on des prévisions à l'écran ?

    public WeatherPanel(Settings settings, LanguageManager lang) {
        this.settings = settings;
        this.lang = lang;

        setLayout(new BorderLayout(0, 8));
        setOpaque(false);   // la carte arrondie est dessinée dans paintComponent
        setBorder(BorderFactory.createEmptyBorder(18, 16, 12, 16));

        titre.setFont(new Font("SansSerif", Font.BOLD, 30));
        titre.setForeground(Color.WHITE);
        titre.setText(nomVille());

        liste.setOpaque(false);

        credit.setFont(new Font("SansSerif", Font.PLAIN, 12));
        credit.setForeground(Color.GRAY);
        credit.setText(lang.get("weather.credit"));

        add(titre, BorderLayout.NORTH);
        add(liste, BorderLayout.CENTER);
        add(credit, BorderLayout.SOUTH);

        afficherMessage(lang.get("weather.loading"));
    }

    // Dessine le fond : un rectangle aux coins arrondis, légèrement transparent.
    // Le panneau est transparent (setOpaque(false)) : c'est à nous de peindre son fond.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();   // une copie : on ne modifie pas le crayon d'origine
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(FOND_CARTE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }

    // Le nom de la ville dans la langue choisie : "Fes" devient "Fès" en français et "فاس" en arabe.
    // Une ville tapée à la main (absente de la liste) est affichée telle quelle.
    private String nomVille() {
        for (City ville : villes) {
            if (ville.getName().equalsIgnoreCase(settings.getCity())) {
                return ville.getName(lang.getLanguage());
            }
        }
        return settings.getCity();
    }

    // Appelé chaque seconde par AppController
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        boolean nouveauJour = dernierEssai == null
                || !dateActuelle.toLocalDate().equals(dernierEssai.toLocalDate());
        boolean reessayer = !aDesDonnees && dernierEssai != null
                && Duration.between(dernierEssai, dateActuelle).toMinutes() >= MINUTES_ENTRE_ESSAIS;

        if (nouveauJour || reessayer) {
            dernierEssai = dateActuelle;
            rafraichir();
        }
    }

    // Recharger les prévisions (public : MainFrame l'appelle quand la ville change)
    public void rafraichir() {
        new SwingWorker<List<WeatherService.Day>, Void>() {
            @Override
            protected List<WeatherService.Day> doInBackground() {
                // exécuté en arrière-plan : la fenêtre ne se fige pas
                return service.load(settings.getLatitude(), settings.getLongitude());
            }

            @Override
            protected void done() {
                // exécuté ensuite dans le thread de Swing : on peut modifier l'écran
                try {
                    afficher(get());
                } catch (Exception e) {
                    afficher(new ArrayList<>());
                }
            }
        }.execute();
    }

    // ---------- Affichage ----------

    private void afficher(List<WeatherService.Day> jours) {
        aDesDonnees = !jours.isEmpty();
        titre.setText(nomVille());

        if (jours.isEmpty()) {
            afficherMessage(lang.get("weather.unavailable"));
            return;
        }

        liste.removeAll();
        Locale locale = Locale.forLanguageTag(lang.getLanguage());
        for (int i = 0; i < jours.size(); i++) {
            WeatherService.Day jour = jours.get(i);

            String nomJour = jour.date().getDayOfWeek().getDisplayName(TextStyle.SHORT, locale);
            String cle = WeatherService.cleTexte(jour.code());   // par exemple "weather.rain"
            String ciel = lang.get(cle);                         // le texte traduit
            String tMin = Math.round(jour.tempMin()) + "°";
            String tMax = Math.round(jour.tempMax()) + "°";

            // i == 0 : le premier jour est aujourd'hui ; la dernière ligne n'a pas de trait de séparation
            liste.add(new LigneMeteo(nomJour, cle, ciel, tMin, tMax, i == 0, i == jours.size() - 1));
        }
        actualiser();
    }

    private void afficherMessage(String texte) {
        liste.removeAll();
        JLabel message = new JLabel(texte, SwingConstants.CENTER);
        message.setForeground(Color.GRAY);
        message.setFont(new Font("SansSerif", Font.PLAIN, 20));
        liste.add(message);
        actualiser();
    }

    // Demander à Swing de refaire la mise en page
    private void actualiser() {
        applyComponentOrientation(getComponentOrientation());
        revalidate();
        repaint();
    }

    // ---------- Une ligne de prévision, dessinée à la main ----------

    // Jour et état du ciel à gauche, icône au milieu, températures à droite.
    private static class LigneMeteo extends JPanel {

        private final String nomJour;
        private final String cle;
        private final String ciel;
        private final String tMin;
        private final String tMax;
        private final boolean aujourdhui;
        private final boolean derniere;

        LigneMeteo(String nomJour, String cle, String ciel, String tMin, String tMax,
                   boolean aujourdhui, boolean derniere) {
            this.nomJour = nomJour;
            this.cle = cle;
            this.ciel = ciel;
            this.tMin = tMin;
            this.tMax = tMax;
            this.aujourdhui = aujourdhui;
            this.derniere = derniere;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean gaucheADroite = getComponentOrientation().isLeftToRight();

            // La ligne d'aujourd'hui est mise en valeur par un rectangle clair et arrondi
            if (aujourdhui) {
                g2.setColor(new Color(255, 255, 255, 32));
                g2.fillRoundRect(0, 2, w, h - 4, 22, 22);
            }

            int marge = 14;
            int tailleIcone = Math.max(16, Math.min(h - 14, 50));
            int tailleTexte = Math.max(12, Math.min(26, h / 3));   // les polices suivent la hauteur de la ligne

            Font policeJour = new Font("SansSerif", Font.BOLD, tailleTexte);
            Font policeCiel = new Font("SansSerif", Font.PLAIN, Math.max(10, tailleTexte * 3 / 5));
            FontMetrics fmJour = g2.getFontMetrics(policeJour);
            FontMetrics fmCiel = g2.getFontMetrics(policeCiel);

            // 1. Bloc de gauche : le jour, et sous lui l'état du ciel
            int hauteurBloc = fmJour.getHeight() + fmCiel.getHeight();
            int yJour = (h - hauteurBloc) / 2 + fmJour.getAscent();
            int yCiel = (h - hauteurBloc) / 2 + fmJour.getHeight() + fmCiel.getAscent();

            g2.setFont(policeJour);
            g2.setColor(aujourdhui ? OR : Color.WHITE);
            g2.drawString(nomJour, miroir(marge, fmJour.stringWidth(nomJour), w, gaucheADroite), yJour);

            g2.setFont(policeCiel);
            g2.setColor(new Color(190, 196, 208));
            g2.drawString(ciel, miroir(marge, fmCiel.stringWidth(ciel), w, gaucheADroite), yCiel);

            // 2. L'icône, au milieu (laisse de la place aux températures à droite)
            int xIcone = w / 2 - tailleIcone / 2 - w / 24;   // au milieu, un peu vers le bord du texte
            dessinerIcone(g2, cle, miroir(xIcone, tailleIcone, w, gaucheADroite),
                    (h - tailleIcone) / 2, tailleIcone);

            // 3. Les températures à droite : la maximale (chaude) puis la minimale (froide)
            Font policeTemp = new Font("SansSerif", Font.BOLD, tailleTexte);
            FontMetrics fmTemp = g2.getFontMetrics(policeTemp);
            int largeurMax = fmTemp.stringWidth(tMax);
            int largeurMin = fmTemp.stringWidth(tMin);
            int ecart = 10;
            int xTemp = w - marge - (largeurMax + ecart + largeurMin);   // position si on lit de gauche à droite
            int yTemp = (h - fmTemp.getHeight()) / 2 + fmTemp.getAscent();

            g2.setFont(policeTemp);
            g2.setColor(CHAUD);
            g2.drawString(tMax, miroir(xTemp, largeurMax, w, gaucheADroite), yTemp);
            g2.setColor(FROID);
            g2.drawString(tMin, miroir(xTemp + largeurMax + ecart, largeurMin, w, gaucheADroite), yTemp);

            // Un trait fin sous chaque ligne, sauf la dernière
            if (!derniere) {
                g2.setColor(new Color(255, 255, 255, 24));
                g2.drawLine(marge, h - 1, w - marge, h - 1);
            }
            g2.dispose();
        }

        // En arabe, tout se lit de droite à gauche : la position x est inversée.
        // position = place de l'élément quand on lit de gauche à droite ; largeur = sa largeur.
        private int miroir(int position, int largeur, int largeurTotale, boolean gaucheADroite) {
            return gaucheADroite ? position : largeurTotale - position - largeur;
        }
    }

    // ---------- Les icônes, dessinées avec des formes (aucun fichier image) ----------

    // Dessine l'icône qui correspond à la clé de texte (la même que celle du fichier de langue).
    // (x, y) = coin haut-gauche du carré d'icône ; s = côté du carré.
    private static void dessinerIcone(Graphics2D g, String cle, int x, int y, int s) {
        switch (cle) {
            case "weather.clear":
                soleil(g, x, y, s);
                break;
            case "weather.fog":
                nuage(g, x, y, s, NUAGE_CLAIR);
                brume(g, x, y, s);
                break;
            case "weather.rain":
                nuage(g, x, y, s, NUAGE_SOMBRE);
                pluie(g, x, y, s);
                break;
            case "weather.snow":
                nuage(g, x, y, s, NUAGE_CLAIR);
                neige(g, x, y, s);
                break;
            case "weather.storm":
                nuage(g, x, y, s, NUAGE_SOMBRE);
                eclair(g, x, y, s);
                break;
            default:   // "weather.cloudy" et tout état inconnu
                nuage(g, x, y, s, NUAGE_CLAIR);
                break;
        }
    }

    private static void soleil(Graphics2D g, int x, int y, int s) {
        int cx = x + s / 2;
        int cy = y + s / 2;
        int rayon = (int) (s * 0.22);
        g.setColor(SOLEIL);
        g.fillOval(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon);

        // 8 rayons, un tous les 45 degrés
        g.setStroke(new BasicStroke(Math.max(2f, s / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = 0; k < 8; k++) {
            double angle = Math.toRadians(k * 45);
            int x1 = cx + (int) (Math.cos(angle) * s * 0.32);
            int y1 = cy + (int) (Math.sin(angle) * s * 0.32);
            int x2 = cx + (int) (Math.cos(angle) * s * 0.46);
            int y2 = cy + (int) (Math.sin(angle) * s * 0.46);
            g.drawLine(x1, y1, x2, y2);
        }
    }

    // Un nuage = trois cercles et un rectangle aux coins arrondis
    private static void nuage(Graphics2D g, int x, int y, int s, Color couleur) {
        g.setColor(couleur);
        g.fillOval(x + (int) (s * 0.08), y + (int) (s * 0.30), (int) (s * 0.38), (int) (s * 0.38));
        g.fillOval(x + (int) (s * 0.26), y + (int) (s * 0.14), (int) (s * 0.46), (int) (s * 0.46));
        g.fillOval(x + (int) (s * 0.50), y + (int) (s * 0.28), (int) (s * 0.42), (int) (s * 0.42));
        g.fillRoundRect(x + (int) (s * 0.20), y + (int) (s * 0.42),
                (int) (s * 0.60), (int) (s * 0.26), (int) (s * 0.26), (int) (s * 0.26));
    }

    private static void pluie(Graphics2D g, int x, int y, int s) {
        g.setColor(PLUIE);
        g.setStroke(new BasicStroke(Math.max(2f, s / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            int px = x + (int) (s * (0.30 + 0.20 * i));
            int py = y + (int) (s * 0.78);
            g.drawLine(px, py, px - (int) (s * 0.07), py + (int) (s * 0.20));   // un trait un peu penché
        }
    }

    private static void neige(Graphics2D g, int x, int y, int s) {
        g.setColor(Color.WHITE);
        int d = Math.max(3, (int) (s * 0.11));
        for (int i = 0; i < 3; i++) {
            g.fillOval(x + (int) (s * (0.28 + 0.20 * i)), y + (int) (s * 0.80), d, d);
        }
    }

    private static void brume(Graphics2D g, int x, int y, int s) {
        g.setColor(NUAGE_CLAIR);
        g.setStroke(new BasicStroke(Math.max(2f, s / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 2; i++) {
            int py = y + (int) (s * (0.80 + 0.13 * i));
            g.drawLine(x + (int) (s * 0.15), py, x + (int) (s * 0.85), py);
        }
    }

    // L'éclair : un polygone (une liste de points reliés entre eux)
    private static void eclair(Graphics2D g, int x, int y, int s) {
        double[] px = {0.56, 0.40, 0.50, 0.44, 0.66, 0.55, 0.62};
        double[] py = {0.62, 0.84, 0.84, 1.00, 0.74, 0.74, 0.62};
        Polygon forme = new Polygon();
        for (int i = 0; i < px.length; i++) {
            forme.addPoint(x + (int) (s * px[i]), y + (int) (s * py[i]));
        }
        g.setColor(ECLAIR);
        g.fillPolygon(forme);
    }
}