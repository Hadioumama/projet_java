import services.SoundPlayer;

public class TestSon {
    public static void main(String[] args) throws InterruptedException {
        SoundPlayer lecteur = new SoundPlayer();

        // 1. un fichier absent ne doit pas faire planter
        System.out.println("Fichier absent : " + lecteur.charger("src/resources/audio/inexistant.wav"));
        lecteur.jouer();   // ne fait rien

        // 2. le vrai fichier
        System.out.println("Chargé : " + lecteur.charger("src/resources/audio/adhan.wav"));
        lecteur.jouer();
        Thread.sleep(300);
        System.out.println("En cours : " + lecteur.estEnCours());

        Thread.sleep(1700);
        lecteur.arreter();
        System.out.println("En cours après arrêt : " + lecteur.estEnCours());

        // 3. rejouer depuis le début
        lecteur.jouer();
        Thread.sleep(120000);
        System.out.println("Fin du test");
    }
}