
package ui;

import core.AppController;
import model.Settings;
import model.Prayer;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.List;

public class MainFrame extends JFrame {

    private final AppController controller;
    private final Settings settings;
    private final LanguageManager lang;
    //ecran noir 
    private final BlackScreenPanel blackScreen = new BlackScreenPanel();
    // Panneau de l'horloge
    private final ClockPanel clockPanel = new ClockPanel();

    // Panneau des six prières
    private final PrayerTimesPanel prayerPanel = new PrayerTimesPanel();

    public MainFrame(
            AppController controller,
            Settings settings,
            LanguageManager lang,
            List<Prayer> prieres) {

        super(lang.get("app.title"));

        this.controller = controller;
        this.settings = settings;
        this.lang = lang;

        // Configuration de la fenêtre
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(Color.BLACK);
        setLayout(new BorderLayout());

        // 1. Zone de l'horloge
        clockPanel.setPreferredSize(new Dimension(0, 200));
        add(clockPanel, BorderLayout.NORTH);

        // 2. Zone des six prières
        prayerPanel.setPreferredSize(new Dimension(0, 250));
        prayerPanel.setPrieres(prieres);
        add(prayerPanel, BorderLayout.CENTER);

        // 3. Zone météo provisoire
        WeatherPanel weatherPanel = new WeatherPanel(settings, lang);
        weatherPanel.setPreferredSize(new Dimension(340, 0));
        add(weatherPanel, BorderLayout.EAST);

        // 4. Zone du texte défilant provisoire

        TickerPanel tickerPanel = new TickerPanel(lang);
        tickerPanel.setPreferredSize(new Dimension(0, 70));
        tickerPanel.setAnnonces(List.of(
        "Bienvenue à la mosquée",
        "Veuillez éteindre vos téléphones"));   // exemples provisoires
        add(tickerPanel, BorderLayout.SOUTH);
        // Gestion des langues de droite à gauche
        if (lang.isRightToLeft()) {
            applyComponentOrientation(
                    ComponentOrientation.RIGHT_TO_LEFT
            );
        }

        // Inscription de l'horloge auprès du contrôleur
        controller.addListener(clockPanel);
        controller.addListener(weatherPanel);


        
        // Écran noir : posé sur la "vitre" de la fenêtre, caché au départ
        setGlassPane(blackScreen);
        blackScreen.setVisible(false);

        // Double-clic sur la météo : afficher l'écran noir
        weatherPanel.addMouseListener(new MouseAdapter() {
           @Override
           public void mouseClicked(MouseEvent e) {
              if (e.getClickCount() == 2) {
                blackScreen.setVisible(true);
              }
            }   
        });

// Touche B : afficher ou retirer l'écran noir
getRootPane().registerKeyboardAction(
        e -> blackScreen.setVisible(!blackScreen.isVisible()),
        KeyStroke.getKeyStroke("B"),
        JComponent.WHEN_IN_FOCUSED_WINDOW
);
        // Touche Echap : arrêter le timer et quitter
        getRootPane().registerKeyboardAction(
                e -> {
                    controller.stop();
                    dispose();
                },
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // Création des zones provisoires
    private JPanel creerZoneProvisoire(String texte) {

        JPanel zone = new JPanel(new BorderLayout());

        zone.setBackground(new Color(30, 30, 30));
        zone.setPreferredSize(new Dimension(300, 150));

        JLabel label = new JLabel(
                texte,
                SwingConstants.CENTER
        );

        label.setForeground(Color.GRAY);
        label.setFont(
                new Font("SansSerif", Font.PLAIN, 24)
        );

        zone.add(label, BorderLayout.CENTER);

        return zone;
    }
}
