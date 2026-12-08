package ui;
import model.Prayer;
import java.time.LocalDateTime;
import services.LanguageManager;
import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;

import core.ClockListener;
public class IqamaPanel extends JPanel implements ClockListener  {
    //les attributs privé 
    private Prayer priere=null;
    private LocalDateTime finIqama =null;
    private String format  ="--:--";
    private String text="";
    private LanguageManager langue=null;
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
@Override
public  void onSecondChanged(LocalDateTime date){
}
}
