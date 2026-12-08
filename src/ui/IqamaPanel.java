package ui;
import model.Prayer;
import java.time.LocalDateTime;
import services.LanguageManager;
import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;
import java.time.Duration;
import java.awt.Font;
import java.awt.FontMetrics;


import core.ClockListener;
public class IqamaPanel extends JPanel implements ClockListener  {
    //les attributs privé 
    private Prayer priere=null;
    private LocalDateTime finIqama =null;
    private String texteReste ="--:--";
    private String texteEtiquette="";
    private LanguageManager langue=null;
    private static final int TAILLE_REFERENCE = 100;
    private static  final double MARGE =0.9;
    private  static final String MODELE_TEMPS = "88:88";
    private  static final String MODELE_ETIQUETTE = "Iqama Maghrib";

    //Les méthodes
    public IqamaPanel(){
       setBackground(Color.BLACK);
    }
    public void setLanguageManager(LanguageManager langue) {
    this.langue = langue;
}
public void setIqama(Prayer priere, LocalDateTime finIqama) {
    this.priere = priere;
    this.finIqama = finIqama;
}

private String formater(Duration d) {
    return String.format("%d:%02d", d.toMinutes(), d.toSecondsPart());
}



private String nomPriere(Prayer.Type type) {
    if (langue == null) {
        return type.name();
    }
    return langue.get("prayer." + type.name().toLowerCase());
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
        texteEtiquette = "Iqama " + nomPriere(priere.getType());   // TODO : clé iqama.label dans i18n
    }
    repaint();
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
   protected void paintComponent(Graphics g){
    super.paintComponent(g);
        if (getWidth()==0||getHeight()==0){
            return;
        }
        int hauteurTemps=(int) (getHeight()*0.7);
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
        int xEtiquette =(getWidth() - fmEtiquette.stringWidth(texteEtiquette)) / 2;
        g.drawString(texteEtiquette,xEtiquette, yEtiquette);
}
}
