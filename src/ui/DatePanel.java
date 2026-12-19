
package ui;

import core.ClockListener;
import model.Settings;
import services.LanguageManager;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.chrono.HijrahChronology;
import java.util.Locale;

public class DatePanel extends JPanel implements ClockListener {

    private final Settings settings;
    private final LanguageManager lang;

    private final JLabel villeLabel = new JLabel();
    private final JLabel dateLabel = new JLabel();
    private final JLabel dateHijriLabel = new JLabel();

    public DatePanel(Settings settings, LanguageManager lang) {
        this.settings = settings;
        this.lang = lang;

        setLayout(new BorderLayout(20, 0));
        setOpaque(false);

        villeLabel.setForeground(Color.WHITE);
        dateLabel.setForeground(Color.WHITE);
        dateHijriLabel.setForeground(Color.WHITE);

        villeLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        dateHijriLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));

        villeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateHijriLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(villeLabel, BorderLayout.WEST);
        add(dateLabel, BorderLayout.CENTER);
        add(dateHijriLabel, BorderLayout.EAST);

        rafraichir();
    }

    // Date grégorienne selon la langue
    public static String texteGregorien(LocalDate date, String langue) {
        Locale locale = Locale.forLanguageTag(langue);

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", locale);

        String resultat = date.format(format);

        // Première lettre en majuscule pour le français et l'anglais
        if (langue.equals("fr") || langue.equals("en")) {
            resultat = resultat.substring(0, 1).toUpperCase(locale)
                    + resultat.substring(1);
        }

        return resultat;
    }

    // Date hijri selon la langue
    public static String texteHijri(LocalDate date, String langue) {
        Locale locale = Locale.forLanguageTag(langue);

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
                        .withChronology(HijrahChronology.INSTANCE);

        String resultat = date.format(format);

        if (langue.equals("fr")) {
            resultat = resultat.toLowerCase(locale);
            resultat = resultat.substring(0, 1).toUpperCase(locale)
                    + resultat.substring(1);
        }

        return resultat;
    }

    public void rafraichir() {
        actualiser(LocalDateTime.now());
    }

    private void actualiser(LocalDateTime maintenant) {
        villeLabel.setText(settings.getCity());

        LocalDate date = maintenant.toLocalDate();

        dateLabel.setText(
                texteGregorien(date, lang.getLanguage()));

        dateHijriLabel.setText(
                texteHijri(date, lang.getLanguage()));
    }

    @Override
    public void onSecondChanged(LocalDateTime now) {
        actualiser(now);
    }
}
