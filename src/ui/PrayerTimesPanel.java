package ui;
import javax.swing.JPanel;
import java.awt.Color;
import java.util.List;
import java.util.ArrayList;
import model.Prayer;
public class PrayerTimesPanel extends JPanel{
    private List<Prayer> prieres = new ArrayList<>();
    public PrayerTimesPanel(){
        setBackground(Color.BLACK);
    }
//reçoit la liste calculé par PrayerTimesCalculator et la range dans attribut du panneau ensuit elle demande a swing de redessiner
public void setPrieres(List<Prayer> prieres){
   this.prieres = prieres;
    repaint();
}
}