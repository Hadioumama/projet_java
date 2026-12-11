package ui;   // ce fichier est dans le dossier src/ui

import services.AuthService;
import services.LanguageManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Arrays;

// Fenêtre affichée UNE SEULE FOIS : au premier appui sur S, quand aucun compte n'existe.
// Elle ressemble à LoginDialog, avec un champ de plus : la confirmation du mot de passe.
public class CreateAccountDialog extends JDialog {

    private final AuthService auth;
    private final LanguageManager lang;

    private final JTextField userField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JPasswordField confirmField = new JPasswordField(15);   // 2e saisie du mot de passe
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);

    private boolean reussi = false;   // devient true quand le compte est bien créé

    public CreateAccountDialog(JFrame owner, AuthService auth, LanguageManager lang) {
        super(owner, lang.get("account.title"), true);   // true = fenêtre modale
        this.auth = auth;
        this.lang = lang;

        errorLabel.setForeground(Color.RED);

        // Grille de 2 colonnes : un texte à gauche, un champ à droite.
        JPanel grille = new JPanel(new GridLayout(0, 2, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        grille.add(new JLabel(lang.get("account.username")));
        grille.add(userField);
        grille.add(new JLabel(lang.get("account.password")));
        grille.add(passwordField);
        grille.add(new JLabel(lang.get("account.confirm")));
        grille.add(confirmField);

        JButton boutonOk = new JButton(lang.get("account.ok"));
        boutonOk.addActionListener(e -> valider());

        JButton boutonCancel = new JButton(lang.get("account.cancel"));
        boutonCancel.addActionListener(e -> setVisible(false));   // on referme sans créer de compte

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boutons.add(boutonCancel);
        boutons.add(boutonOk);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(errorLabel, BorderLayout.NORTH);
        bas.add(boutons, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(grille, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(boutonOk);   // la touche Entrée valide

        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    // Affiche la fenêtre ; renvoie true si le compte a été créé.
    public boolean demanderCreation() {
        userField.setText("");
        passwordField.setText("");
        confirmField.setText("");
        errorLabel.setText(" ");
        reussi = false;

        setVisible(true);   // modale : cette ligne ATTEND que la fenêtre se ferme
        return reussi;
    }

    // Appelée au clic sur "Créer le compte" (ou sur Entrée).
    private void valider() {
        String utilisateur = userField.getText().trim();
        char[] motDePasse = passwordField.getPassword();
        char[] confirmation = confirmField.getPassword();

        // On cherche la PREMIÈRE erreur. Si erreur reste null, tout est correct.
        // Les chiffres de vérification sont donnés dans l'ordre : champs vides, trop court, différents.
        String erreur = null;
        if (utilisateur.isEmpty() || motDePasse.length == 0) {
            erreur = "account.error.empty";
        } else if (motDePasse.length < AuthService.LONGUEUR_MIN_MOT_DE_PASSE) {
            erreur = "account.error.short";
        } else if (!Arrays.equals(motDePasse, confirmation)) {   // compare deux tableaux de caractères
            erreur = "account.error.mismatch";
        } else if (!auth.creerCompte(utilisateur, new String(motDePasse))) {
            erreur = "account.error.save";
        }

        // On efface les mots de passe de la mémoire.
        Arrays.fill(motDePasse, '0');
        Arrays.fill(confirmation, '0');

        if (erreur == null) {
            reussi = true;
            setVisible(false);   // demanderCreation() va renvoyer true
        } else {
            errorLabel.setText(lang.get(erreur));
            passwordField.setText("");
            confirmField.setText("");
        }
    }
}