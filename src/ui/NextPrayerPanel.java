package ui;

import core.ClockListener;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NextPrayerPanel extends JPanel implements ClockListener {

    private List<Prayer> priere = new ArrayList<>();   // liste des prières
    private Prayer prochaine;                          // la prochaine prière
    private String texteReste = "--:--";               // le temps restant, par exemple "4:06"
    private String texteEtiquete = " ";                // l'étiquette, par exemple "Reste avant DOHR"

    private static final int TAILLE_REFERENCE = 100;
    private static final double MARGE = 0.9;
    private static final String MODELE_TEMPS = "88:88";

    private LanguageManager langue;

    // Le constructeur
    public NextPrayerPanel() {
        setBackground(Color.BLACK);
    }

    public void setLanguageManager(LanguageManager langue) {
        this.langue = langue;
    }

    // Range la liste reçue dans l'attribut de la classe
    public void setPrieres(List<Prayer> priere) {
        this.priere = priere;
    }

    // Calcule la taille de police maximale qui tient dans la largeur et la hauteur disponibles
    private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {
        Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);   // police de référence
        FontMetrics fm = g.getFontMetrics(ref);                          // sa mesure
        // Combien de fois on peut agrandir le texte avant de dépasser la largeur, puis la hauteur
        double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);
        double rapportHauteur = (double) hauteurMax / fm.getHeight();
        // On garde le plus petit des deux rapports (et jamais une taille inférieure à 1)
        float taille = Math.max(1f,
                (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));
        return ref.deriveFont(taille);
    }

    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        texteEtiquete = "";
        prochaine = PrayerTimesCalculator.prochainePriere(priere, dateActuelle);
        if (prochaine == null) {
            texteReste = "--:--";
        } else {
            texteReste = formater(Duration.between(dateActuelle, prochaine.getTime()));
            texteEtiquete = etiquette(prochaine.getType());
        }
        repaint();
    }

    // Transforme une durée en texte "heures:minutes" (les minutes sont arrondies vers le haut)
    private String formater(Duration d) {
        long minutes = (d.getSeconds() + 59) / 60;
        return String.format("%d:%02d", minutes / 60, minutes % 60);
    }

    // Le nom de la prière dans la langue choisie (sans langue : le nom de l'enum)
    private String nomPriere(Prayer.Type typepriere) {
        if (langue == null) {
            return typepriere.name();
        }
        return langue.get("prayer." + typepriere.name().toLowerCase());
    }

    // Le texte complet, par exemple "Reste avant DOHR".
    // La phrase vient du fichier de langue, avec {0} à la place du nom de la prière :
    //   français : Reste avant {0}      anglais : Time left until {0}      arabe : المتبقي حتى {0}
    // Un seul texte avec {0}, car l'ordre des mots change selon la langue (on ne peut pas
    // simplement coller "Reste avant " devant le nom).
    private String etiquette(Prayer.Type type) {
        String phrase = (langue == null) ? "Reste avant {0}" : langue.get("next.remaining");
        return phrase.replace("{0}", nomPriere(type));
    }

    // Texte le plus long possible : il sert à calculer une taille de police qui ne change jamais
    private String modeleEtiquette() {
        return etiquette(Prayer.Type.SHRQ);
    }

    // Dessin du temps restant avec le texte de la prière attendue
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        int hauteurTemps = (int) (getHeight() * 0.65);
        int hauteurEtiquette = getHeight() - hauteurTemps;
        Font policeTemps = policeAdaptee(g, MODELE_TEMPS, getWidth(), hauteurTemps);
        Font policeEtiquette = policeAdaptee(g, modeleEtiquette(), getWidth(), hauteurEtiquette);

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
        int xEtiquette = (getWidth() - fmEtiquette.stringWidth(texteEtiquete)) / 2;
        g.drawString(texteEtiquete, xEtiquette, yEtiquette);
    }
}