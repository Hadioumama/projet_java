package ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BlackScreenPanel extends JPanel {

    public BlackScreenPanel() {
        setBackground(Color.BLACK);
        setOpaque(true);

        // Un clic sur l'écran noir : on le retire
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setVisible(false);
            }
        });
    }
}