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

public class PrayerDisplay extends JPanel{
    //les rappel avant les prieres
final int minutesRappel = settings.getReminderMinutes();
final int dureeRappel = settings.getReminderSeconds();
final String messageRappel = langue.get("reminder.message");

bandeau.setRappel(minutesRappel, dureeRappel, messageRappel);
     private static final Prayer.Type[] TYPES = {
        Prayer.Type.FAJR, Prayer.Type.SHRQ, Prayer.Type.DOHR,
        Prayer.Type.ASR, Prayer.Type.MGRB, Prayer.Type.ISHA
    };
    private final  CardLayout cartes=new CardLayout();//gére la disposition des conteneur dans chaque ongle
    
    public PrayerDisplay(AppController controller, PrayerTimesCalculator calc,
                         LanguageManager langue, Settings settings) {
    setLayout(cartes);
    setBackground(Color.BLACK);
    NextPrayerPanel compteARebours = new NextPrayerPanel();
    PrayerTimesPanel tableau = new PrayerTimesPanel();
    IqamaPanel iqama = new IqamaPanel();
    ReminderPanel bandeau = new ReminderPanel();
    StateManager etats = new StateManager();
    HijriDateService hijri = new HijriDateService();      

     //pour déterminer dimesion d es composants graphique  (lageur,longeur)
    compteARebours.setPreferredSize(new Dimension(0, 120));
    tableau.setPreferredSize(new Dimension(0, 150));
    bandeau.setPreferredSize(new Dimension(0, 50));
    
    compteARebours.setLanguageManager(langue);
    tableau.setLanguageManager(langue);
    iqama.setLanguageManager(langue);

    bandeau.setRappel(MINUTES_RAPPEL, DUREE_RAPPEL_SECONDES, MESSAGE_RAPPEL);
    
    //Ajustement  et délais d'iqama lus dans  settings
    for (int i = 0; i < Settings.NB_PRIERES; i++) {
            calc.setAjustement(TYPES[i], settings.getAdjustment(i));
            etats.setDelaiIqama(TYPES[i], settings.getIqama(i));
            calc.setFacteurAsr(settings.getAsrFactor());
        }
    //les sons charger  une seul fois  
    SoundPlayer adhan = new SoundPlayer();
    adhan.charger("src/resources/audio/adhan.wav");
    SoundPlayer sonIqama = new SoundPlayer();
    sonIqama.charger("src/resources/audio/iqama.wav");
    SoundPlayer sonRappel = new SoundPlayer();
    sonRappel.charger("src/resources/audio/rappel.wav");


     //la date hijri
      JLabel dateHijri = new JLabel("", JLabel.CENTER);
        dateHijri.setFont(new Font("Arial", Font.BOLD, 20));
        dateHijri.setForeground(Color.WHITE);
        dateHijri.setBackground(Color.BLACK);
        dateHijri.setOpaque(true);
    //écran  normale 
    JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(Color.BLACK);
        haut.add(compteARebours, BorderLayout.CENTER);
        haut.add(dateHijri, BorderLayout.SOUTH);
     JPanel normal = new JPanel(new BorderLayout());
        normal.setBackground(Color.BLACK);
        normal.add(bandeau, BorderLayout.NORTH);
        normal.add(haut, BorderLayout.CENTER);
        normal.add(tableau, BorderLayout.SOUTH);  
    //écran prayer
     JPanel ecranPriere = new JPanel();
        ecranPriere.setBackground(Color.BLACK);
        //ajout des 3  conteneur au conteneur parent JPanel 
        add(normal, "NORMAL");
        add(iqama, "IQAMA");
        add(ecranPriere, "PRAYER");
    //changement d'état écran et son
    etats.addStateListener((etat,priere)->{//les parametre de fonction lambda ne besoin pas de déclaration préalable , se fait directement dans les ()
        if(etat==StateManager.State.IQAMA){
             iqama.setIqama(priere, etats.getFinIqama());
        }
        cartes.show(this, etat.name());//affiche paneau correspond a etat demander
          LocalDateTime maintenant = etats.getInstantCourant();
            if (SoundAlert.adhanDoitJouer(etat, priere, maintenant)) {
                adhan.jouer();
            }
            if (SoundAlert.iqamaDoitJouer(etat, etats.getFinIqama(), maintenant)) {
                adhan.arreter();
                sonIqama.jouer();
            }
        });
        //début de rappel : les son 
          bandeau.addReminderListener(priere -> {
            LocalDateTime debut = ReminderRules.debutRappel(priere, MINUTES_RAPPEL);
            if (SoundAlert.rappelDoitJouer(debut, etats.getInstantCourant())) {
                sonRappel.jouer();
            }
        });

        // démarrage et changement de jour
        DayWatcher guetteur = new DayWatcher(jour -> {
            dateHijri.setText(hijri.getDateHijriTexte(jour));
            tableau.setPrieres(calc.calculate(jour));
            List<Prayer> troisJours = calc.calculateJours(jour.minusDays(1), 3);
            compteARebours.setPrieres(troisJours);
            bandeau.setPrieres(troisJours);
            etats.setPrieres(troisJours);
        });

        //l'ordre compte:le guetteur remplit les listes, l'état précède l'iqama et le bandeau
        controller.addListener(guetteur);
        controller.addListener(etats);
        controller.addListener(iqama);
        controller.addListener(bandeau);
        controller.addListener(compteARebours);
}




}
