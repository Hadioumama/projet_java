import core.AppController;
import core.ClockListener;
import services.PrayerTimesCalculator;
import ui.ClockPanel;
import  services.PrayerTimesCalculator;
import model.Prayer;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.time.ZoneId;

import javax.swing.JFrame;
public class ClockTest {

    public static void main(String[] args) {
        AppController controller = new AppController();
   controller.addListener(new ClockListener() {
    @Override
    public void onSecondChanged(LocalDateTime d) {
        System.out.println(d);
    }
     });  
        controller.start();
        JFrame fenetre = new JFrame("test");//création de objet fenétre
        fenetre.setSize(200, 100);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//qu'on on clique sur le croix de la fenetre la console s'arréte
        fenetre.setVisible(true);//affiche la fenetre déja créer
    ClockPanel panel=new ClockPanel();
    controller.addListener(panel);
    fenetre.add(panel);
    fenetre.setSize(800, 300);
    
     PrayerTimesCalculator calc = new PrayerTimesCalculator(34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
     calc.setAjustement(Prayer.Type.SHRQ, 1);
     calc.setAjustement(Prayer.Type.ASR, -1);
    calc.setAjustement(Prayer.Type.ISHA, 4);
    calc.setAjustement(Prayer.Type.MGRB, -1);

    System.out.println(calc.calculate(LocalDate.of(2026,11,2)).size()); 
    for (Prayer p : calc.calculate(LocalDate.of(2026, 11, 2))) {
    System.out.println(p.getType() + " " + p.getTime());
}  
}
}
  
