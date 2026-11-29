package ui;

import core.AppController;
import model.Settings;
import services.LanguageManager;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.Font;

public class MainFrame extends JFrame {

    private final AppController controller;
    private final Settings settings;
    private final LanguageManager lang;

    private final ClockPanel clockPanel = new ClockPanel();

    public MainFrame(AppController controller, Settings settings, LanguageManager lang) {
        super(lang.get("app.title"));
        this.controller = controller;
        this.settings = settings;
        this.lang = lang;

        // Fenêtre plein écran, sans barre de titre
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.BLACK);

        // Les 4 zones
        setLayout(new BorderLayout());
        clockPanel.setPreferredSize(new Dimension(0, 200));
        add(clockPanel, BorderLayout.NORTH);
        add(creerZoneProvisoire("Tableau des prières (A)"), BorderLayout.CENTER);
        add(creerZoneProvisoire("Météo"), BorderLayout.EAST);
        add(creerZoneProvisoire("Texte défilant"), BorderLayout.SOUTH);

        // Langues de droite à gauche (arabe...)
        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        // L'horloge s'inscrit auprès du timer unique
        controller.addListener(clockPanel);

        // Touche Echap : quitter
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // Panneau provisoire : un texte sur fond sombre
    private JPanel creerZoneProvisoire(String texte) {
        JPanel zone = new JPanel(new BorderLayout());
        zone.setBackground(new Color(30, 30, 30));
        zone.setPreferredSize(new Dimension(300, 150));

        JLabel label = new JLabel(texte, SwingConstants.CENTER);
        label.setForeground(Color.GRAY);
        label.setFont(new Font("SansSerif", Font.PLAIN, 24));
        zone.add(label, BorderLayout.CENTER);
        return zone;
    }
}