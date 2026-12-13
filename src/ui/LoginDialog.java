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

// Petite fenêtre de connexion.
// JDialog = une fenêtre secondaire. Avec "true" plus bas, elle est "modale" :
// tant qu'elle est ouverte, on ne peut pas toucher à la fenêtre principale.
public class LoginDialog extends JDialog {

    private final AuthService auth;       // le service qui vérifie l'identifiant et le mot de passe
    private final LanguageManager lang;   // pour afficher les textes dans la bonne langue

    private final JTextField userField = new JTextField(15);             // zone de saisie de l'identifiant
    private final JPasswordField passwordField = new JPasswordField(15); // zone de saisie cachée (points)
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER); // message d'erreur

    private boolean reussi = false;   // devient true si la connexion a réussi

    public LoginDialog(JFrame owner, AuthService auth, LanguageManager lang) {
        // super(...) appelle le constructeur de JDialog :
        // la fenêtre propriétaire, le titre, et true = modale.
        super(owner, lang.get("login.title"), true);
        this.auth = auth;
        this.lang = lang;

        errorLabel.setForeground(Color.RED);

        // Grille de 2 colonnes : un texte à gauche, un champ à droite.
        // 0 ligne = "autant de lignes que nécessaire" ; 10, 10 = espaces entre les cases.
        JPanel grille = new JPanel(new GridLayout(0, 2, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));  // marges
        grille.add(new JLabel(lang.get("login.username")));
        grille.add(userField);
        grille.add(new JLabel(lang.get("login.password")));
        grille.add(passwordField);

        // Les boutons. e -> ... est une "lambda" : le code exécuté quand on clique.
        JButton boutonOk = new JButton(lang.get("login.ok"));
        boutonOk.addActionListener(e -> valider());

        JButton boutonCancel = new JButton(lang.get("login.cancel"));
        boutonCancel.addActionListener(e -> setVisible(false));   // on referme sans connexion

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boutons.add(boutonCancel);
        boutons.add(boutonOk);

        // Le bas de la fenêtre : le message d'erreur au-dessus, les boutons dessous.
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(errorLabel, BorderLayout.NORTH);
        bas.add(boutons, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(grille, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        // La touche Entrée déclenche le bouton "Connexion".
        getRootPane().setDefaultButton(boutonOk);

        if (lang.isRightToLeft()) {
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        setResizable(false);
        pack();                         // ajuste la taille de la fenêtre à son contenu
        setLocationRelativeTo(owner);   // centrée par rapport à la fenêtre principale
    }

    // Méthode appelée par MainFrame : affiche la fenêtre et renvoie true si la connexion a réussi.
    public boolean demanderConnexion() {
        userField.setText("");      // on vide les champs à chaque ouverture
        passwordField.setText("");
        errorLabel.setText(" ");
        reussi = false;

        setVisible(true);   // la fenêtre est modale : cette ligne ATTEND que la fenêtre se ferme
        return reussi;      // true seulement si valider() a réussi
    }

    // Appelée quand on clique sur "Connexion" (ou qu'on appuie sur Entrée).
    private void valider() {
        String utilisateur = userField.getText().trim();   // trim() retire les espaces autour

        // getPassword() renvoie un tableau de caractères (char[]) et non un texte,
        // pour pouvoir l'effacer de la mémoire juste après.
        char[] motDePasse = passwordField.getPassword();
        boolean ok = auth.login(utilisateur, new String(motDePasse));
        Arrays.fill(motDePasse, '0');   // on remplace chaque caractère par '0'

        if (ok) {
            reussi = true;
            setVisible(false);   // on ferme la fenêtre : demanderConnexion() va renvoyer true
        } else {
            errorLabel.setText(lang.get("login.error"));
            passwordField.setText("");   // on vide le mot de passe pour réessayer
        }
    }
}