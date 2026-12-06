package ui;
import java.time.LocalDateTime;
import core.ClockListener;
import model.Prayer;
import services.PrayerTimesCalculator;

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
   private String texteReste = "--:--:--";  //texte de priere prochaine qui s'affiche dans le cercle 
   //le constructeur
   public NextPrayerPanel() {
    setBackground(Color.BLACK);
}
@Override
public void onSecondChanged(LocalDateTime dateActuelle) {
     
    prochaine = PrayerTimesCalculator.prochainePriere(priere, dateActuelle);
    if (prochaine == null) {
     texteReste = "--:--:--";
    } else {
        texteReste = formater(Duration.between(dateActuelle, prochaine.getTime()));//temps restant 
    }
    System.out.println(texteReste);    // test temporaire
    repaint();
}
//range la liste reçus dans l'attribut de la classe 
public void setPrieres(List<Prayer> priere) {
    this.priere = priere;
}
private String formater(Duration d) {
    return String.format("%d:%02d:%02d", d.toHours(), d.toMinutesPart(), d.toSecondsPart());
}

}