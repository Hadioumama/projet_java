package ui;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;//sert a formater et afficher les dates et heures dans unn format lisible et personnalisé
import java.awt.Font;
import javax.swing.JPanel;
import java.awt.FontMetrics;
import core.ClockListener;
import java.awt.FontMetrics;//sert a obtenir des informations sur les dimensions du texte afficher(fm.text)

public class ClockPanel extends JPanel implements ClockListener{//ClockPansel respect le format de interface ClockListener
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("HH:mm:ss");
    private String texteHeure = "--:--:--";
    private static final int TAILLE_REFERENCE = 100;
    private static final String TEXTE_MODELE = "88:88:88";
    private static final double MARGE = 0.6;//la place disponible que le texte doit occupé 0.9=90% de la largeur ou heuteur de panneau et 10% reste de vide autour
    //contructeur qui régle le fond noir 
    public ClockPanel(){
        setBackground(Color.BLACK);
    }
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle){
        texteHeure=dateActuelle.format(FORMAT);
        repaint();
       
    }
    @Override 
    // car la méthode remplace celle de Jpannel redéfinir la méthode existant 
   protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (getWidth() == 0 || getHeight() == 0) {
        return;
    }
    g.setFont(policeAdaptee(g, TEXTE_MODELE, getWidth(), getHeight()));
    g.setColor(Color.WHITE);
    FontMetrics fm = g.getFontMetrics();
    int x = (getWidth() - fm.stringWidth(texteHeure)) / 2;
    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
    g.drawString(texteHeure, x, y);
}
    //méthode pour adapté la police a la taille de l'écran 
private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {
    Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);
    FontMetrics fm = g.getFontMetrics(ref);
    double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);
    double rapportHauteur = (double) hauteurMax / fm.getHeight();
    float taille = Math.max(1f, (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));
    return ref.deriveFont(taille);
}
}