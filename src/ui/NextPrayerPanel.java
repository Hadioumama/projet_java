package ui;
import java.time.LocalDateTime;
import core.ClockListener;
import model.Prayer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.FontMetrics;
import services.PrayerTimesCalculator;
import services.LanguageManager;
import java.util.ArrayList;
import java.time.Duration;
import java.awt.Color;
import java.util.List;
import javax.swing.JPanel;
public class  NextPrayerPanel extends JPanel implements ClockListener{
   List <Prayer> priere=new ArrayList<>();//liste des priere
   private String temps="--:--:--";
   private String nompriere = "  ";
   private Prayer prochaine;
   private String texteReste = "--:--"; //texte de priere prochaine qui s'affiche dans le cercle 
   private String texteEtiquete=" " ;
   private static final int TAILLE_REFERENCE = 100;
private static final double MARGE = 0.9;
private static final String MODELE_TEMPS = "88:88";
private static final String MODELE_ETIQUETTE = "Reste avant Lever du soleil";
   private LanguageManager langue;
   //le constructeur
   public NextPrayerPanel() {
    setBackground(Color.BLACK);
}
public void setLanguageManager(LanguageManager langue) {
    this.langue = langue;
}
 private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {//largeur max disponible pour afficher le texte 
    Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);//création de la police  de référence
    FontMetrics fm = g.getFontMetrics(ref);//mesure de dimension référence
    double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);//rapport entre largeur maximal dispo et la largeur réelle de texte avec la police de référence pour connaitre combien on peut augmenter le texte par rapport a la taille ref
    double rapportHauteur = (double) hauteurMax / fm.getHeight();//méme pricipe que largeur
    float taille = Math.max(1f,//pour garantit que la taille finale ne sera jamais inférieure à 1.
            (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));//min:ne pas dépasser la largeur et la logeur dispo
    return ref.deriveFont(taille);
   }
@Override
public void onSecondChanged(LocalDateTime dateActuelle) {
   texteEtiquete="" ;
    prochaine = PrayerTimesCalculator.prochainePriere(priere, dateActuelle);
    if (prochaine == null) {
     texteReste = "--:--:--";
    } else {
    texteReste = formater(Duration.between(dateActuelle, prochaine.getTime()));
     texteEtiquete= "Reste avant " + nomPriere(prochaine.getType());
}
repaint();
}
//range la liste reçus dans l'attribut de la classe 
public void setPrieres(List<Prayer> priere) {
    this.priere = priere;
}
private String formater(Duration d) {
    return String.format("%d:%02d:%02d", d.toHours(), d.toMinutesPart(), d.toSecondsPart());
}
private String nomPriere(Prayer.Type typepriere){
   if (langue==null){
    return typepriere.name();//car enum posséde méthode name()
   }
   return langue.get("prayer." + typepriere.name().toLowerCase());
}
protected void paintComponent(Graphics g){
    super.paintComponent(g);
        if (getWidth()==0||getHeight()==0){
            return;
        }
        int hauteurTemps=(int) (getHeight()*0.65);
        int hauteurEtiquette=getHeight()-hauteurTemps;
        Font policeTemps=policeAdaptee(g, MODELE_TEMPS,getWidth(),hauteurTemps);
        Font policeEtiquette=policeAdaptee(g, MODELE_ETIQUETTE,getWidth(),hauteurEtiquette);
        //fontMetrics , pris directement sur chaque  polices
        FontMetrics fmTemps=g.getFontMetrics(policeTemps);
        FontMetrics fmEtiquette=g.getFontMetrics(policeEtiquette);
        //les position y
        int yTemps = (hauteurTemps-fmTemps.getHeight())/2+fmTemps.getAscent();
        int yEtiquette =  hauteurTemps+(hauteurEtiquette-fmEtiquette.getHeight())/2+fmEtiquette.getAscent();
        //dessine de temps
        g.setFont(policeTemps);
        g.setColor(Color.white);
        int xTemps=(getWidth() - fmTemps.stringWidth(texteReste)) / 2;
        g.drawString(texteReste,xTemps, yTemps);
        //dessine de texte
        g.setFont(policeEtiquette);
        g.setColor(Color.LIGHT_GRAY);
       //dessine de texte
        g.setFont(policeEtiquette);
        g.setColor(Color.LIGHT_GRAY);
        int xEtiquette =(getWidth() - fmEtiquette.stringWidth(texteEtiquete)) / 2;
        g.drawString(texteEtiquete,xEtiquette, yEtiquette);
}
    
}