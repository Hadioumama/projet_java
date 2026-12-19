package ui;

import core.ClockListener;
import model.Prayer;
import services.ReminderRules;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;   // permet de créer une liste sécurisée pour les accès simultanés
import javax.swing.JPanel;

public class ReminderPanel extends JPanel implements ClockListener {

    // Définit la méthode qui sera appelée lorsqu'un rappel commence
    public interface ReminderListener {
        void onReminderStarted(Prayer priere);
    }

    private static final int TAILLE_REFERENCE = 100;
    private static final double MARGE = 0.8;   // 80 % pour le texte, le reste reste vide
    private List<Prayer> prieres = new ArrayList<>();
    private int minutesAvant = 0;
    private int dureeSecondes = 30;
    private String message = "";
    private boolean actif = false;
    List<ReminderListener> listeners = new CopyOnWriteArrayList<>();

    // Constructeur
    public ReminderPanel() {
        setBackground(Color.BLACK);   // initialise le panneau graphique
    }

    // Fournit à ReminderPanel la liste des prières de la journée
    public void setPrieres(List<Prayer> prieres) {
        this.prieres = prieres;
    }

    public void setRappel(int minutesAvant, int dureeSecondes, String message) {
        this.minutesAvant = minutesAvant;     // minutes avant que la prière commence
        this.dureeSecondes = dureeSecondes;   // durée pendant laquelle le rappel reste actif
        this.message = message;               // texte à afficher à l'écran
    }

    // Ajoute un observateur à la liste des écouteurs
    public void addReminderListener(ReminderListener listener) {
        if (listener == null || listeners.contains(listener)) {   // si listener nul ou déjà dans la liste
            return;
        }
        listeners.add(listener);
    }

    // Vérifie chaque seconde si le rappel doit commencer, pour informer les écouteurs
    @Override
    public void onSecondChanged(LocalDateTime date) {
        // Vérifie si la date et l'heure actuelles correspondent à la période du rappel
        boolean maintenant = ReminderRules.rappelActif(prieres, date, minutesAvant, dureeSecondes);

        // Si le rappel est actif maintenant et ne l'était pas avant
        if (maintenant && !actif) {
            Prayer concernee = ReminderRules.prochainePriereAvecAdhan(prieres, date);   // la prière concernée
            if (concernee != null) {
                // On appelle la méthode onReminderStarted() de chaque écouteur enregistré
                for (ReminderListener l : listeners) {
                    l.onReminderStarted(concernee);
                }
            }
        }

        actif = maintenant;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!actif || message.isEmpty() || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        Font police = policeAdaptee(g, message, getWidth(), getHeight());
        FontMetrics fm = g.getFontMetrics(police);
        g.setFont(police);
        g.setColor(Color.WHITE);
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(message, x, y);
    }

    private Font policeAdaptee(Graphics g, String modele, int largeurMax, int hauteurMax) {
        Font ref = new Font("SansSerif", Font.BOLD, TAILLE_REFERENCE);
        FontMetrics fm = g.getFontMetrics(ref);
        double rapportLargeur = (double) largeurMax / fm.stringWidth(modele);
        double rapportHauteur = (double) hauteurMax / fm.getHeight();
        float taille = Math.max(1f,
                (float) (TAILLE_REFERENCE * Math.min(rapportLargeur, rapportHauteur) * MARGE));
        return ref.deriveFont(taille);
    }
}