package ui;

import model.Settings;
import services.LanguageManager;
import services.SettingsManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.DateTimeException;
import java.time.ZoneId;

// Fenêtre des paramètres : on modifie l'objet Settings puis on l'enregistre dans le fichier
public class SettingsFrame extends JDialog {

    // Clés de langue pour le nom des six prières (même ordre que Settings)
    private static final String[] CLES_PRIERES = {
        "prayer.fajr", "prayer.shrq", "prayer.dohr",
        "prayer.asr", "prayer.mgrb", "prayer.isha"
    };

    // Langues proposées (il faut un fichier .properties par langue)
    private static final String[] LANGUES = {"fr", "en", "ar"};

    private final Settings settings;
    private final LanguageManager lang;

    // Onglet "Mosquée"
    private final JTextField mosqueField;
    private final JTextField cityField;
    private final JSpinner latitudeSpinner;
    private final JSpinner longitudeSpinner;
    private final JTextField timeZoneField;

    // Onglet "Calcul"
    private final JSpinner fajrAngleSpinner;
    private final JSpinner ishaAngleSpinner;

    // Onglet "Prières" : une case par prière
    private final JSpinner[] adjustmentSpinners = new JSpinner[Settings.NB_PRIERES];
    private final JSpinner[] iqamaSpinners = new JSpinner[Settings.NB_PRIERES];

    // Onglet "Langue"
    private final JComboBox<String> languageBox;

    public SettingsFrame(JFrame owner, Settings settings, LanguageManager lang) {
        super(owner, lang.get("settings.title"), true);   // true : fenêtre bloquante
        this.settings = settings;
        this.lang = lang;

        // 1. Créer les champs, remplis avec les valeurs actuelles
        mosqueField = new JTextField(settings.getMosqueName());
        cityField = new JTextField(settings.getCity());
        latitudeSpinner = creerSpinnerDecimal(settings.getLatitude(), -90, 90, 0.01);
        longitudeSpinner = creerSpinnerDecimal(settings.getLongitude(), -180, 180, 0.01);
        timeZoneField = new JTextField(settings.getTimeZone());

        fajrAngleSpinner = creerSpinnerDecimal(settings.getFajrAngle(), 0, 30, 0.5);
        ishaAngleSpinner = creerSpinnerDecimal(settings.getIshaAngle(), 0, 30, 0.5);

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            adjustmentSpinners[i] = new JSpinner(
                    new SpinnerNumberModel(settings.getAdjustment(i), -60, 60, 1));
            iqamaSpinners[i] = new JSpinner(
                    new SpinnerNumberModel(settings.getIqama(i), 0, 60, 1));
        }

        languageBox = new JComboBox<>(LANGUES);
        languageBox.setSelectedItem(settings.getLanguage());

        // 2. Assembler les onglets
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab(lang.get("settings.tab.mosque"), creerOngletMosquee());
        onglets.addTab(lang.get("settings.tab.calculation"), creerOngletCalcul());
        onglets.addTab(lang.get("settings.tab.prayers"), creerOngletPrieres());
        onglets.addTab(lang.get("settings.tab.language"), creerOngletLangue());

        // 3. Boutons Enregistrer / Annuler
        JButton boutonSave = new JButton(lang.get("settings.save"));
        boutonSave.addActionListener(e -> enregistrer());

        JButton boutonCancel = new JButton(lang.get("settings.cancel"));
        boutonCancel.addActionListener(e -> dispose());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(boutonCancel);
        boutons.add(boutonSave);

        setLayout(new BorderLayout());
        add(onglets, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        pack();
        setLocationRelativeTo(owner);
    }

    // ---------- Les quatre onglets ----------

