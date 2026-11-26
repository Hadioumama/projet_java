package ui;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.awt.Font;
import javax.swing.JPanel;
import core.ClockListener;
import java.awt.FontMetrics;//sert a obtenir des informations sur les dimensions du texte afficher(fm.text)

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
        g.setFont(new Font("SansSerif", Font.BOLD, 60));  //pour la police de texte    
        FontMetrics fm=g.getFontMetrics();//récupere les information sur la police utiliser pas Graphics
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 60));  //pour la police de texte    
        int x = (getWidth() - fm.stringWidth(texteHeure)) / 2;   //pour régler la position de l'heure au centre 
        int y = (getHeight() - fm.getHeight()) / 2 +fm.getAscent();   //car java utilise la ligne de base pour déssinner donc on controle la position par fm.getAscent()

        g.drawString(texteHeure,x,y); //pour le texte représentant l'heure sur position x,y(20,80)
    }

}