package ui;
import java.awt.Color;
import java.awt.Graphics;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.awt.Font;
import javax.swing.JPanel;
import core.ClockListener;


public class ClockPanel extends JPanel implements ClockListener{//ClockPansel respect le format de interface ClockListener
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("HH:mm:ss");
    private String texteHeure = "--:--:--";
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
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 60));  //pour la police de texte     
        g.drawString(texteHeure,0,600); //pour le texte représentant l'heure sur position x,y(20,80)
    }

}