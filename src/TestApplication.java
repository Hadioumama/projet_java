
import core.AppController;
import core.DayWatcher;
import core.StateManager;

import model.Prayer;

import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.ReminderRules;
import services.SoundPlayer;
import services.SoundAlert;
import services.HijriDateService;

import ui.ClockPanel;
import ui.IqamaPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;
import ui.ReminderPanel;

import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.ZoneId;

import java.util.List;

public class TestApplication {

    // Configuration des tests
    private static final int SUPPLEMENT_IQAMA = 0;
    private static final boolean MODE_TEST_SON = true;
    private static final Prayer.Type PRIERE_TEST = Prayer.Type.ISHA;

    // Configuration du rappel
    private static final int MINUTES_RAPPEL = 1;
    private static final int DUREE_RAPPEL_SECONDES = 30;

    public static void main(String[] args) {

        // Initialisation du contrôleur et des services
        AppController controller = new AppController();

        LanguageManager langue = new LanguageManager("fr");

        ZoneId zone = ZoneId.of("Africa/Casablanca");

        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882,
                -6.841650,
                zone,
                19,
                17
        );

        // Création des panneaux
        ClockPanel horloge = new ClockPanel();
        NextPrayerPanel compteARebours = new NextPrayerPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        IqamaPanel iqama = new IqamaPanel();

        // Gestionnaire des états
        StateManager etats = new StateManager();

        // Gestion des sons
        SoundPlayer adhan = new SoundPlayer();
        adhan.charger("src/resources/audio/adhan.wav");

        SoundPlayer sonIqama = new SoundPlayer();
        sonIqama.charger("src/resources/audio/iqama.wav");

        SoundPlayer sonRappel = new SoundPlayer();
        sonRappel.charger("src/resources/audio/rappel.wav");

        // Date Hijri
        HijriDateService hijri = new HijriDateService();
        hijri.setDecalageJours(0);

        JLabel dateHijri = new JLabel();
        dateHijri.setHorizontalAlignment(JLabel.CENTER);
        dateHijri.setText(
                hijri.getDateHijriTexte(LocalDate.now(zone))
        );
        dateHijri.setFont(
                new java.awt.Font("Arial", java.awt.Font.BOLD, 20)
        );
        dateHijri.setForeground(Color.WHITE);
        dateHijri.setBackground(Color.BLACK);
        dateHijri.setOpaque(true);

        // Configuration des panneaux
        compteARebours.setPreferredSize(new Dimension(0, 120));
        tableau.setPreferredSize(new Dimension(0, 120));

        compteARebours.setLanguageManager(langue);
        tableau.setLanguageManager(langue);
        iqama.setLanguageManager(langue);

        // Configuration du test sonore
        if (MODE_TEST_SON) {

            LocalDateTime heureNormale = null;

            for (Prayer p : calc.calculate(LocalDate.now(zone))) {

                if (p.getType() == PRIERE_TEST) {
                    heureNormale = p.getTime();
                }
            }

            if (heureNormale == null) {
                throw new IllegalStateException(
                        "Prière de test introuvable"
                );
            }

            LocalDateTime cible = LocalDateTime.now(zone).plusMinutes(3);

            calc.setAjustement(
                    PRIERE_TEST,
                    (int) Duration.between(
                            heureNormale,
                            cible
                    ).toMinutes()
            );
        }

        // Délais d'iqama
        etats.setDelaiIqama(
                Prayer.Type.FAJR, 25 + SUPPLEMENT_IQAMA
        );

        etats.setDelaiIqama(
                Prayer.Type.DOHR, 15 + SUPPLEMENT_IQAMA
        );

        etats.setDelaiIqama(
                Prayer.Type.ASR, 15 + SUPPLEMENT_IQAMA
        );

        etats.setDelaiIqama(
                Prayer.Type.MGRB, 10 + SUPPLEMENT_IQAMA
        );

        etats.setDelaiIqama(
                Prayer.Type.ISHA, 15 + SUPPLEMENT_IQAMA
        );

