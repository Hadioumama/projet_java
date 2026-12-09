package services;
//les import transformant un fichier audio stocké sur disque a un son réellement diffuser par haut parleur 
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class SoundPlayer{
 private Clip clip = null;//Clip:permet de charger et controler la lecture audio
  //charger un fichier audio en mémoire et préparer le lecteur audio (Clip) pour qu'il puisse etre utilisé apres
  //méthode prépare simplement le lecteur
 public boolean charger(String chemin) {
        liberer();//liberer ancien lecteur audio avant de charger le nouveau
        //ouvrir un fichier audio
        try (AudioInputStream flux = AudioSystem.getAudioInputStream(new File(chemin))) {//créer un objet de fichier audio indiqué par le chemin reçu
            Clip nouveau = AudioSystem.getClip();//xréer un nv lecteur de tyep Clip
            nouveau.open(flux);//charger les données dans le lecteur 
            clip = nouveau;
            return true;//pour indiquer que le chargement réussi
        } catch (IOException | UnsupportedAudioFileException//pour gérer les erreur avec catch
                 | LineUnavailableException | IllegalArgumentException e) {
            System.err.println("Son impossible à charger : " + chemin + " (" + e + ")");
            return false;
        }
    }
        public void jouer() {
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);//pour revenir au début du fichier audio
        clip.start();
    }
      public void arreter() {
        if (clip != null) {
            clip.stop();
        }
    }
    public boolean estEnCours() {
        return clip != null && clip.isRunning();
    }
      private void liberer() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}












