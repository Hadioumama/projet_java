package ui;

import core.AppController;
import core.DayWatcher;
import core.StateManager;
import model.Prayer;
import model.Settings;
import services.HijriDateService;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.ReminderRules;
import services.SoundAlert;
import services.SoundPlayer;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PrayerDisplay extends JPanel {

    private static final Prayer.Type[] TYPES = {
        Prayer.Type.FAJR, Prayer.Type.SHRQ, Prayer.Type.DOHR,
        Prayer.Type.ASR, Prayer.Type.MGRB, Prayer.Type.ISHA
    };

    // CardLayout : affiche UN SEUL des écrans à la fois (NORMAL, IQAMA ou PRAYER)
    private final CardLayout cartes = new CardLayout();

    // L'état de l'écran (NORMAL, IQAMA, PRAYER) : gardé en attribut pour que MainFrame puisse l'écouter
    private final StateManager etats = new StateManager();

    public PrayerDisplay(AppController controller, PrayerTimesCalculator calc,
                         LanguageManager langue, Settings settings) {
        setLayout(cartes);
        setBackground(Color.BLACK);

        NextPrayerPanel compteARebours = new NextPrayerPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        IqamaPanel iqama = new IqamaPanel();
        ReminderPanel bandeau = new ReminderPanel();
        HijriDateService hijri = new HijriDateService();

        // Dimensions des composants graphiques (largeur, hauteur)
        compteARebours.setPreferredSize(new Dimension(0, 120));
        tableau.setPreferredSize(new Dimension(0, 150));
        bandeau.setPreferredSize(new Dimension(0, 50));

        compteARebours.setLanguageManager(langue);
        tableau.setLanguageManager(langue);
        iqama.setLanguageManager(langue);

        // Le rappel avant les prières : les valeurs viennent des paramètres.
        // Ces lignes doivent être DANS le constructeur : c'est ici que settings,
        // langue et bandeau existent.
        final int minutesRappel = settings.getReminderMinutes();
        final int dureeRappel = settings.getReminderSeconds();
        final String messageRappel = langue.get("reminder.message");
        bandeau.setRappel(minutesRappel, dureeRappel, messageRappel);

        // Facteur de l'Asr : une seule fois, avant la boucle
        calc.setFacteurAsr(settings.getAsrFactor());

        // Ajustements et délais d'iqama lus dans settings
        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            calc.setAjustement(TYPES[i], settings.getAdjustment(i));
            etats.setDelaiIqama(TYPES[i], settings.getIqama(i));
        }

        // Les sons sont chargés une seule fois
        SoundPlayer adhan = new SoundPlayer();
        adhan.charger("src/resources/audio/adhan.wav");
        SoundPlayer sonIqama = new SoundPlayer();
        sonIqama.charger("src/resources/audio/iqama.wav");
        SoundPlayer sonRappel = new SoundPlayer();
        sonRappel.charger("src/resources/audio/rappel.wav");

        // La date hijri
        JLabel dateHijri = new JLabel("", JLabel.CENTER);
        dateHijri.setFont(new Font("Arial", Font.BOLD, 20));
        dateHijri.setForeground(Color.WHITE);
        dateHijri.setBackground(Color.BLACK);
        dateHijri.setOpaque(true);

        // Écran normal
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(Color.BLACK);
        haut.add(compteARebours, BorderLayout.CENTER);
        haut.add(dateHijri, BorderLayout.SOUTH);

        JPanel normal = new JPanel(new BorderLayout());
        normal.setBackground(Color.BLACK);
        normal.add(bandeau, BorderLayout.NORTH);
        normal.add(haut, BorderLayout.CENTER);
        normal.add(tableau, BorderLayout.SOUTH);

        // Écran de prière
        JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);

        // Les trois écrans sont ajoutés avec un nom, pour pouvoir les afficher avec cartes.show(...)
        add(normal, "NORMAL");
        add(iqama, "IQAMA");
        add(ecranPriere, "PRAYER");

        // Changement d'état de l'écran et du son
        etats.addStateListener((etat, priere) -> {
            if (etat == StateManager.State.IQAMA) {
                iqama.setIqama(priere, etats.getFinIqama());
            }
            cartes.show(this, etat.name());   // affiche l'écran qui porte le nom de l'état

            LocalDateTime maintenant = etats.getInstantCourant();
            if (SoundAlert.adhanDoitJouer(etat, priere, maintenant)) {
                adhan.jouer();
            }
            if (SoundAlert.iqamaDoitJouer(etat, etats.getFinIqama(), maintenant)) {
                adhan.arreter();
                sonIqama.jouer();
            }
        });

        // Début du rappel : le son
        bandeau.addReminderListener(priere -> {
            LocalDateTime debut = ReminderRules.debutRappel(priere, minutesRappel);
            if (SoundAlert.rappelDoitJouer(debut, etats.getInstantCourant())) {
                sonRappel.jouer();
            }
        });

        // Démarrage et changement de jour
        DayWatcher guetteur = new DayWatcher(jour -> {
            dateHijri.setText(hijri.getDateHijriTexte(jour));
            tableau.setPrieres(calc.calculate(jour));
            List<Prayer> troisJours = calc.calculateJours(jour.minusDays(1), 3);
            compteARebours.setPrieres(troisJours);
            bandeau.setPrieres(troisJours);
            etats.setPrieres(troisJours);
        });

        // L'ordre compte : le guetteur remplit les listes, l'état précède l'iqama et le bandeau
        controller.addListener(guetteur);
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(bandeau);
        controller.addListener(compteARebours);
    }

    // Permet à MainFrame d'être prévenu quand l'état change (par exemple pour les azkar après la prière)
    public void addStateListener(StateManager.StateListener listener) {
        etats.addStateListener(listener);
    }
}