        if (MODE_TEST_SON) {

            etats.setDelaiIqama(PRIERE_TEST, 4);
            etats.setDureePriere(1);
        }

        // Création du bandeau de rappel
        ReminderPanel bandeau = new ReminderPanel();

        bandeau.setPreferredSize(new Dimension(0, 50));

        bandeau.setRappel(
                MINUTES_RAPPEL,
                DUREE_RAPPEL_SECONDES,
                "Préparez-vous pour la prière"
        );

        // Construction de l'écran NORMAL

        JPanel haut = new JPanel(new BorderLayout());

        haut.add(compteARebours, BorderLayout.CENTER);
        haut.add(dateHijri, BorderLayout.SOUTH);

        JPanel bas = new JPanel(new BorderLayout());

        bas.add(bandeau, BorderLayout.NORTH);
        bas.add(tableau, BorderLayout.CENTER);

        JPanel normal = new JPanel(new BorderLayout());

        normal.add(haut, BorderLayout.NORTH);
        normal.add(horloge, BorderLayout.CENTER);
        normal.add(bas, BorderLayout.SOUTH);

        // Écran IQAMA
        // Le panneau Iqama est utilisé directement.

        // Écran PRAYER
        JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);

        // Gestion des trois écrans
        CardLayout cartes = new CardLayout();

        JPanel conteneur = new JPanel(cartes);

        conteneur.add(normal, "NORMAL");
        conteneur.add(iqama, "IQAMA");
        conteneur.add(ecranPriere, "PRAYER");

        // Fenêtre principale
        JFrame fenetre = new JFrame("Test application");

        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(900, 500);
        fenetre.setLocationRelativeTo(null);
        fenetre.add(conteneur);

        // Écouteur des changements d'état
        etats.addStateListener((etat, priere) -> {

            if (etat == StateManager.State.IQAMA) {

                iqama.setIqama(
                        priere,
                        etats.getFinIqama()
                );
            }

            cartes.show(conteneur, etat.name());

            LocalDateTime maintenant = etats.getInstantCourant();

            // Déclenchement de l'adhan
            if (SoundAlert.adhanDoitJouer(
                    etat, priere, maintenant)) {

                adhan.jouer();
            }

            // Déclenchement de l'iqama
            if (SoundAlert.iqamaDoitJouer(
                    etat,
                    etats.getFinIqama(),
                    maintenant)) {

                adhan.arreter();
                sonIqama.jouer();
            }
        });

        // Écouteur du bandeau de rappel
        bandeau.addReminderListener(priere -> {

            LocalDateTime debut = ReminderRules.debutRappel(
                    priere,
                    MINUTES_RAPPEL
            );

            if (SoundAlert.rappelDoitJouer(
                    debut,
                    etats.getInstantCourant())) {

                sonRappel.jouer();
            }
        });

        // Surveillance du changement de jour
        DayWatcher guetteur = new DayWatcher(jour -> {

            System.out.println("RAFRAICHISSEMENT pour " + jour);

            // Actualisation de la date Hijri
            dateHijri.setText(
                    hijri.getDateHijriTexte(jour)
            );

            // Calcul des prières du jour
            tableau.setPrieres(
                    calc.calculate(jour)
            );

            // Calcul des prières sur trois jours
            List<Prayer> troisJours = calc.calculateJours(
                    jour.minusDays(1),
                    3
            );

            // Actualisation du compte à rebours
            compteARebours.setPrieres(troisJours);

            // Actualisation du gestionnaire d'états
            etats.setPrieres(troisJours);

            // Actualisation du bandeau de rappel
            bandeau.setPrieres(troisJours);
        });

        // Inscription des écouteurs
        // L'ordre est important : DayWatcher doit remplir les listes d'abord.

        controller.addListener(guetteur);
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(horloge);
        controller.addListener(compteARebours);
        controller.addListener(bandeau);

        // Affichage et démarrage
        fenetre.setVisible(true);

        controller.start();
    }
}
