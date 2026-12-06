package ui;
import java.time.LocalDateTime;
import core.ClockListener;
import model.Prayer;
import java.util.ArrayList;
import java.awt.Color;
import java.util.List;
import javax.swing.JPanel;
public class  NextPrayerPanel extends JPanel implements ClockListener{
   List <Prayer> priere=new ArrayList<>();
   private String temps="--:--:--";
   private String nompriere = "  ";
   //le constructeur
   public NextPrayerPanel() {
    setBackground(Color.BLACK);
}
//range la liste reçus dans l'attribut de la classe 
public void setPrieres(List<Prayer> priere) {
    this.priere = priere;
}



@Override 
public void onSecondChanged(LocalDateTime dateActuelle){
}

}