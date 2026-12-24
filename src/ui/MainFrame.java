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

    // Durée d'affichage des azkar après la fin de la prière
    private static final int AZKAR_DUREE_MINUTES =2;

    // Hauteur du diaporama sous le tableau des prières (le reste de la place va à PrayerDisplay)
    private static final int HAUTEUR_DIAPORAMA = 80;

    // Le moteur de temps, les paramètres et la langue : gardés pour les méthodes de la classe
    private final AppController controller;
    private final Settings settings;
    private final LanguageManager lang;

    // Écran noir (affiche seulement l'heure)
    private final BlackScreenPanel blackScreen = new BlackScreenPanel();

    // Panneau de l'horloge
    private final ClockPanel clockPanel = new ClockPanel();

    // Fond de la fenêtre (image ou noir)
    private BackgroundPanel fond;

    // Diaporama (textes et images) et texte défilant
    private final SlidesPanel slidesPanel = new SlidesPanel();
    private TickerPanel tickerPanel;

    // Météo : gardée dans un attribut pour pouvoir la recharger quand la ville change
    private WeatherPanel weatherPanel;

    // Bandeau du haut : nom de la mosquée, date du jour et date hijri
    private DatePanel datePanel;

    // Gardés en attributs pour pouvoir masquer PrayerDisplay pendant les azkar
    private PrayerDisplay prayerDisplay;
    private JPanel centre;
    private boolean azkarEnCours = false;

    // Lecture des annonces et des diapositives dans les fichiers
    private final AnnouncementManager annonces = new AnnouncementManager();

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

        // Le fond de la fenêtre : tous les panneaux sont posés dessus
        fond = new BackgroundPanel(settings.getBackgroundPath());
        fond.setLayout(new BorderLayout());
        setContentPane(fond);

        // 1. Zone du haut : le bandeau de la date, puis l'horloge
        datePanel = new DatePanel(settings, lang);
        datePanel.setPreferredSize(new Dimension(0, 80));
        datePanel.setOnLogoDoubleClick(() -> blackScreen.setVisible(true));   // double-clic sur le logo : écran noir
        clockPanel.setPreferredSize(new Dimension(0, 130));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(datePanel, BorderLayout.NORTH);
        haut.add(clockPanel, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        // 2. Zone du centre : PrayerDisplay en haut, le diaporama en dessous.
        // PrayerDisplay contient le compte à rebours, le tableau des prières, la date hijri,
        // le rappel et l'écran d'iqama. Il change d'écran tout seul et joue les sons.
        prayerDisplay = new PrayerDisplay(controller, calc, lang, settings);
        // PrayerDisplay est au CENTRE : il prend toute la place qui reste, donc le tableau des prières
        // (en bas de PrayerDisplay) n'est jamais coupé. Le diaporama a une hauteur fixe, dessous.
        slidesPanel.setPreferredSize(new Dimension(0, HAUTEUR_DIAPORAMA));

        centre = new JPanel(new BorderLayout());
        centre.add(prayerDisplay, BorderLayout.CENTER);
        centre.add(slidesPanel, BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);

        // Panneaux transparents : on voit l'image de fond à travers
        haut.setOpaque(false);
        clockPanel.setOpaque(false);
        centre.setOpaque(false);
        slidesPanel.setOpaque(false);
        rendreTransparent(prayerDisplay);   // tout ce qui est DANS PrayerDisplay aussi

        // 3. Zone météo
        weatherPanel = new WeatherPanel(settings, lang);
        weatherPanel.setPreferredSize(new Dimension(340, 0));
        add(weatherPanel, BorderLayout.LINE_END);   // LINE_END s'inverse en arabe

        // 4. Zone du texte défilant : posé dans une carte arrondie et semi-transparente
        tickerPanel = new TickerPanel(lang);
        tickerPanel.setOpaque(false);   // on voit la carte à travers
        CardPanel barreTexte = new CardPanel(new BorderLayout(), new Color(10, 12, 18, 175), 10);
        barreTexte.add(tickerPanel, BorderLayout.CENTER);
        barreTexte.setPreferredSize(new Dimension(0, 92));
        add(barreTexte, BorderLayout.SOUTH);

        // Annonces et diapositives lues dans les fichiers
        rechargerContenu();

        // Langues qui s'écrivent de droite à gauche
        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        // Inscription auprès du contrôleur : ces panneaux reçoivent l'heure chaque seconde.
        // (PrayerDisplay s'inscrit lui-même, pour ses propres panneaux.)
        controller.addListener(clockPanel);
        controller.addListener(datePanel);
        controller.addListener(weatherPanel);
        controller.addListener(slidesPanel);
        controller.addListener(blackScreen);   // l'écran noir affiche l'heure

        // Azkar après la prière : AzkarSession écoute l'état de l'écran ET l'heure,
        // et appelle demarrerAzkar / terminerAzkar au bon moment.
        AzkarSession azkarSession = new AzkarSession(
                AZKAR_DUREE_MINUTES, this::demarrerAzkar, this::terminerAzkar);
        prayerDisplay.addStateListener(azkarSession);
        controller.addListener(azkarSession);

        // Écran noir : posé sur la "vitre" de la fenêtre, caché au départ
        setGlassPane(blackScreen);
        blackScreen.setVisible(false);

        // Double-clic sur l'horloge : afficher l'écran noir
        clockPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    blackScreen.setVisible(true);
                }
            }
        });

        // 7 clics rapides sur la météo : réinitialiser l'application.
        // getClickCount() compte les clics qui se suivent très vite : au 7e, on y est.
        weatherPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 7) {
                    reinitialiser();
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

    // Rend un composant transparent, puis fait pareil pour tous ceux qu'il contient.
    // (Une méthode qui s'appelle elle-même s'appelle "récursive" : elle descend dans les
    // panneaux, puis dans les panneaux de ces panneaux, jusqu'au dernier.)
    private void rendreTransparent(Component composant) {
        if (composant instanceof JComponent) {
            ((JComponent) composant).setOpaque(false);
        }
        if (composant instanceof Container) {
            for (Component enfant : ((Container) composant).getComponents()) {
                rendreTransparent(enfant);
            }
        }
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
        weatherPanel.rafraichir();   // la ville a peut-être changé : on recharge la météo
        datePanel.rafraichir();      // le nom de la mosquée a peut-être changé
    }

    // Remet l'application à zéro : paramètres par défaut, annonces et diapositives d'origine.
    // Le compte administrateur est CONSERVÉ.
    private void reinitialiser() {
        // 1. Seul l'administrateur a le droit de tout effacer.
        AuthService auth = new AuthService();
        if (auth.compteExiste()) {
            LoginDialog login = new LoginDialog(this, auth, lang);
            if (!login.demanderConnexion()) {
                return;
            }
        }

        // 2. Demander confirmation
        int choix = JOptionPane.showConfirmDialog(this,
                lang.get("reset.confirm"),
                lang.get("reset.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }

        // 3. Effacer : on réécrit les paramètres par défaut, et on supprime les annonces
        new SettingsManager().save(new Settings());
        annonces.reset();

        JOptionPane.showMessageDialog(this,
                lang.get("reset.done"),
                lang.get("reset.title"),
                JOptionPane.INFORMATION_MESSAGE);

        // 4. On ferme : au prochain lancement, tout repart des valeurs par défaut
        controller.stop();
        dispose();
    }

    // Relit les fichiers d'annonces et de diapositives et met à jour les deux panneaux
    private void rechargerContenu() {
        tickerPanel.setAnnonces(annonces.loadAnnouncements());
        if (!azkarEnCours) {   // pendant les azkar, on ne remplace pas ce qui est affiché
            slidesPanel.setSlides(annonces.loadSlides());
        }
    }

    // Début des azkar : ils remplacent le diaporama et prennent toute la place du centre
    private void demarrerAzkar() {
        List<Slide> azkar = new AzkarManager().load();
        if (azkar.isEmpty()) {
            return;   // fichier absent ou vide : rien à afficher
        }
        azkarEnCours = true;
        slidesPanel.setSlides(azkar);
        centre.remove(slidesPanel);
        centre.add(slidesPanel, BorderLayout.CENTER);   // les azkar prennent toute la place
        prayerDisplay.setVisible(false);   // un composant caché est ignoré par la mise en page
        centre.revalidate();
        centre.repaint();
    }

    // Fin des azkar : on remet PrayerDisplay et le diaporama habituel
    private void terminerAzkar() {
        azkarEnCours = false;
        centre.remove(slidesPanel);
        centre.add(slidesPanel, BorderLayout.SOUTH);    // le diaporama redevient une bande en bas
        prayerDisplay.setVisible(true);
        slidesPanel.setSlides(annonces.loadSlides());
        centre.revalidate();
        centre.repaint();
    }
}