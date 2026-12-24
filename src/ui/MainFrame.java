
package ui;

import core.AppController;
import core.AzkarSession;
import model.Settings;
import model.Slide;
import services.AnnouncementManager;
import services.AzkarManager;
import services.AuthService;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SettingsManager;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {

    private static final int AZKAR_DUREE_MINUTES = 5;
    private final AppController controller;
    private final Settings settings;
    private final LanguageManager lang;

    private final BlackScreenPanel blackScreen = new BlackScreenPanel();
    private final ClockPanel clockPanel = new ClockPanel();

    private BackgroundPanel fond;

    private final SlidesPanel slidesPanel = new SlidesPanel();
    private TickerPanel tickerPanel;
    private WeatherPanel weatherPanel;
    private DatePanel datePanel;

    private PrayerDisplay prayerDisplay;
    private JPanel centre;

    private boolean azkarEnCours = false;

    private final AnnouncementManager annonces =
            new AnnouncementManager();

    public MainFrame(
            AppController controller,
            Settings settings,
            LanguageManager lang,
            PrayerTimesCalculator calc) {

        super(lang.get("app.title"));

        this.controller = controller;
        this.settings = settings;
        this.lang = lang;

        // Configuration de la fenêtre
        //setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Fond de la fenêtre
        fond = new BackgroundPanel(settings.getBackgroundPath());
        fond.setLayout(new BorderLayout());
        setContentPane(fond);

        // 1. Zone supérieure : date et horloge
        datePanel = new DatePanel(settings, lang);
        datePanel.setPreferredSize(new Dimension(0, 80));
        datePanel.setOnLogoDoubleClick(() -> blackScreen.setVisible(true));
        clockPanel.setPreferredSize(new Dimension(0, 130));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(datePanel, BorderLayout.NORTH);
        haut.add(clockPanel, BorderLayout.CENTER);

        add(haut, BorderLayout.NORTH);

        // 2. Zone centrale : prières et diapositives
        prayerDisplay = new PrayerDisplay(
                controller, calc, lang, settings);

        prayerDisplay.setPreferredSize(new Dimension(0, 300));

        centre = new JPanel(new BorderLayout());
        centre.add(prayerDisplay, BorderLayout.NORTH);
        centre.add(slidesPanel, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);

        // Transparence des panneaux
        haut.setOpaque(false);
        clockPanel.setOpaque(false);
        centre.setOpaque(false);
        slidesPanel.setOpaque(false);

        rendreTransparent(prayerDisplay);

        // 3. Zone météo
        weatherPanel = new WeatherPanel(settings, lang);
        weatherPanel.setPreferredSize(new Dimension(340, 0));

        add(weatherPanel, BorderLayout.LINE_END);

        // 4. Zone du texte défilant
        tickerPanel = new TickerPanel(lang);
        tickerPanel.setOpaque(false);

        CardPanel barreTexte = new CardPanel(
                new BorderLayout(),
                new Color(10, 12, 18, 175),
                10);

        barreTexte.add(tickerPanel, BorderLayout.CENTER);
        barreTexte.setPreferredSize(new Dimension(0, 92));

        add(barreTexte, BorderLayout.SOUTH);

        // Chargement des annonces et diapositives
        rechargerContenu();

        // Gestion de la langue arabe
        if (lang.isRightToLeft()) {
            applyComponentOrientation(
                    ComponentOrientation.RIGHT_TO_LEFT);
        }

        // Inscription des panneaux au contrôleur
        controller.addListener(clockPanel);
        controller.addListener(datePanel);
        controller.addListener(weatherPanel);
        controller.addListener(slidesPanel);
        controller.addListener(blackScreen);

        // Gestion des azkar après la prière
        AzkarSession azkarSession = new AzkarSession(
                AZKAR_DUREE_MINUTES,
                this::demarrerAzkar,
                this::terminerAzkar);

        prayerDisplay.addStateListener(azkarSession);
        controller.addListener(azkarSession);

        // Écran noir
        setGlassPane(blackScreen);
        blackScreen.setVisible(false);

        // Double-clic sur l'horloge
        clockPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    blackScreen.setVisible(true);
                }
            }
        });

        // Sept clics rapides sur la météo
        weatherPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 7) {
                    reinitialiser();
                }
            }
        });

        // Touche B : écran noir
        getRootPane().registerKeyboardAction(
                e -> blackScreen.setVisible(
                        !blackScreen.isVisible()),
                KeyStroke.getKeyStroke("B"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Touche S : paramètres
        getRootPane().registerKeyboardAction(
                e -> ouvrirParametres(),
                KeyStroke.getKeyStroke("S"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Échap : quitter
        getRootPane().registerKeyboardAction(
                e -> {
                    controller.stop();
                    dispose();
                },
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // Rend un composant et ses enfants transparents
    private void rendreTransparent(Component composant) {

        if (composant instanceof JComponent) {
            ((JComponent) composant).setOpaque(false);
        }

        if (composant instanceof Container) {
            for (Component enfant :
                    ((Container) composant).getComponents()) {
                rendreTransparent(enfant);
            }
        }
    }

    // Ouverture des paramètres après authentification
    private void ouvrirParametres() {

        AuthService auth = new AuthService();

        if (!auth.compteExiste()) {

            CreateAccountDialog creation =
                    new CreateAccountDialog(this, auth, lang);

            if (!creation.demanderCreation()) {
                return;
            }

        } else {

            LoginDialog login =
                    new LoginDialog(this, auth, lang);

            if (!login.demanderConnexion()) {
                return;
            }
        }

        new SettingsFrame(this, settings, lang).setVisible(true);

        // Actualisation après modification des paramètres
        rechargerContenu();

        // Mise à jour du fond
        fond.setImage(settings.getBackgroundPath());

        // Actualisation météo et date
        weatherPanel.rafraichir();
        datePanel.rafraichir();
    }

    // Réinitialisation de l'application
    private void reinitialiser() {

        AuthService auth = new AuthService();

        if (auth.compteExiste()) {

            LoginDialog login =
                    new LoginDialog(this, auth, lang);

            if (!login.demanderConnexion()) {
                return;
            }
        }

        int choix = JOptionPane.showConfirmDialog(
                this,
                lang.get("reset.confirm"),
                lang.get("reset.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choix != JOptionPane.YES_OPTION) {
            return;
        }

        new SettingsManager().save(new Settings());
        annonces.reset();

        JOptionPane.showMessageDialog(
                this,
                lang.get("reset.done"),
                lang.get("reset.title"),
                JOptionPane.INFORMATION_MESSAGE);

        controller.stop();
        dispose();
    }

    // Recharge les annonces et les diapositives
    private void rechargerContenu() {

        tickerPanel.setAnnonces(
                annonces.loadAnnouncements());

        if (!azkarEnCours) {
            slidesPanel.setSlides(
                    annonces.loadSlides());
        }
    }

    // Début des azkar
    private void demarrerAzkar() {

        List<Slide> azkar =
                new AzkarManager().load();

        if (azkar.isEmpty()) {
            return;
        }

        azkarEnCours = true;

        slidesPanel.setSlides(azkar);
        prayerDisplay.setVisible(false);

        centre.revalidate();
        centre.repaint();
    }

    // Fin des azkar
    private void terminerAzkar() {

        azkarEnCours = false;

        prayerDisplay.setVisible(true);

        slidesPanel.setSlides(
                annonces.loadSlides());

        centre.revalidate();
        centre.repaint();
    }
}
