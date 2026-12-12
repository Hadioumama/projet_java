import core.AppController;
import model.Prayer;
import ui.ReminderPanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JFrame;

public class TestBandeauVisuel {
    public static void main(String[] args) {
        AppController controller = new AppController();

        ReminderPanel bandeau = new ReminderPanel();
        bandeau.setPreferredSize(new Dimension(0, 80));
        bandeau.setPrieres(List.of(
                new Prayer(Prayer.Type.DOHR, LocalDateTime.now().plusMinutes(2))));
        bandeau.setRappel(1, 10, "Test du rappel : la prière approche");
        bandeau.addReminderListener(p -> System.out.println("RAPPEL : " + p.getType()));

        controller.addListener(bandeau);

        JFrame fenetre = new JFrame("Test bandeau");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(700, 200);
        fenetre.add(bandeau, BorderLayout.CENTER);
        fenetre.setVisible(true);
        controller.start();
    }
}