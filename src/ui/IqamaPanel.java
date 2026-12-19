package ui;

import core.ClockListener;
import model.Prayer;
import services.LanguageManager;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.time.Duration;
import java.time.LocalDateTime;

public class IqamaPanel extends JPanel implements ClockListener {

    // Les attributs privés
    private Prayer priere = null;
    private LocalDateTime finIqama = null;
    private String texteReste = "--:--";
    private String texteEtiquette = "";
    private LanguageManager langue = null;
    private static final int TAILLE_REFERENCE = 100;
    private static final double MARGE = 0.9;
    private static final String MODELE_TEMPS = "88:88";

    // Les méthodes
    public IqamaPanel() {
        setBackground(Color.BLACK);
    }

    public void setLanguageManager(LanguageManager langue) {
        this.langue = langue;
    }

    public void setIqama(Prayer priere, LocalDateTime finIqama) {
        this.priere = priere;
        this.finIqama = finIqama;
    }

    // Transforme une durée en texte "minutes:secondes"
    private String formater(Duration d) {
        return String.format("%d:%02d", d.toMinutes(), d.toSecondsPart());
    }

    private String nomPriere(Prayer.Type type) {
        if (langue == null) {
            return type.name();
        }
        return langue.get("prayer." + type.name().toLowerCase());
    }

    // Le texte complet, par exemple "Iqama MAGHRIB".
    // La phrase vient du fichier de langue (clé iqama.label), avec {0} à la place du nom de la prière :
    // l'ordre des mots change selon la langue.
    private String etiquette(Prayer.Type type) {
        String phrase = (langue == null) ? "Iqama {0}" : langue.get("iqama.label");
        return phrase.replace("{0}", nomPriere(type));
    }

    @Override
    public void onSecondChanged(LocalDateTime date) {
        if (priere == null || finIqama == null) {
            texteReste = "--:--";
            texteEtiquette = "";
        } else {
            Duration reste = Duration.between(date, finIqama);
            if (reste.isNegative()) {
                reste = Duration.ZERO;
            }
            texteReste = formater(reste);
            texteEtiquette = etiquette(priere.getType());
        }
        repaint();
    }

    // Calcule la taille de police maximale qui tient dans la largeur et la hauteur disponibles
    private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {
        Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);   // police de référence
        FontMetrics fm = g.getFontMetrics(ref);                          // sa mesure
        double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);
        double rapportHauteur = (double) hauteurMax / fm.getHeight();
        float taille = Math.max(1f,
                (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));
        return ref.deriveFont(taille);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        int hauteurTemps = (int) (getHeight() * 0.7);
        int hauteurEtiquette = getHeight() - hauteurTemps;

        // Texte modèle pour la taille de l'étiquette : "Iqama MAGHRIB" (le nom le plus long des cinq prières)
        Font policeTemps = policeAdaptee(g, MODELE_TEMPS, getWidth(), hauteurTemps);
        Font policeEtiquette = policeAdaptee(g, etiquette(Prayer.Type.MGRB), getWidth(), hauteurEtiquette);

        // FontMetrics pris directement sur chaque police
        FontMetrics fmTemps = g.getFontMetrics(policeTemps);
        FontMetrics fmEtiquette = g.getFontMetrics(policeEtiquette);

        // Les positions y
        int yTemps = (hauteurTemps - fmTemps.getHeight()) / 2 + fmTemps.getAscent();
        int yEtiquette = hauteurTemps + (hauteurEtiquette - fmEtiquette.getHeight()) / 2
                + fmEtiquette.getAscent();

        // Dessin du temps
        g.setFont(policeTemps);
        g.setColor(Color.WHITE);
        int xTemps = (getWidth() - fmTemps.stringWidth(texteReste)) / 2;
        g.drawString(texteReste, xTemps, yTemps);

        // Dessin du texte
        g.setFont(policeEtiquette);
        g.setColor(Color.LIGHT_GRAY);
        int xEtiquette = (getWidth() - fmEtiquette.stringWidth(texteEtiquette)) / 2;
        g.drawString(texteEtiquette, xEtiquette, yEtiquette);
    }
}