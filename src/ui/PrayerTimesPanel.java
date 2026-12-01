package ui;
import javax.swing.JPanel;
import java.awt.Color;
import java.util.List;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.time.format.DateTimeFormatter;
import model.Prayer;
public class PrayerTimesPanel extends JPanel{
    private List<Prayer> prieres = new ArrayList<>();//création de attribut contient la liste vide
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("HH:mm:ss");
    public PrayerTimesPanel(){
        setBackground(Color.BLACK);
    }
//reçoit la liste calculé par PrayerTimesCalculator et la range dans attribut du panneau ensuit elle demande a swing de redessiner
public void setPrieres(List<Prayer> prieres){
   this.prieres = prieres;//copies la liste dans attribut
    repaint();
}
@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (prieres.isEmpty()) {
        return;
    }
    g.setFont(new Font("SansSerif", Font.BOLD, 40));
    g.setColor(Color.WHITE);
    FontMetrics fm = g.getFontMetrics();
    int largeurCase = getWidth() / prieres.size();
    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

    for (int i = 0; i < prieres.size(); i++) {
        int debutCase = i * largeurCase;
        String texte = prieres.get(i).getTime().format(FORMAT);
        int x = debutCase + (largeurCase - fm.stringWidth(texte)) / 2;
        g.drawString(texte, x, y);
    }
}
}