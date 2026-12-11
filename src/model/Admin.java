package model;

//objet admin est un compte administrateur
// c'est un modele donc il range les donnes aucun calcul effectuer
public class Admin {

    //final valeur donnee une seule fois dans constructeur puis il ne change plus
    private final String username;
    private final String passwordHash;
    //constructeur
    public Admin(String username, String passwordHash){

        this.username = username;
        this.passwordHash = passwordHash;
    }


    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}