package ui;

import model.City;
import model.Settings;
import model.Slide;
import services.AnnouncementManager;
import services.CityManager;
import services.LanguageManager;
import services.SettingsManager;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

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
    private final JComboBox<City> cityBox;   // liste des villes connues

    // Onglet "Calcul"
    private final JSpinner fajrAngleSpinner;
    private final JSpinner ishaAngleSpinner;
    private final JComboBox<String> asrFactorBox;        // "1" (standard) ou "2" (hanafite)
    private final JSpinner reminderMinutesSpinner;       // rappel X minutes avant la prière
    private final JSpinner reminderSecondsSpinner;       // durée du rappel

    // Onglet "Prières" : une case par prière
    private final JSpinner[] adjustmentSpinners = new JSpinner[Settings.NB_PRIERES];
    private final JSpinner[] iqamaSpinners = new JSpinner[Settings.NB_PRIERES];

    // Onglet "Langue"
    private final JComboBox<String> languageBox;

    // Onglet "Apparence" : image de fond (le chemin est affiché mais pas modifiable à la main)
    private final JTextField backgroundField = new JTextField(30);
    private final JTextField logoField = new JTextField(30);   // chemin du logo

    // Onglet "Annonces" : une ligne = une annonce (ou une diapositive)
    private final JTextArea announcementsArea = new JTextArea(6, 40);
    private final JTextArea slidesArea = new JTextArea(6, 40);
    private final AnnouncementManager contenu = new AnnouncementManager();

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

        // Liste des villes (fichier cities.txt) : en choisir une remplit les champs ci-dessus
        List<City> villes = new CityManager().load();
        cityBox = new JComboBox<>(villes.toArray(new City[0]));
        // La liste affiche les noms dans la langue de l'interface (Fès, Fes, فاس)
        cityBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur,
                    int index, boolean selectionne, boolean focus) {
                super.getListCellRendererComponent(liste, valeur, index, selectionne, focus);
                if (valeur instanceof City) {
                    setText(((City) valeur).getName(lang.getLanguage()));
                }
                return this;
            }
        });
        cityBox.setSelectedIndex(-1);   // au départ, rien n'est choisi
        for (City ville : villes) {
            if (ville.getName().equalsIgnoreCase(settings.getCity())) {
                cityBox.setSelectedItem(ville);   // la ville actuelle est présélectionnée
            }
        }
        cityBox.addActionListener(e -> appliquerVille());   // ajouté APRÈS la présélection

        fajrAngleSpinner = creerSpinnerDecimal(settings.getFajrAngle(), 0, 30, 0.5);
        ishaAngleSpinner = creerSpinnerDecimal(settings.getIshaAngle(), 0, 30, 0.5);

        asrFactorBox = new JComboBox<>(new String[] {"1", "2"});
        asrFactorBox.setSelectedItem(settings.getAsrFactor() >= 1.5 ? "2" : "1");
        reminderMinutesSpinner = new JSpinner(
                new SpinnerNumberModel(settings.getReminderMinutes(), 0, 120, 1));
        reminderSecondsSpinner = new JSpinner(
                new SpinnerNumberModel(settings.getReminderSeconds(), 1, 60, 1));

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            adjustmentSpinners[i] = new JSpinner(
                    new SpinnerNumberModel(settings.getAdjustment(i), -60, 60, 1));
            iqamaSpinners[i] = new JSpinner(
                    new SpinnerNumberModel(settings.getIqama(i), 0, 60, 1));
        }

        languageBox = new JComboBox<>(LANGUES);
        languageBox.setSelectedItem(settings.getLanguage());

        backgroundField.setText(settings.getBackgroundPath());
        backgroundField.setEditable(false);
        logoField.setText(settings.getLogoPath());
        logoField.setEditable(false);

        // Annonces et diapositives actuelles, une par ligne
        announcementsArea.setText(String.join("\n", contenu.loadAnnouncements()));
        List<String> lignesSlides = new ArrayList<>();
        for (Slide slide : contenu.loadSlides()) {
            lignesSlides.add(slide.getContent());
        }
        slidesArea.setText(String.join("\n", lignesSlides));

        // 2. Assembler les onglets
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab(lang.get("settings.tab.mosque"), creerOngletMosquee());
        onglets.addTab(lang.get("settings.tab.calculation"), creerOngletCalcul());
        onglets.addTab(lang.get("settings.tab.prayers"), creerOngletPrieres());
        onglets.addTab(lang.get("settings.tab.language"), creerOngletLangue());
        onglets.addTab(lang.get("settings.tab.appearance"), creerOngletApparence());
        onglets.addTab(lang.get("settings.tab.announcements"), creerOngletAnnonces());
        onglets.addTab(lang.get("settings.tab.file"), creerOngletFichier());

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

    // ---------- Les cinq onglets ----------

    private JPanel creerOngletMosquee() {
        JPanel grille = creerGrille(2);
        ajouterLigne(grille, "settings.chooseCity", cityBox);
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
        ajouterLigne(grille, "settings.asrFactor", asrFactorBox);
        ajouterLigne(grille, "settings.reminderMinutes", reminderMinutesSpinner);
        ajouterLigne(grille, "settings.reminderSeconds", reminderSecondsSpinner);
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

    // Ouvre la fenêtre "Ouvrir" pour choisir le logo
    private void choisirLogo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            logoField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // Quand on choisit une ville dans la liste : on remplit son nom, sa position et son fuseau
    private void appliquerVille() {
        City ville = (City) cityBox.getSelectedItem();
        if (ville == null) {
            return;
        }
        cityField.setText(ville.getName());
        latitudeSpinner.setValue(ville.getLatitude());
        longitudeSpinner.setValue(ville.getLongitude());
        timeZoneField.setText(ville.getTimeZone());
    }

    // Onglet "Apparence" : choisir ou retirer l'image de fond
    private JPanel creerOngletApparence() {
        JPanel grille = new JPanel(new GridLayout(0, 1, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton boutonChoisir = new JButton(lang.get("settings.background.choose"));
        boutonChoisir.addActionListener(e -> choisirFond());

        JButton boutonRetirer = new JButton(lang.get("settings.background.remove"));
        boutonRetirer.addActionListener(e -> backgroundField.setText(""));   // vide = fond noir

        grille.add(new JLabel(lang.get("settings.background.label")));
        grille.add(backgroundField);
        grille.add(boutonChoisir);
        grille.add(boutonRetirer);

        // Le logo de la mosquée (affiché en haut ; un double-clic dessus affiche l'écran noir)
        JButton boutonLogo = new JButton(lang.get("settings.logo.choose"));
        boutonLogo.addActionListener(e -> choisirLogo());

        JButton boutonRetirerLogo = new JButton(lang.get("settings.logo.remove"));
        boutonRetirerLogo.addActionListener(e -> logoField.setText(""));   // vide = pas de logo

        grille.add(new JLabel(lang.get("settings.logo.label")));
        grille.add(logoField);
        grille.add(boutonLogo);
        grille.add(boutonRetirerLogo);
        return envelopper(grille);
    }

    // Ouvre la fenêtre "Ouvrir" pour choisir l'image de fond
    private void choisirFond() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            backgroundField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // Onglet "Annonces" : le texte défilant (en haut) et les diapositives (en bas)
    private JPanel creerOngletAnnonces() {
        JPanel panneau = new JPanel(new GridLayout(2, 1, 10, 10));
        panneau.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panneau.add(creerZoneTexte("settings.ticker.label", announcementsArea, null));

        JButton boutonImage = new JButton(lang.get("settings.slides.addImage"));
        boutonImage.addActionListener(e -> ajouterImage());
        panneau.add(creerZoneTexte("settings.slides.label", slidesArea, boutonImage));

        return panneau;
    }

    // Un titre, une zone de texte avec défilement, et éventuellement un bouton en bas
    private JPanel creerZoneTexte(String cleTitre, JTextArea zone, JButton bouton) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.add(new JLabel(lang.get(cleTitre)), BorderLayout.NORTH);
        p.add(new JScrollPane(zone), BorderLayout.CENTER);
        if (bouton != null) {
            p.add(bouton, BorderLayout.SOUTH);
        }
        return p;
    }

    // Choisir une image et ajouter son chemin comme nouvelle ligne du diaporama
    private void ajouterImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String chemin = chooser.getSelectedFile().getAbsolutePath();
        String actuel = slidesArea.getText();
        if (!actuel.isEmpty() && !actuel.endsWith("\n")) {
            actuel = actuel + "\n";   // on commence sur une nouvelle ligne
        }
        slidesArea.setText(actuel + chemin);
    }

    // Onglet "Fichier" : exporter et importer les paramètres
    private JPanel creerOngletFichier() {
        JPanel grille = new JPanel(new GridLayout(0, 1, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton boutonExport = new JButton(lang.get("settings.export"));
        boutonExport.addActionListener(e -> exporter());

        JButton boutonImport = new JButton(lang.get("settings.import"));
        boutonImport.addActionListener(e -> importer());

        grille.add(boutonExport);
        grille.add(boutonImport);
        return envelopper(grille);
    }

    // ---------- Enregistrement, export, import ----------

    private void enregistrer() {
        // Copier les champs dans les vrais paramètres ; on s'arrête si une valeur est invalide
        if (!lireChamps(settings)) {
            return;
        }

        // Écrire dans settings.properties
        boolean ok = new SettingsManager().save(settings);

        // Puis les annonces et le diaporama
        ok = enregistrerContenu() && ok;

        JOptionPane.showMessageDialog(this,
                lang.get(ok ? "settings.saved" : "settings.error.save"),
                lang.get("settings.title"),
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        dispose();
    }

    // Écrit les annonces et les diapositives dans leurs fichiers
    private boolean enregistrerContenu() {
        List<String> annonces = lignesNonVides(announcementsArea.getText());

        List<Slide> slides = new ArrayList<>();
        for (String ligne : lignesNonVides(slidesArea.getText())) {
            slides.add(new Slide(ligne));
        }

        boolean ok1 = contenu.saveAnnouncements(annonces);
        boolean ok2 = contenu.saveSlides(slides);
        return ok1 && ok2;
    }

    // Coupe un texte en lignes et ignore les lignes vides
    private List<String> lignesNonVides(String texte) {
        List<String> lignes = new ArrayList<>();
        for (String ligne : texte.split("\\R")) {   // \R = n'importe quel saut de ligne
            if (!ligne.trim().isEmpty()) {
                lignes.add(ligne.trim());
            }
        }
        return lignes;
    }

    // Exporter : écrire les valeurs du formulaire dans un fichier choisi par l'utilisateur
    private void exporter() {
        JFileChooser chooser = new JFileChooser();   // fenêtre standard "Enregistrer sous"
        chooser.setSelectedFile(new File("settings-export.properties"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;   // l'utilisateur a annulé
        }

        // On exporte une COPIE : les vrais paramètres et settings.properties ne bougent pas.
        Settings copie = new Settings();
        if (!lireChamps(copie)) {
            return;
        }

        // Le même SettingsManager que d'habitude, mais avec un autre fichier
        boolean ok = new SettingsManager(chooser.getSelectedFile().getPath()).save(copie);
        JOptionPane.showMessageDialog(this,
                lang.get(ok ? "settings.export.done" : "settings.error.save"),
                lang.get("settings.title"),
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    // Importer : lire un fichier et remplir le formulaire (il reste à cliquer sur Enregistrer)
    private void importer() {
        JFileChooser chooser = new JFileChooser();   // fenêtre standard "Ouvrir"
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fichier = chooser.getSelectedFile();
        if (!fichier.isFile()) {   // le fichier n'existe pas
            JOptionPane.showMessageDialog(this,
                    lang.get("settings.import.error"),
                    lang.get("settings.title"),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Settings importes = new SettingsManager(fichier.getPath()).load();
        remplirChamps(importes);
        JOptionPane.showMessageDialog(this,
                lang.get("settings.import.done"),
                lang.get("settings.title"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Copie les valeurs du formulaire dans l'objet donné.
    // Renvoie false (et affiche un message) si le fuseau horaire est invalide.
    private boolean lireChamps(Settings cible) {
        String fuseau = timeZoneField.getText().trim();
        try {
            ZoneId.of(fuseau);
        } catch (DateTimeException e) {
            JOptionPane.showMessageDialog(this,
                    lang.get("settings.error.timezone"),
                    lang.get("settings.title"),
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        cible.setMosqueName(mosqueField.getText().trim());
        cible.setCity(cityField.getText().trim());
        cible.setLatitude(lireDecimal(latitudeSpinner));
        cible.setLongitude(lireDecimal(longitudeSpinner));
        cible.setTimeZone(fuseau);
        cible.setFajrAngle(lireDecimal(fajrAngleSpinner));
        cible.setIshaAngle(lireDecimal(ishaAngleSpinner));
        cible.setAsrFactor("2".equals(asrFactorBox.getSelectedItem()) ? 2.0 : 1.0);
        cible.setReminderMinutes(lireEntier(reminderMinutesSpinner));
        cible.setReminderSeconds(lireEntier(reminderSecondsSpinner));
        cible.setLanguage((String) languageBox.getSelectedItem());
        cible.setBackgroundPath(backgroundField.getText().trim());
        cible.setLogoPath(logoField.getText().trim());

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            cible.setAdjustment(i, lireEntier(adjustmentSpinners[i]));
            cible.setIqama(i, lireEntier(iqamaSpinners[i]));
        }
        return true;
    }

    // L'inverse : affiche dans le formulaire les valeurs d'un objet Settings
    private void remplirChamps(Settings s) {
        mosqueField.setText(s.getMosqueName());
        cityField.setText(s.getCity());
        latitudeSpinner.setValue(s.getLatitude());
        longitudeSpinner.setValue(s.getLongitude());
        timeZoneField.setText(s.getTimeZone());
        fajrAngleSpinner.setValue(s.getFajrAngle());
        ishaAngleSpinner.setValue(s.getIshaAngle());
        asrFactorBox.setSelectedItem(s.getAsrFactor() >= 1.5 ? "2" : "1");
        reminderMinutesSpinner.setValue(s.getReminderMinutes());
        reminderSecondsSpinner.setValue(s.getReminderSeconds());
        languageBox.setSelectedItem(s.getLanguage());
        backgroundField.setText(s.getBackgroundPath());
        logoField.setText(s.getLogoPath());

        for (int i = 0; i < Settings.NB_PRIERES; i++) {
            adjustmentSpinners[i].setValue(s.getAdjustment(i));
            iqamaSpinners[i].setValue(s.getIqama(i));
        }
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