    private JPanel creerOngletMosquee() {
        JPanel grille = creerGrille(2);
        ajouterLigne(grille, "settings.mosqueName", mosqueField);
        ajouterLigne(grille, "settings.city", cityField);
        ajouterLigne(grille, "settings.latitude", latitudeSpinner);
        ajouterLigne(grille, "settings.longitude", longitudeSpinner);
        ajouterLigne(grille, "settings.timeZone", timeZoneField);
        return envelopper(grille);
    }

    private JPanel creerOngletCalcul() {
        JPanel grille = creerGrille(2);
        ajouterLigne(grille, "settings.fajrAngle", fajrAngleSpinner);
        ajouterLigne(grille, "settings.ishaAngle", ishaAngleSpinner);
        return envelopper(grille);
    }

    private JPanel creerOngletPrieres() {
        JPanel grille = creerGrille(3);

        // Ligne d'en-tête
        grille.add(new JLabel(""));
        grille.add(new JLabel(lang.get("settings.adjustment")));
        grille.add(new JLabel(lang.get("settings.iqama")));

        // Une ligne par prière
        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            grille.add(new JLabel(lang.get(CLES_PRIERES[i])));
            grille.add(adjustmentSpinners[i]);
            grille.add(iqamaSpinners[i]);
        }
        return envelopper(grille);
    }

    private JPanel creerOngletLangue() {
        JPanel grille = creerGrille(2);
        ajouterLigne(grille, "settings.language", languageBox);
        return envelopper(grille);
    }

    // ---------- Enregistrement ----------

    private void enregistrer() {
        // Vérifier le fuseau horaire avant de toucher aux paramètres
        String fuseau = timeZoneField.getText().trim();
        try {
            ZoneId.of(fuseau);
        } catch (DateTimeException e) {
            JOptionPane.showMessageDialog(this,
                    lang.get("settings.error.timezone"),
                    lang.get("settings.title"),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Copier les valeurs des champs dans l'objet Settings
        settings.setMosqueName(mosqueField.getText().trim());
        settings.setCity(cityField.getText().trim());
        settings.setLatitude(lireDecimal(latitudeSpinner));
        settings.setLongitude(lireDecimal(longitudeSpinner));
        settings.setTimeZone(fuseau);
        settings.setFajrAngle(lireDecimal(fajrAngleSpinner));
        settings.setIshaAngle(lireDecimal(ishaAngleSpinner));
        settings.setLanguage((String) languageBox.getSelectedItem());

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            settings.setAdjustment(i, lireEntier(adjustmentSpinners[i]));
            settings.setIqama(i, lireEntier(iqamaSpinners[i]));
        }

        // Écrire dans settings.properties
        boolean ok = new SettingsManager().save(settings);

        JOptionPane.showMessageDialog(this,
                lang.get(ok ? "settings.saved" : "settings.error.save"),
                lang.get("settings.title"),
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        dispose();
    }

    // ---------- Petites méthodes d'aide ----------

    // Spinner pour un nombre décimal, affiché avec 2 chiffres après la virgule
    private JSpinner creerSpinnerDecimal(double valeur, double min, double max, double pas) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(valeur, min, max, pas));
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "0.00"));
        return spinner;
    }

    private double lireDecimal(JSpinner spinner) {
        return ((Number) spinner.getValue()).doubleValue();
    }

    private int lireEntier(JSpinner spinner) {
        return ((Number) spinner.getValue()).intValue();
    }

    // Grille avec un nombre de colonnes fixé et un nombre de lignes libre
    private JPanel creerGrille(int colonnes) {
        JPanel grille = new JPanel(new GridLayout(0, colonnes, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        return grille;
    }

    // Ajoute une ligne : un texte (lu dans le fichier de langue) puis le champ
    private void ajouterLigne(JPanel grille, String cleTexte, JComponent champ) {
        grille.add(new JLabel(lang.get(cleTexte)));
        grille.add(champ);
    }

    // Place la grille en haut pour que les lignes ne s'étirent pas
    private JPanel envelopper(JPanel grille) {
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.add(grille, BorderLayout.NORTH);
        return conteneur;
    }
}
