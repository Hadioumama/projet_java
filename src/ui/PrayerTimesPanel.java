package ui;
import javax.swing.JPanel;
import java.awt.Color;
import java.util.List;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.time.format.DateTimeFormatter;
import model.Prayer;
public class PrayerTimesPanel extends JPanel{
    private List<Prayer> prieres = new ArrayList<>();//création de attribut contient la liste vide
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("HH:mm");
    private static final int TAILLE_REFERENCE = 100;//sert a savoir combien agrandir ou réduire le texte pour qu'il tienne dans sa colonne
private static final String TEXTE_MODELE = "88:88";
private static final double MARGE = 0.8;
    public PrayerTimesPanel(){
        setBackground(Color.BLACK);
    }
//reçoit la liste calculé par PrayerTimesCalculator et la range dans attribut du panneau ensuit elle demande a swing de redessiner
public void setPrieres(List<Prayer> prieres){
   this.prieres = prieres;//copies la liste dans attribut
    repaint();
}
@Override
//dessine les heure sur 6colonne avec une taille de police adaptative
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (prieres.isEmpty()) {//pour éviter de diviser sur 6
        return;
    }
    
    int largeurCase = getWidth() / prieres.size();//la largeur d'une colonne 
    //1.Mesure avec la police de référence 
    Font policeRef=new Font ("SansSerif",Font.BOLD,TAILLE_REFERENCE);
    g.setFont(policeRef);
    FontMetrics fm =g.getFontMetrics();
    double rapportLargeur=(double) largeurCase /fm.stringWidth(TEXTE_MODELE);
    double rapportHauteur =(double) getHeight()/fm.getHeight();
    
    //2.taille final : le plus petit rapport 
    double facteur =Math.min(rapportLargeur,rapportHauteur)*MARGE;
    float taille= Math.max(1f, (float) (TAILLE_REFERENCE * facteur));
    //3.polic final et nouveau FontMetrics
    g.setFont(policeRef.deriveFont(taille));//Crée la même police (même famille, même gras) avec la nouvelle taille
    fm=g.getFontMetrics();
    //4.dessin    
    g.setColor(Color.WHITE);
    int y =(getHeight() - fm.getHeight())/ 2+ fm.getAscent();//Position verticale, identique pour les six heures, donc calculée avant la boucle.
    for (int i = 0; i < prieres.size(); i++) {
        int debutCase = i * largeurCase;
        String texte = prieres.get(i).getTime().format(FORMAT);
        int x = debutCase + (largeurCase - fm.stringWidth(texte)) / 2;
        g.drawString(texte, x, y);
    }
}
}