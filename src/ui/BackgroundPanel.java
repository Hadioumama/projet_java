package ui;   // ce fichier est dans le dossier src/ui

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

// Le "mur" de la fenêtre : tous les autres panneaux sont posés dessus.
// Sans image, c'est un fond noir. Avec une image, elle remplit tout l'écran
// et un voile noir semi-transparent la assombrit pour que les textes restent lisibles.
public class BackgroundPanel extends JPanel {

    // Color(rouge, vert, bleu, opacité) : le dernier nombre va de 0 (invisible) à 255 (opaque)
    private static final Color VOILE = new Color(0, 0, 0, 140);

    private BufferedImage image = null;   // l'image d'origine
    private BufferedImage cache = null;   // l'image déjà redimensionnée à la taille du panneau

    public BackgroundPanel(String chemin) {
        setBackground(Color.BLACK);
        setImage(chemin);
    }

    // Change l'image de fond ; un chemin vide ou invalide donne un fond noir.
    public void setImage(String chemin) {
        image = null;
        cache = null;
        if (chemin != null && !chemin.isBlank()) {
            try {
                image = ImageIO.read(new File(chemin));   // renvoie null si le format n'est pas reconnu
            } catch (IOException e) {
                image = null;   // fichier introuvable
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // peint le fond noir
        if (image == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        // Redimensionner une grande image coûte cher : on le fait seulement si la taille a changé,
        // puis on réutilise le résultat (cache) à chaque redessin.
        if (cache == null
                || cache.getWidth() != getWidth()
                || cache.getHeight() != getHeight()) {
            reconstruireCache();
        }
        g.drawImage(cache, 0, 0, null);
    }

    // Prépare l'image à la taille exacte du panneau.
    private void reconstruireCache() {
        int largeur = getWidth();
        int hauteur = getHeight();
        cache = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = cache.createGraphics();   // un "crayon" qui dessine dans cette image
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // "Couvrir" : on prend le PLUS GRAND des deux rapports pour qu'il ne reste aucun bord vide
        // (l'inverse de SlidesPanel, qui prend le plus petit pour tout faire tenir).
        double echelle = Math.max(
                (double) largeur / image.getWidth(),
                (double) hauteur / image.getHeight());
        int w = (int) (image.getWidth() * echelle);
        int h = (int) (image.getHeight() * echelle);
        g2.drawImage(image, (largeur - w) / 2, (hauteur - h) / 2, w, h, null);

        g2.setColor(VOILE);                    // le voile sombre par-dessus
        g2.fillRect(0, 0, largeur, hauteur);
        g2.dispose();                          // on libère le "crayon"
    }
}