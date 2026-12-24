package ui;   // ce fichier est dans le dossier src/ui

import core.ClockListener;
import model.Settings;
import services.LanguageManager;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.HijrahChronology;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

// Bandeau du haut : le logo, le nom de la mosquée, la date du jour et la date hijri.
// Comme dans Tawkit, un double-clic sur le logo affiche l'écran noir.
// Il écoute AppController comme les autres panneaux, mais ne recalcule ses textes que quand le jour change.
public class DatePanel extends JPanel implements ClockListener {

    private static final Color OR = new Color(255, 200, 60);
    private static final Color FOND = new Color(0, 0, 0, 110);
    private static final Color BORD = new Color(255, 255, 255, 60);

    private final Settings settings;
    private final LanguageManager lang;

    private LocalDate jourAffiche = null;
    private String texteMosquee = "";
    private String texteGregorien = "";
    private String texteHijri = "";

    private BufferedImage logo = null;                  // l'image du logo, si on en a choisi une
    private Rectangle zoneLogo = new Rectangle();       // où le logo est dessiné (vide tant que rien n'est dessiné)
    private Runnable surDoubleClicLogo = null;          // ce qu'il faut faire au double-clic sur le logo

    public DatePanel(Settings settings, LanguageManager lang) {
        this.settings = settings;
        this.lang = lang;
        setOpaque(false);   // la barre arrondie est dessinée dans paintComponent

        // Double-clic sur le logo : on exécute l'action donnée par MainFrame (afficher l'écran noir)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && surDoubleClicLogo != null && zoneLogo.contains(e.getPoint())) {
                    surDoubleClicLogo.run();
                }
            }
        });

        rafraichir();
    }

    // Action à faire quand on double-clique sur le logo
    public void setOnLogoDoubleClick(Runnable action) {
        this.surDoubleClicLogo = action;
    }

    // Le rectangle occupé par le logo (une copie), pour savoir où cliquer
    public Rectangle zoneLogo() {
        return new Rectangle(zoneLogo);
    }

    // Recharge le logo et recalcule les textes (appelé aussi par MainFrame quand les paramètres ont changé)
    public void rafraichir() {
        chargerLogo();
        mettreAJour(LocalDate.now());
        repaint();
    }

    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        if (!dateActuelle.toLocalDate().equals(jourAffiche)) {   // nouveau jour
            mettreAJour(dateActuelle.toLocalDate());
            repaint();
        }
    }

    private void chargerLogo() {
        logo = null;
        String chemin = settings.getLogoPath();
        if (chemin != null && !chemin.isBlank()) {
            try {
                logo = ImageIO.read(new File(chemin));   // renvoie null si le format n'est pas reconnu
            } catch (IOException e) {
                logo = null;   // fichier introuvable : pas de logo
            }
        }
    }

    private void mettreAJour(LocalDate jour) {
        jourAffiche = jour;
        texteMosquee = settings.getMosqueName();
        texteGregorien = texteGregorien(jour, lang.getLanguage());
        texteHijri = texteHijri(jour, lang.getLanguage()) + " " + lang.get("date.hijriSuffix");
    }

    // ---------- Les textes de date (public static : on peut les tester sans fenêtre) ----------

    // Par exemple "Mercredi 16 décembre 2026" (français), "Wednesday, December 16, 2026" (anglais)
    public static String texteGregorien(LocalDate jour, String langue) {
        String texte = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
                .withLocale(locale(langue)).format(jour);
        return texte.isEmpty() ? texte : texte.substring(0, 1).toUpperCase() + texte.substring(1);
    }

    // Par exemple "7 rajab 1448" : même calendrier (Oumm al-Qora) que Java, mois dans la langue choisie
    public static String texteHijri(LocalDate jour, String langue) {
        return DateTimeFormatter.ofPattern("d MMMM y", locale(langue))
                .withChronology(HijrahChronology.INSTANCE).format(jour);
    }

    // En arabe, on garde les chiffres latins (16, 2026) comme partout ailleurs dans l'application
    private static Locale locale(String langue) {
        if ("ar".equals(langue)) {
            return Locale.forLanguageTag("ar-u-nu-latn");
        }
        return Locale.forLanguageTag(langue);
    }

    // ---------- Dessin ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        boolean gaucheADroite = getComponentOrientation().isLeftToRight();

        // La barre arrondie, semi-transparente
        int margeBarre = 8;
        int hauteurBarre = h - 12;
        g2.setColor(FOND);
        g2.fillRoundRect(margeBarre, 6, w - 2 * margeBarre, hauteurBarre, 30, 30);
        g2.setColor(BORD);
        g2.drawRoundRect(margeBarre, 6, w - 2 * margeBarre - 1, hauteurBarre - 1, 30, 30);

        // Le logo : même hauteur partout, largeur selon sa forme (au plus deux fois sa hauteur)
        int retrait = margeBarre + 24;   // distance entre le bord et les éléments des côtés
        int largeurLogo = 0;
        int hauteurLogo = 0;
        if (logo != null && logo.getWidth() > 0 && logo.getHeight() > 0) {
            int hauteurMax = hauteurBarre - 18;
            double echelle = Math.min((hauteurMax * 2.0) / logo.getWidth(), (double) hauteurMax / logo.getHeight());
            largeurLogo = Math.max(1, (int) Math.round(logo.getWidth() * echelle));
            hauteurLogo = Math.max(1, (int) Math.round(logo.getHeight() * echelle));
        }
        int placeLogo = (largeurLogo > 0) ? largeurLogo + 16 : 0;   // le logo et l'espace qui le suit

        // Taille des textes : on part d'une taille liée à la hauteur, puis on la réduit tant que les trois
        // textes ne tiennent pas (le texte du centre ne doit jamais toucher ceux des côtés).
        int ecart = 30;   // espace minimal entre deux textes
        int taille = (int) (hauteurBarre * 0.46);
        Font policeMosquee = null;
        Font policeDate = null;
        FontMetrics fmMosquee = null;
        FontMetrics fmDate = null;
        while (taille >= 12) {
            policeMosquee = new Font("SansSerif", Font.BOLD, taille);
            policeDate = new Font("SansSerif", Font.BOLD, taille);
            fmMosquee = g2.getFontMetrics(policeMosquee);
            fmDate = g2.getFontMetrics(policeDate);
            int largeurDebut = placeLogo + fmMosquee.stringWidth(texteMosquee);
            int plusGrandCote = Math.max(largeurDebut, fmDate.stringWidth(texteHijri));
            if (2 * plusGrandCote + fmDate.stringWidth(texteGregorien) + 2 * (retrait + ecart) <= w) {
                break;
            }
            taille--;
        }

        int yMosquee = 6 + (hauteurBarre - fmMosquee.getHeight()) / 2 + fmMosquee.getAscent();
        int yDate = 6 + (hauteurBarre - fmDate.getHeight()) / 2 + fmDate.getAscent();

        // 1. Le logo, tout au début (à gauche en français, à droite en arabe)
        if (largeurLogo > 0) {
            int xLogo = miroir(retrait, largeurLogo, w, gaucheADroite);
            int yLogo = 6 + (hauteurBarre - hauteurLogo) / 2;
            g2.drawImage(logo, xLogo, yLogo, largeurLogo, hauteurLogo, null);
            zoneLogo = new Rectangle(xLogo, yLogo, largeurLogo, hauteurLogo);
        } else {
            zoneLogo = new Rectangle();   // pas de logo : aucune zone cliquable
        }

        // 2. Le nom de la mosquée, après le logo, en doré
        g2.setFont(policeMosquee);
        g2.setColor(OR);
        int largeurMosquee = fmMosquee.stringWidth(texteMosquee);
        g2.drawString(texteMosquee, miroir(retrait + placeLogo, largeurMosquee, w, gaucheADroite), yMosquee);

        // 3. La date du jour, au centre
        g2.setFont(policeDate);
        g2.setColor(Color.WHITE);
        int largeurGregorien = fmDate.stringWidth(texteGregorien);
        g2.drawString(texteGregorien, (w - largeurGregorien) / 2, yDate);

        // 4. La date hijri, à la fin
        g2.setColor(new Color(215, 220, 230));
        int largeurHijri = fmDate.stringWidth(texteHijri);
        g2.drawString(texteHijri, miroir(w - retrait - largeurHijri, largeurHijri, w, gaucheADroite), yDate);

        g2.dispose();
    }

    // En arabe, tout se lit de droite à gauche : la position x est inversée.
    private int miroir(int position, int largeur, int largeurTotale, boolean gaucheADroite) {
        return gaucheADroite ? position : largeurTotale - position - largeur;
    }
}