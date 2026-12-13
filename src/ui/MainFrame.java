package ui;

import core.AppController;
import model.Prayer;
import model.Settings;
import services.AnnouncementManager;
import services.AuthService;
import services.LanguageManager;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {

    // Paramètres et langue : gardés pour pouvoir ouvrir la fenêtre des paramètres
    private final Settings settings;
    private final LanguageManager lang;

    // Écran noir
    private final BlackScreenPanel blackScreen = new BlackScreenPanel();

    // Panneau de l'horloge
    private final ClockPanel clockPanel = new ClockPanel();

    // Panneau du compte à rebours (prochaine prière)
    private final NextPrayerPanel nextPanel = new NextPrayerPanel();

    // Panneau des six prières
    private final PrayerTimesPanel prayerPanel = new PrayerTimesPanel();

    // Fond de la fenêtre (image ou noir)
    private BackgroundPanel fond;

    // Diaporama (textes et images) et texte défilant
    private final SlidesPanel slidesPanel = new SlidesPanel();
    private TickerPanel tickerPanel;

    // Lecture des annonces et des diapositives dans les fichiers
    private final AnnouncementManager annonces = new AnnouncementManager();

    public MainFrame(
            AppController controller,
            Settings settings,
            LanguageManager lang,
            List<Prayer> prieres) {

        super(lang.get("app.title"));

        this.settings = settings;
        this.lang = lang;

        // Configuration de la fenêtre
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Le fond de la fenêtre : tous les panneaux sont posés dessus
        fond = new BackgroundPanel(settings.getBackgroundPath());
        fond.setLayout(new BorderLayout());
        setContentPane(fond);

        // 1. Zone du haut : horloge + compte à rebours côte à côte
        JPanel haut = new JPanel(new GridLayout(1, 2));
        haut.setBackground(Color.BLACK);
        haut.add(clockPanel);
        haut.add(nextPanel);
        haut.setPreferredSize(new Dimension(0, 200));
        add(haut, BorderLayout.NORTH);

        // 2. Zone du centre : les six prières en haut, le diaporama en dessous
        prayerPanel.setPreferredSize(new Dimension(0, 250));
        prayerPanel.setPrieres(prieres);
        JPanel centre = new JPanel(new BorderLayout());
        centre.setBackground(Color.BLACK);
        centre.add(prayerPanel, BorderLayout.NORTH);
        centre.add(slidesPanel, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // Panneaux transparents : on voit l'image de fond à travers
        haut.setOpaque(false);
        centre.setOpaque(false);
        clockPanel.setOpaque(false);
        nextPanel.setOpaque(false);
        prayerPanel.setOpaque(false);
        slidesPanel.setOpaque(false);

        // 3. Zone météo
        WeatherPanel weatherPanel = new WeatherPanel(settings, lang);
        weatherPanel.setPreferredSize(new Dimension(340, 0));
        add(weatherPanel, BorderLayout.LINE_END);   // LINE_END s'inverse en arabe

        // 4. Zone du texte défilant
        tickerPanel = new TickerPanel(lang);
        tickerPanel.setPreferredSize(new Dimension(0, 70));
        add(tickerPanel, BorderLayout.SOUTH);

        // Annonces et diapositives lues dans les fichiers
        rechargerContenu();

        // Les panneaux qui calculent le temps restant ont besoin des prières du jour
        // (à adapter selon le fichier NextPrayerPanel de ton amie)
        nextPanel.setPrieres(prieres);

        // Langues qui s'écrivent de droite à gauche
        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        // Inscription des panneaux auprès du contrôleur : ils reçoivent l'heure chaque seconde
        controller.addListener(clockPanel);
        controller.addListener(nextPanel);
        controller.addListener(weatherPanel);
        controller.addListener(slidesPanel);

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

        // Touche S : ouvrir la fenêtre des paramètres
        getRootPane().registerKeyboardAction(
                e -> ouvrirParametres(),
                KeyStroke.getKeyStroke("S"),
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

    // Seul point d'entrée vers les paramètres :
    // la connexion (ou la création du compte au premier lancement) est vérifiée ici
    private void ouvrirParametres() {
        AuthService auth = new AuthService();

        if (!auth.compteExiste()) {
            // Premier lancement : aucun compte n'existe, la personne en crée un
            CreateAccountDialog creation = new CreateAccountDialog(this, auth, lang);
            if (!creation.demanderCreation()) {
                return;   // création annulée : on n'ouvre rien
            }
        } else {
            // Cas normal : un compte existe, la personne se connecte
            LoginDialog login = new LoginDialog(this, auth, lang);
            if (!login.demanderConnexion()) {
                return;   // connexion échouée ou annulée : on n'ouvre rien
            }
        }
        new SettingsFrame(this, settings, lang).setVisible(true);

        // Les annonces, le diaporama et le fond ont peut-être changé : on les met à jour tout de suite
        rechargerContenu();
        fond.setImage(settings.getBackgroundPath());
    }

    // Relit les fichiers d'annonces et de diapositives et met à jour les deux panneaux
    private void rechargerContenu() {
        tickerPanel.setAnnonces(annonces.loadAnnouncements());
        slidesPanel.setSlides(annonces.loadSlides());
    }
}