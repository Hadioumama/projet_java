package ui;   // ce fichier est dans le dossier src/ui

import core.ClockListener;

import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Écran noir : tout est noir, sauf l'heure en grand dans la partie haute (comme Tawkit).
// Il est posé sur la "vitre" de la fenêtre (glass pane). Un clic le fait disparaître.
// Comme ClockPanel, il n'a PAS de Timer : il écoute AppController (ClockListener).
public class BlackScreenPanel extends JPanel implements ClockListener {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Texte modèle pour mesurer : tous les chiffres ont à peu près la même largeur,
    // donc la taille de l'heure ne "tremble" pas d'une seconde à l'autre.
    private static final String TEXTE_MODELE = "88:88:88";
    private static final int TAILLE_REFERENCE = 100;

    private static final double LARGEUR_MAX = 0.80;          // l'heure occupe au plus 80 % de la largeur
    private static final double HAUTEUR_MAX = 0.35;          // et au plus 35 % de la hauteur
    private static final double POSITION_VERTICALE = 0.38;   // son centre est à 38 % de la hauteur

    private String texteHeure = LocalDateTime.now().format(FORMAT);

    public BlackScreenPanel() {
        setBackground(Color.BLACK);
        setOpaque(true);   // opaque : il cache vraiment tout ce qui est dessous

        // Un clic n'importe où fait disparaître l'écran noir.
        // Cet écouteur sert aussi à "avaler" les clics : sans lui, ils passeraient à travers
        // et déclencheraient les panneaux cachés dessous.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setVisible(false);
            }
        });
    }

    // Appelée chaque seconde par AppController.
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        texteHeure = dateActuelle.format(FORMAT);
        if (isVisible()) {
            repaint();   // inutile de redessiner un écran qui n'est pas affiché
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // peint le fond noir
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Même méthode que ClockPanel : on mesure avec une police de référence,
        // puis on la grossit ou on la réduit pour que l'heure tienne dans la zone prévue.
        Font reference = new Font("Serif", Font.BOLD, TAILLE_REFERENCE);
        FontMetrics fmReference = g2.getFontMetrics(reference);
        double rapportLargeur = (getWidth() * LARGEUR_MAX) / fmReference.stringWidth(TEXTE_MODELE);
        double rapportHauteur = (getHeight() * HAUTEUR_MAX) / fmReference.getHeight();
        float taille = (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur));

        Font police = reference.deriveFont(taille);
        FontMetrics fm = g2.getFontMetrics(police);   // la mesure de la police réellement dessinée
        g2.setFont(police);
        g2.setColor(Color.WHITE);

        int x = (getWidth() - fm.stringWidth(texteHeure)) / 2;                // centré horizontalement
        int centreY = (int) (getHeight() * POSITION_VERTICALE);               // position voulue du centre
        int y = centreY - fm.getHeight() / 2 + fm.getAscent();                // ligne de base du texte
        g2.drawString(texteHeure, x, y);
    }
}