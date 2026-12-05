package ui;

import core.ClockListener;
import model.Settings;
import services.LanguageManager;
import services.WeatherService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeatherPanel extends JPanel implements ClockListener {

    private static final int MINUTES_ENTRE_ESSAIS = 10;

    private final Settings settings;
    private final LanguageManager lang;
    private final WeatherService service = new WeatherService();

    private final JLabel titre = new JLabel("", SwingConstants.CENTER);
    private final JPanel liste = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JLabel credit = new JLabel("", SwingConstants.CENTER);

    private LocalDateTime dernierEssai = null;   // dernière demande de mise à jour
    private boolean aDesDonnees = false;         // a-t-on des prévisions à l'écran ?

    public WeatherPanel(Settings settings, LanguageManager lang) {
        this.settings = settings;
        this.lang = lang;

        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(20, 20, 20));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        titre.setFont(new Font("SansSerif", Font.BOLD, 28));
        titre.setForeground(Color.WHITE);
        titre.setText(settings.getCity());

        liste.setOpaque(false);

        credit.setFont(new Font("SansSerif", Font.PLAIN, 12));
        credit.setForeground(Color.GRAY);
        credit.setText(lang.get("weather.credit"));

        add(titre, BorderLayout.NORTH);
        add(liste, BorderLayout.CENTER);
        add(credit, BorderLayout.SOUTH);

        afficherMessage(lang.get("weather.loading"));
    }

    // Appelé chaque seconde par AppController
    @Override
    public void onSecondChanged(LocalDateTime dateActuelle) {
        boolean nouveauJour = dernierEssai == null
                || !dateActuelle.toLocalDate().equals(dernierEssai.toLocalDate());
        boolean reessayer = !aDesDonnees && dernierEssai != null
                && Duration.between(dernierEssai, dateActuelle).toMinutes() >= MINUTES_ENTRE_ESSAIS;

        if (nouveauJour || reessayer) {
            dernierEssai = dateActuelle;
            rafraichir();
        }
    }

    // Recharger les prévisions (public : SettingsFrame l'appellera si la ville change)
    public void rafraichir() {
        new SwingWorker<List<WeatherService.Day>, Void>() {
            @Override
            protected List<WeatherService.Day> doInBackground() {
                // exécuté en arrière-plan : la fenêtre ne se fige pas
                return service.load(settings.getLatitude(), settings.getLongitude());
            }

            @Override
            protected void done() {
                // exécuté ensuite dans le thread de Swing : on peut modifier l'écran
                try {
                    afficher(get());
                } catch (Exception e) {
                    afficher(new ArrayList<>());
                }
            }
        }.execute();
    }

    // ---------- Affichage ----------

    private void afficher(List<WeatherService.Day> jours) {
        aDesDonnees = !jours.isEmpty();
        titre.setText(settings.getCity());

        if (jours.isEmpty()) {
            afficherMessage(lang.get("weather.unavailable"));
            return;
        }

        liste.removeAll();
        Locale locale = Locale.forLanguageTag(lang.getLanguage());
        for (int i = 0; i < jours.size(); i++) {
            liste.add(creerLigne(jours.get(i), locale, i == 0));
        }
        actualiser();
    }

    private void afficherMessage(String texte) {
        liste.removeAll();
        liste.add(creerLabel(texte, Color.GRAY, SwingConstants.CENTER));
        actualiser();
    }

    // Une ligne : jour | état du ciel | min / max
    private JPanel creerLigne(WeatherService.Day jour, Locale locale, boolean aujourdhui) {
        Color couleur = aujourdhui ? new Color(255, 200, 60) : Color.WHITE;

        String nomJour = jour.date().getDayOfWeek().getDisplayName(TextStyle.SHORT, locale);
        String ciel = lang.get(WeatherService.cleTexte(jour.code()));
        String temperatures = Math.round(jour.tempMin()) + "° / " + Math.round(jour.tempMax()) + "°";

        JPanel ligne = new JPanel(new GridLayout(1, 3, 8, 0));
        ligne.setOpaque(false);
        ligne.add(creerLabel(nomJour, couleur, SwingConstants.LEADING));
        ligne.add(creerLabel(ciel, couleur, SwingConstants.CENTER));
        ligne.add(creerLabel(temperatures, couleur, SwingConstants.TRAILING));
        return ligne;
    }

    private JLabel creerLabel(String texte, Color couleur, int alignement) {
        JLabel label = new JLabel(texte, alignement);
        label.setForeground(couleur);
        label.setFont(new Font("SansSerif", Font.PLAIN, 20));
        return label;
    }

    // Demander à Swing de refaire la mise en page
    private void actualiser() {
        applyComponentOrientation(getComponentOrientation());
        revalidate();
        repaint();
    }
}