package ui;   // ce fichier est dans le dossier src/ui

import core.ClockListener;
import model.Slide;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Diaporama : affiche une diapositive à la fois (un texte ou une image) et passe à la suivante
// toutes les DUREE_SLIDE_SECONDES secondes.
// Comme ClockPanel, ce panneau n'a PAS de Timer : il écoute AppController (ClockListener).
public class SlidesPanel extends JPanel implements ClockListener {

    private static final int DUREE_SLIDE_SECONDES = 10;
    private static final int TAILLE_MAX_POLICE = 120;
    private static final int TAILLE_MIN_POLICE = 16;
    private static final int MARGE = 30;

    private List<Slide> slides = new ArrayList<>();
    private int indexCourant = 0;          // numéro de la diapositive affichée (0 = la première)
    private int secondesEcoulees = 0;      // secondes depuis le dernier changement
    private BufferedImage imageCourante = null;   // l'image de la diapositive, si c'en est une

    public SlidesPanel() {
        setBackground(Color.BLACK);
    }

    // Remplace toutes les diapositives et repart de la première.
    public void setSlides(List<Slide> nouvelles) {
        slides = new ArrayList<>(nouvelles);   // on garde une copie de la liste
        indexCourant = 0;
        secondesEcoulees = 0;
        chargerImageCourante();
        repaint();
    }

    // Appelée chaque seconde par AppController.
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        if (slides.size() <= 1) {
            return;   // une seule diapositive (ou aucune) : rien à faire défiler
        }
        secondesEcoulees++;
        if (secondesEcoulees >= DUREE_SLIDE_SECONDES) {
            secondesEcoulees = 0;
            // % (modulo) : après la dernière diapositive, on revient à la première
            indexCourant = (indexCourant + 1) % slides.size();
            chargerImageCourante();
            repaint();
        }
    }

    // Lit l'image de la diapositive courante une seule fois (et pas à chaque dessin).
    private void chargerImageCourante() {
        imageCourante = null;
        if (slides.isEmpty()) {
            return;
        }
        Slide slide = slides.get(indexCourant);
        if (slide.isImage()) {
            try {
                imageCourante = ImageIO.read(new File(slide.getContent()));
            } catch (IOException e) {
                imageCourante = null;   // fichier introuvable : on affichera son chemin en texte
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // efface l'ancien dessin
        if (slides.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (imageCourante != null) {
            dessinerImage(g2);
        } else {
            dessinerTexte(g2, slides.get(indexCourant).getContent());
        }
    }

    // Dessine l'image centrée, agrandie ou réduite pour tenir dans le panneau sans la déformer.
    private void dessinerImage(Graphics2D g2) {
        int largeur = getWidth();
        int hauteur = getHeight();

        // On garde le plus petit des deux rapports (comme pour ClockPanel).
        double echelle = Math.min(
                (double) largeur / imageCourante.getWidth(),
                (double) hauteur / imageCourante.getHeight());
        int w = (int) (imageCourante.getWidth() * echelle);
        int h = (int) (imageCourante.getHeight() * echelle);

        g2.drawImage(imageCourante, (largeur - w) / 2, (hauteur - h) / 2, w, h, null);
    }

    // Dessine un texte centré, sur plusieurs lignes, avec la plus grande police qui convient.
    private void dessinerTexte(Graphics2D g2, String texte) {
        int largeurMax = getWidth() - 2 * MARGE;
        int hauteurMax = getHeight() - 2 * MARGE;
        if (largeurMax <= 0 || hauteurMax <= 0) {
            return;
        }

        Font police = null;
        FontMetrics fm = null;
        List<String> lignes = null;

        // On essaie des polices de plus en plus petites jusqu'à ce que tout le texte tienne.
        for (int taille = TAILLE_MAX_POLICE; taille >= TAILLE_MIN_POLICE; taille -= 4) {
            police = new Font("SansSerif", Font.BOLD, taille);
            fm = g2.getFontMetrics(police);
            lignes = decouperEnLignes(texte, fm, largeurMax);
            if (lignes.size() * fm.getHeight() <= hauteurMax) {
                break;   // cette taille convient
            }
        }

        g2.setFont(police);
        g2.setColor(Color.WHITE);

        // Centrage vertical : même idée que ClockPanel (hauteur de la police + ascent).
        int hauteurTotale = lignes.size() * fm.getHeight();
        int y = (getHeight() - hauteurTotale) / 2 + fm.getAscent();
        for (String ligne : lignes) {
            int x = (getWidth() - fm.stringWidth(ligne)) / 2;   // centrage horizontal
            g2.drawString(ligne, x, y);
            y += fm.getHeight();   // on descend d'une ligne
        }
    }

    // Coupe un texte en lignes qui ne dépassent pas la largeur donnée (retour à la ligne entre les mots).
    private List<String> decouperEnLignes(String texte, FontMetrics fm, int largeurMax) {
        List<String> lignes = new ArrayList<>();
        StringBuilder ligne = new StringBuilder();

        for (String mot : texte.split("\\s+")) {   // "\\s+" = un ou plusieurs espaces
            String essai = ligne.length() == 0 ? mot : ligne + " " + mot;
            // Si le mot tient sur la ligne (ou si la ligne est vide), on l'ajoute.
            if (ligne.length() == 0 || fm.stringWidth(essai) <= largeurMax) {
                ligne = new StringBuilder(essai);
            } else {
                lignes.add(ligne.toString());     // la ligne est pleine : on la range
                ligne = new StringBuilder(mot);   // et le mot commence la suivante
            }
        }
        if (ligne.length() > 0) {
            lignes.add(ligne.toString());
        }
        return lignes;
    }
}