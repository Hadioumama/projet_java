package ui;

import services.LanguageManager;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TickerPanel extends JPanel {

    private enum Mode { HADITH, ANNONCES }

    private static final String FICHIER_AHADITH = "src/resources/data/ahadith.txt";
    private static final int PAS_ANIMATION_MS = 30;     // une image toutes les 30 ms
    private static final int PIXELS_PAR_IMAGE = 2;      // vitesse du défilement
    private static final int SECONDES_PAR_HADITH = 20;

    private final LanguageManager lang;
    private final List<String> ahadith = new ArrayList<>();
    private final List<String> annonces = new ArrayList<>();

    private Mode mode = Mode.HADITH;
    private int indexHadith = 0;
    private int compteurImages = 0;
    private int decalage = 0;   // distance déjà parcourue par le texte défilant

    public TickerPanel(LanguageManager lang) {
        this.lang = lang;
        setBackground(new Color(20, 20, 20));
        chargerAhadith();

        // Un clic sur le bandeau : on change de mode
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                basculer();
            }
        });

        // Animation : voir la remarque sur le timer plus bas
        new Timer(PAS_ANIMATION_MS, e -> animer()).start();
    }

    // ---------- Méthodes publiques ----------

    public void setAnnonces(List<String> textes) {
        annonces.clear();
        annonces.addAll(textes);
        decalage = 0;
        repaint();
    }

    public void basculer() {
        mode = (mode == Mode.HADITH) ? Mode.ANNONCES : Mode.HADITH;
        decalage = 0;
        compteurImages = 0;
        repaint();
    }

    // Pour le clic sur l'iqama d'Isha (panneau de A)
    public void hadithSuivant() {
        if (!ahadith.isEmpty()) {
            indexHadith = (indexHadith + 1) % ahadith.size();
            compteurImages = 0;
            repaint();
        }
    }

    // ---------- Animation ----------

    private void animer() {
        if (mode == Mode.HADITH) {
            compteurImages++;
            int imagesParHadith = SECONDES_PAR_HADITH * 1000 / PAS_ANIMATION_MS;
            if (compteurImages >= imagesParHadith) {
                hadithSuivant();
            }
        } else if (!annonces.isEmpty()) {
            decalage += PIXELS_PAR_IMAGE;
            int largeur = getFontMetrics(creerPolice()).stringWidth(texteAnnonces());
            // le texte est entièrement sorti : il recommence
            if (decalage > getWidth() + largeur) {
                decalage = 0;
            }
            repaint();
        }
    }

    // ---------- Dessin ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);

        if (mode == Mode.HADITH) {
            dessinerHadith(g2);
        } else {
            dessinerAnnonces(g2);
        }
    }

    // Hadith : texte centré, réduit s'il est trop large
    private void dessinerHadith(Graphics2D g2) {
        if (ahadith.isEmpty()) {
            return;
        }
        String texte = ahadith.get(indexHadith);
        Font police = creerPolice();
        FontMetrics fm = g2.getFontMetrics(police);
        while (fm.stringWidth(texte) > getWidth() - 40 && police.getSize() > 10) {
            police = police.deriveFont((float) (police.getSize() - 2));
            fm = g2.getFontMetrics(police);
        }
        g2.setFont(police);
        int x = (getWidth() - fm.stringWidth(texte)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(texte, x, y);
    }

    // Annonces : texte qui défile
    private void dessinerAnnonces(Graphics2D g2) {
        if (annonces.isEmpty()) {
            return;
        }
        String texte = texteAnnonces();
        Font police = creerPolice();
        g2.setFont(police);
        FontMetrics fm = g2.getFontMetrics();
        int largeur = fm.stringWidth(texte);

        int x;
        if (lang.isRightToLeft()) {
            x = decalage - largeur;          // arabe : défile vers la droite
        } else {
            x = getWidth() - decalage;       // sinon : défile vers la gauche
        }
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(texte, x, y);
    }

    // ---------- Outils ----------

    private Font creerPolice() {
        int taille = Math.max(14, (int) (getHeight() * 0.5));
        return new Font("SansSerif", Font.BOLD, taille);
    }

    private String texteAnnonces() {
        return String.join("      •      ", annonces);
    }

    private void chargerAhadith() {
        try {
            for (String ligne : Files.readAllLines(
                    Paths.get(FICHIER_AHADITH), StandardCharsets.UTF_8)) {
                String propre = ligne.trim();
                if (!propre.isEmpty() && !propre.startsWith("#")) {
                    ahadith.add(propre);
                }
            }
        } catch (IOException e) {
            System.err.println("Ahadith introuvables : " + e.getMessage());
        }
    }
}