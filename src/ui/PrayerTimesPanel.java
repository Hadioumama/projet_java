
package ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.List;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import model.Prayer;

public class PrayerTimesPanel extends JPanel {

    private List<Prayer> prieres = new ArrayList<>();//liste des prieres vide au départ

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");//pour convertir LocalDateTime en texte HH:mm, créé une seule fois
    private static final int TAILLE_REFERENCE = 100;
    private static final double MARGE = 0.8;
    private static final String MODELE_HEURE = "88:88";
    private static final String MODELE_NOM = "Lever du soleil";

    private static final String[] NOMS = {
        "FAJR", "SHRQ", "DOHR", "ASR", "MGRB", "ISHA"
    };//texte de chaque  priere (FAJR: indice 0)
    //constructeur : Fond noir 
    public PrayerTimesPanel() {
        setBackground(Color.BLACK);
    }
    //range une copie de la liste  reçus  puis repaint()
    public void setPrieres(List<Prayer> prieres) {
        this.prieres = new ArrayList<>(prieres);
        repaint();
    }//méthode de calcule de la police 
    private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {
    Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);
    FontMetrics fm = g.getFontMetrics(ref);
    double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);
    double rapportHauteur = (double) hauteurMax / fm.getHeight();
    float taille = Math.max(1f,
            (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));
    return ref.deriveFont(taille);
   }
    //partager la hauteur  entre deux zones : 40% pour nome et aussi pour l'heure
    int hauteurNom = (int) (getHeight() * 0.4);
    int hauteurHeure = getHeight() - hauteurNom;
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int largeurCase = getWidth() / prieres.size();
          int hauteurNom = (int) (getHeight() * 0.4);
    int hauteurHeure = getHeight() - hauteurNom;

        if (prieres == null || prieres.isEmpty()) {
            return;
        }
         //largeur d'une colonne du panneau diviser en 6 partie égaux
        
       

    Font policeNom = policeAdaptee(g, MODELE_NOM, largeurCase, hauteurNom);
    Font policeHeure = policeAdaptee(g, MODELE_HEURE, largeurCase, hauteurHeure);
    FontMetrics fmNom = g.getFontMetrics(policeNom);
    FontMetrics fmHeure = g.getFontMetrics(policeHeure);
    int yNom = (hauteurNom - fmNom.getHeight()) / 2 + fmNom.getAscent();
    int yHeure = hauteurNom + (hauteurHeure - fmHeure.getHeight()) / 2 + fmHeure.getAscent();
        for (int i = 0; i < prieres.size(); i++) {
    int debutCase = i * largeurCase;
    String nom = NOMS[i];
    String heure = prieres.get(i).getTime().format(FORMAT);

    g.setFont(policeNom);
    g.setColor(Color.LIGHT_GRAY);
    g.drawString(nom, debutCase + (largeurCase - fmNom.stringWidth(nom)) / 2, yNom);

    g.setFont(policeHeure);
    g.setColor(Color.WHITE);
    g.drawString(heure, debutCase + (largeurCase - fmHeure.stringWidth(heure)) / 2, yHeure);
}
    }
}
