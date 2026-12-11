package services;   // ce fichier est dans le dossier src/services

import model.Admin;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Properties;

// AuthService = "service d'authentification".
// Il crée le compte administrateur, puis vérifie l'identifiant et le mot de passe.
// Il ne connaît pas Swing : il ne dessine rien (comme SettingsManager).
public class AuthService {

    private static final String FICHIER_PAR_DEFAUT = "admin.properties";

    // public static final : une constante que les autres classes peuvent lire
    // (la fenêtre de création s'en sert pour vérifier la longueur).
    public static final int LONGUEUR_MIN_MOT_DE_PASSE = 4;

    private final String filePath;   // chemin du fichier où le compte est enregistré

    // Premier constructeur : sans paramètre, il utilise le nom de fichier par défaut.
    public AuthService() {
        this(FICHIER_PAR_DEFAUT);   // this(...) appelle l'autre constructeur ci-dessous
    }

    // Deuxième constructeur : on choisit le fichier.
    // Il ne crée plus aucun compte : c'est la personne qui le fera au premier lancement.
    public AuthService(String filePath) {
        this.filePath = filePath;
    }

    // Un compte existe-t-il déjà ? (le fichier est présent ET lisible)
    public boolean compteExiste() {
        return charger() != null;   // charger() renvoie null s'il n'y a pas de compte valide
    }

    // Crée le compte administrateur. Renvoie true si le compte est bien enregistré.
    public boolean creerCompte(String username, String password) {
        // Sécurité : on ne remplace jamais un compte qui existe déjà.
        if (compteExiste()) {
            return false;
        }
        // Refus d'un identifiant vide ou d'un mot de passe trop court.
        // isBlank() = vrai si le texte est vide ou ne contient que des espaces.
        if (username == null || username.isBlank()
                || password == null || password.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            return false;
        }
        // On enregistre l'EMPREINTE du mot de passe, jamais le mot de passe lui-même.
        return sauvegarder(new Admin(username.trim(), hasher(password)));
    }

    // Vérifie l'identifiant et le mot de passe. Renvoie true si tout est correct.
    public boolean login(String username, String password) {
        // || se lit "ou" : si l'une des deux conditions est vraie, on entre dans le if.
        if (username == null || password == null) {
            return false;
        }

        Admin admin = charger();
        if (admin == null) {      // aucun compte, ou fichier illisible
            return false;
        }

        // && se lit "et" : les deux conditions doivent être vraies.
        // On hache le mot de passe tapé, puis on compare son empreinte avec celle enregistrée.
        // equals(...) compare le CONTENU de deux textes (== ne le ferait pas).
        return admin.getUsername().equals(username)
                && admin.getPasswordHash().equals(hasher(password));
    }

    // Lire le compte dans le fichier ; renvoie null si impossible.
    private Admin charger() {
        Properties p = new Properties();   // un Properties = un dictionnaire clé=valeur

        // try (...) : ouvre le fichier et le referme tout seul à la fin, même en cas d'erreur.
        try (BufferedReader in = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            p.load(in);                    // lit toutes les lignes clé=valeur du fichier
        } catch (IOException e) {          // catch : ce qu'on fait si la lecture échoue
            return null;                   // fichier absent ou illisible : pas de compte
        }

        String username = p.getProperty("username");         // renvoie null si la clé n'existe pas
        String passwordHash = p.getProperty("passwordHash");
        if (username == null || passwordHash == null) {
            return null;
        }
        return new Admin(username, passwordHash);
    }

    // Écrire le compte dans le fichier. Renvoie true si l'écriture a réussi.
    private boolean sauvegarder(Admin admin) {
        Properties p = new Properties();
        p.setProperty("username", admin.getUsername());
        p.setProperty("passwordHash", admin.getPasswordHash());

        try (BufferedWriter out = Files.newBufferedWriter(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            p.store(out, "Compte administrateur");   // écrit les lignes clé=valeur
            return true;
        } catch (IOException e) {
            System.err.println("Sauvegarde du compte impossible : " + e.getMessage());
            return false;
        }
    }

    // Transforme un mot de passe en "empreinte" (hachage SHA-256).
    // Le même mot de passe donne toujours la même suite de 64 caractères,
    // mais on ne peut pas retrouver le mot de passe à partir de cette suite.
    private String hasher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");   // l'outil de hachage de Java

            // Un texte devient une suite d'octets (byte), puis digest(...) calcule l'empreinte.
            byte[] octets = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));

            // On écrit chaque octet en deux caractères hexadécimaux (0-9 et a-f).
            StringBuilder resultat = new StringBuilder();
            for (byte b : octets) {                        // "pour chaque octet b de la suite"
                resultat.append(String.format("%02x", b)); // %02x = hexadécimal sur 2 caractères
            }
            return resultat.toString();

        } catch (NoSuchAlgorithmException e) {
            // Ne devrait jamais arriver : SHA-256 existe dans tout Java.
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}