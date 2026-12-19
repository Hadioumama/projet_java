package ui;

import core.ClockListener;
import model.Prayer;
import services.LanguageManager;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Le tableau des prières : une "carte" arrondie et transparente par prière (nom en haut, heure dessous).
// La carte de la prochaine prière est mise en valeur en doré : pour cela, le panneau écoute l'heure.
public class PrayerTimesPanel extends JPanel implements ClockListener {

    private List<Prayer> prieres = new ArrayList<>();   // liste des prières, vide au départ
    private int indexProchaine = -1;                    // numéro de la prochaine prière (-1 = aucune)

    // Pour convertir un LocalDateTime en texte HH:mm, créé une seule fois
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final int TAILLE_REFERENCE = 100;
    private static final double MARGE = 0.9;
    private static final String MODELE_HEURE = "88:88";

    private static final Color OR = new Color(255, 200, 60);
    private static final Color FOND_CARTE = new Color(0, 0, 0, 110);
    private static final Color BORD_CARTE = new Color(255, 255, 255, 70);
    private static final Color FOND_PROCHAINE = new Color(255, 200, 60, 55);
    private static final Color NOM_NORMAL = new Color(205, 210, 220);

    private LanguageManager langue;

    // Constructeur : fond noir (MainFrame le rend transparent)
    public PrayerTimesPanel() {
        setBackground(Color.BLACK);
    }

    // Range une copie de la liste reçue, puis redessine
    public void setPrieres(List<Prayer> prieres) {
        this.prieres = new ArrayList<>(prieres);
        this.indexProchaine = chercherProchaine(LocalDateTime.now());
        repaint();
    }

    public void setLanguageManager(LanguageManager langue) {
        this.langue = langue;
    }

    // Appelée chaque seconde par AppController : on ne redessine que si la prochaine prière a changé
    @Override
    public void onSecondChanged(LocalDateTime date) {
        int nouvelIndex = chercherProchaine(date);
        if (nouvelIndex != indexProchaine) {
            indexProchaine = nouvelIndex;
            repaint();
        }
    }

    // Numéro de la première prière qui n'est pas encore arrivée
    private int chercherProchaine(LocalDateTime date) {
        for (int i = 0; i < prieres.size(); i++) {
            if (prieres.get(i).getTime().isAfter(date)) {
                return i;
            }
        }
        // Après la dernière prière : la prochaine est le Fajr de demain, la première carte
        return prieres.isEmpty() ? -1 : 0;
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

    // Le nom de la prière dans la langue choisie (sans langue : le nom de l'enum)
    private String nom(Prayer.Type type) {
        if (langue == null) {
            return type.name();
        }
        return langue.get("prayer." + type.name().toLowerCase());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Sans prières (au démarrage, avant le premier calcul), il n'y a rien à dessiner.
        // Cette vérification doit venir AVANT la division par le nombre de prières : diviser par 0 plante.
        if (prieres.isEmpty() || getWidth() == 0 || getHeight() == 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int nombre = prieres.size();
        int marge = 6;    // espace autour du tableau
        int ecart = 12;   // espace entre deux cartes
        int largeurCarte = (getWidth() - 2 * marge - ecart * (nombre - 1)) / nombre;
        int hauteurCarte = getHeight() - 2 * marge;
        if (largeurCarte <= 0 || hauteurCarte <= 0) {
            g2.dispose();
            return;
        }
        int rayon = Math.max(14, Math.min(largeurCarte, hauteurCarte) / 5);   // arrondi des coins
        int rembourrage = largeurCarte / 12;                                  // espace entre le bord de la carte et le texte
        int hauteurNom = (int) (hauteurCarte * 0.34);
        int hauteurHeure = hauteurCarte - hauteurNom;
        boolean gaucheADroite = getComponentOrientation().isLeftToRight();

        // Le nom le plus long (dans la langue choisie) sert de modèle pour la taille de police
        String modeleNom = "";
        for (Prayer prayer : prieres) {
            String nom = nom(prayer.getType());
            if (nom.length() > modeleNom.length()) {
                modeleNom = nom;
            }
        }

        int largeurTexte = largeurCarte - 2 * rembourrage;
        Font policeNom = policeAdaptee(g2, modeleNom, largeurTexte, hauteurNom - 6);
        Font policeHeure = policeAdaptee(g2, MODELE_HEURE, largeurTexte, hauteurHeure - 6);
        FontMetrics fmNom = g2.getFontMetrics(policeNom);
        FontMetrics fmHeure = g2.getFontMetrics(policeHeure);

        for (int i = 0; i < nombre; i++) {
            // En arabe (de droite à gauche), la première prière se place à droite : on inverse les colonnes
            int colonne = gaucheADroite ? i : nombre - 1 - i;
            int x = marge + colonne * (largeurCarte + ecart);
            int y = marge;
            boolean prochaine = (i == indexProchaine);

            // La carte : fond transparent, puis contour (plus épais et doré pour la prochaine prière)
            g2.setColor(prochaine ? FOND_PROCHAINE : FOND_CARTE);
            g2.fillRoundRect(x, y, largeurCarte, hauteurCarte, rayon, rayon);
            g2.setColor(prochaine ? OR : BORD_CARTE);
            g2.setStroke(new BasicStroke(prochaine ? 3f : 1.5f));
            g2.drawRoundRect(x, y, largeurCarte, hauteurCarte, rayon, rayon);

            String nom = nom(prieres.get(i).getType());
            String heure = prieres.get(i).getTime().format(FORMAT);

            int yNom = y + (hauteurNom - fmNom.getHeight()) / 2 + fmNom.getAscent();
            int yHeure = y + hauteurNom + (hauteurHeure - fmHeure.getHeight()) / 2 + fmHeure.getAscent();

            g2.setFont(policeNom);
            g2.setColor(prochaine ? OR : NOM_NORMAL);
            g2.drawString(nom, x + (largeurCarte - fmNom.stringWidth(nom)) / 2, yNom);

            g2.setFont(policeHeure);
            g2.setColor(Color.WHITE);
            g2.drawString(heure, x + (largeurCarte - fmHeure.stringWidth(heure)) / 2, yHeure);
        }
        g2.dispose();
    }
}