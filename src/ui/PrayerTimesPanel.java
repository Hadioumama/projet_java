
package ui;
import  services.LanguageManager;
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
    private static final double MARGE = 0.8;//réduit légérement la taille pour éviter qui dépasse la zonz
    private static final String MODELE_HEURE = "88:88";
    private static final String MODELE_NOM = "Lever du soleil";//pour récuperer la police d'un texte référence relativement long
    private  LanguageManager langue;
    
    //constructeur : Fond noir 
    
    public PrayerTimesPanel() {
        setBackground(Color.BLACK);
    }
    //range une copie de la liste  reçus  puis repaint()
    public void setPrieres(List<Prayer> prieres) {
        this.prieres = new ArrayList<>(prieres);
        repaint();
    }//méthode de calcule de la police de texte
    private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {//largeur max disponible pour afficher le texte 
    Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);//création de la police  de référence
    FontMetrics fm = g.getFontMetrics(ref);//mesure de dimension référence
    double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);//rapport entre largeur maximal dispo et la largeur réelle de texte avec la police de référence pour connaitre combien on peut augmenter le texte par rapport a la taille ref
    double rapportHauteur = (double) hauteurMax / fm.getHeight();//méme pricipe que largeur
    float taille = Math.max(1f,//pour garantit que la taille finale ne sera jamais inférieure à 1.
            (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));//min:ne pas dépasser la largeur et la logeur dispo
    return ref.deriveFont(taille);
   }
   public void setLanguageManager(LanguageManager langue) {
    this.langue = langue;
}
private String nom(Prayer.Type type){
   if (langue==null){
    return type.name();//car enum posséde méthode name()
   }
   return langue.get("prayer."+type.name().toLowerCase());
}
    @Override
    protected void paintComponent(Graphics g) {//g: composant graphique
        super.paintComponent(g);
        int largeurCase = getWidth() / prieres.size();//diviser la lageur en 6 colone de priere égaux
            //partager la hauteur  entre deux zones : 40% pour nome et reste pour l'heure
          int hauteurNom = (int) (getHeight() * 0.4);
           int hauteurHeure = getHeight() - hauteurNom;

        if (prieres == null || prieres.isEmpty()) {
            return;
        }
    Font policeNom = policeAdaptee(g, MODELE_NOM, largeurCase, hauteurNom);
    Font policeHeure = policeAdaptee(g, MODELE_HEURE, largeurCase, hauteurHeure);
    FontMetrics fmNom = g.getFontMetrics(policeNom);
    FontMetrics fmHeure = g.getFontMetrics(policeHeure);
    int yNom = (hauteurNom - fmNom.getHeight()) / 2 + fmNom.getAscent();
    int yHeure = hauteurNom + (hauteurHeure - fmHeure.getHeight()) / 2 + fmHeure.getAscent();
        for (int i = 0; i < prieres.size(); i++) {
    int debutCase = i * largeurCase;
    String nom = nom(prieres.get(i).getType());
    String heure = prieres.get(i).getTime().format(FORMAT);

    g.setFont(policeNom);
    g.setColor(Color.LIGHT_GRAY);
    g.drawString(nom, debutCase + (largeurCase - fmNom.stringWidth(nom)) / 2, yNom);//(str,x,y)

    g.setFont(policeHeure);
    g.setColor(Color.WHITE);
    g.drawString(heure, debutCase + (largeurCase - fmHeure.stringWidth(heure)) / 2, yHeure);
}
    }
}
