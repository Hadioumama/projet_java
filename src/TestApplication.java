import core.AppController;
import core.DayWatcher;
import core.StateManager;
import model.Prayer;
import services.LanguageManager;
import services.PrayerTimesCalculator;
import services.SoundPlayer;
import services.SoundAlert;
import ui.ClockPanel;
import ui.IqamaPanel;
import ui.NextPrayerPanel;
import ui.PrayerTimesPanel;
import services.HijriDateService;
import javax.swing.JLabel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class TestApplication {

    // 0 en fonctionnement normal. Pour le test B (voir plus bas), mettre 700.
    private static final int SUPPLEMENT_IQAMA=0;
    private static final boolean MODE_TEST_SON = false;     // true pour tester
    private static final Prayer.Type PRIERE_TEST = Prayer.Type.DOHR;   // la PROCHAINE prière du jour
    public static void main(String[] args) {
        AppController controller = new AppController();
        LanguageManager langue = new LanguageManager("fr");
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);
            
        // les panneaux et le gestionnaire d'états
        ClockPanel horloge = new ClockPanel();
        NextPrayerPanel compteARebours = new NextPrayerPanel();
        PrayerTimesPanel tableau = new PrayerTimesPanel();
        IqamaPanel iqama = new IqamaPanel();
        StateManager etats = new StateManager();
         SoundPlayer adhan = new SoundPlayer();
         HijriDateService hijri = new HijriDateService();
         hijri.setDecalageJours(0);
         JLabel dateHijri = new JLabel();
         dateHijri.setHorizontalAlignment(JLabel.CENTER);
         dateHijri.setText(hijri.getDateHijriTexte(LocalDate.now()));
        dateHijri.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        dateHijri.setPreferredSize(new Dimension(0, 40));
        dateHijri.setForeground(Color.WHITE);
         adhan.charger("src/resources/audio/adhan.wav");
        SoundPlayer sonIqama = new SoundPlayer();
        sonIqama.charger("src/resources/audio/iqama.wav");
        compteARebours.setPreferredSize(new Dimension(0, 120));
        tableau.setPreferredSize(new Dimension(0, 120));
        compteARebours.setLanguageManager(langue);
        tableau.setLanguageManager(langue);
        iqama.setLanguageManager(langue);
        if (MODE_TEST_SON) {
    LocalDateTime heureNormale = null;
    for (Prayer p : calc.calculate(LocalDate.now())) {
        if (p.getType() == PRIERE_TEST) {
            heureNormale = p.getTime();
        }
    }
    LocalDateTime cible = LocalDateTime.now().plusMinutes(1);
    calc.setAjustement(PRIERE_TEST, (int) Duration.between(heureNormale, cible).toMinutes());
}
        // les délais d'iqama (plus tard : lus dans Settings)
        etats.setDelaiIqama(Prayer.Type.FAJR, 25 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.DOHR, 15 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.ASR, 15 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.MGRB, 10 + SUPPLEMENT_IQAMA);
        etats.setDelaiIqama(Prayer.Type.ISHA, 15 + SUPPLEMENT_IQAMA);
         if (MODE_TEST_SON) {
         etats.setDelaiIqama(PRIERE_TEST, 4);   // iqama de 1 minute
         etats.setDureePriere(1);               // prière de 1 minute
}
        // les trois écrans
        JPanel haut = new JPanel(new BorderLayout());


dateHijri.setText("TEST AFFICHAGE DATE HIJRI");

dateHijri.setHorizontalAlignment(JLabel.CENTER);

dateHijri.setFont(
    new java.awt.Font("Arial", java.awt.Font.BOLD, 25)
);

dateHijri.setForeground(Color.YELLOW);

dateHijri.setBackground(Color.BLUE);

dateHijri.setOpaque(true);

dateHijri.setPreferredSize(new Dimension(0, 60));

dateHijri.setVisible(true);

JPanel normal = new JPanel(new BorderLayout());
normal.add(haut, BorderLayout.NORTH);
normal.add(horloge, BorderLayout.CENTER);
normal.add(tableau, BorderLayout.SOUTH);

        JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);

        CardLayout cartes = new CardLayout();
        JPanel conteneur = new JPanel(cartes);
        conteneur.add(normal, "NORMAL");
        conteneur.add(iqama, "IQAMA");
        conteneur.add(ecranPriere, "PRAYER");

        JFrame fenetre = new JFrame("Test application");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(900, 500);
        fenetre.add(conteneur);
 
        // l'écouteur d'état, inscrit AVANT le démarrage
        etats.addStateListener((etat, priere) -> {
            if (etat == StateManager.State.IQAMA) {
                iqama.setIqama(priere, etats.getFinIqama());
            }
            cartes.show(conteneur, etat.name());
            
    LocalDateTime maintenant = etats.getInstantCourant();
    if (SoundAlert.adhanDoitJouer(etat, priere, maintenant)) {
        adhan.jouer();
    }
    if (SoundAlert.iqamaDoitJouer(etat, etats.getFinIqama(), maintenant)) {
        adhan.arreter();       // coupe l'adhan s'il joue encore
        sonIqama.jouer();
    }
        });

        // le rafraîchissement : démarrage ET changement de jour
        DayWatcher guetteur = new DayWatcher(jour -> {
            System.out.println("RAFRAICHISSEMENT pour " + jour);
             // Actualiser la date Hijri
            dateHijri.setText(hijri.getDateHijriTexte(jour)); 
            tableau.setPrieres(calc.calculate(jour));
            List<Prayer> troisJours = calc.calculateJours(jour.minusDays(1), 3);
            compteARebours.setPrieres(troisJours);
            etats.setPrieres(troisJours);
        });

        // l'ordre d'inscription compte : le guetteur remplit les listes d'abord
        controller.addListener(guetteur);
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(horloge);
        controller.addListener(compteARebours);

        fenetre.setVisible(true);
        controller.start();      // en dernier
    }
}