
package ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.List;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import model.Prayer;

public class PrayerTimesPanel extends JPanel {

    private List<Prayer> prieres = new ArrayList<>();

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final String[] NOMS = {
        "FAJR", "SHRQ", "DOHR", "ASR", "MGRB", "ISHA"
    };

    public PrayerTimesPanel() {
        setBackground(Color.BLACK);
    }

    public void setPrieres(List<Prayer> prieres) {
        this.prieres = new ArrayList<>(prieres);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (prieres == null || prieres.isEmpty()) {
            return;
        }

        int largeurCase = getWidth() / prieres.size();

        for (int i = 0; i < prieres.size(); i++) {

            int debutCase = i * largeurCase;

            // Nom de la prière
            g.setColor(Color.LIGHT_GRAY);
            g.setFont(new Font("SansSerif", Font.BOLD, 22));

            String nom = NOMS[i];

            FontMetrics fmNom = g.getFontMetrics();

            int xNom = debutCase +
                    (largeurCase - fmNom.stringWidth(nom)) / 2;

            int yNom = getHeight() / 2 - 10;

            g.drawString(nom, xNom, yNom);

            // Heure de la prière
            String heure = prieres.get(i).getTime().format(FORMAT);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 38));

            FontMetrics fmHeure = g.getFontMetrics();

            int xHeure = debutCase +
                    (largeurCase - fmHeure.stringWidth(heure)) / 2;

            int yHeure = getHeight() / 2 + 40;

            g.drawString(heure, xHeure, yHeure);
        }
    }
}
