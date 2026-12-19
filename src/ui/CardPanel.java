
package ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.LayoutManager;

public class CardPanel extends JPanel {

    private Color couleurFond;
    private int rayon;

    public CardPanel(
            LayoutManager layout,
            Color couleurFond,
            int rayon) {

        super(layout);

        this.couleurFond = couleurFond;
        this.rayon = rayon;

        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(couleurFond);

        g2.fillRoundRect(
                0, 0,
                getWidth(), getHeight(),
                rayon, rayon);

        g2.dispose();

        super.paintComponent(g);
    }
}
