package services;


import core.StateManager;
import model.Prayer;
import java.time.Duration;
import java.time.LocalDateTime;
public class SoundAlert {
    private static final long TOLERANCE_SECONDES = 5;//pour eviter de rater le déclenchement de adhan si le progr ne vérifie pas l'heure exactement à la seconde prévue.
    private final SoundPlayer lecteurAdhan = new SoundPlayer();
    private final SoundPlayer lecteurIqama = new SoundPlayer();
    public SoundAlert() {//constructeur qui charge les deux fichier audio
    lecteurAdhan.charger("src/resources/audio/adhan.wav");
    lecteurIqama.charger("src/resources/audio/iqama.wav");
}
    public static boolean adhanDoitJouer(StateManager.State etat, Prayer priere, LocalDateTime instant) {
        if (etat != StateManager.State.IQAMA || priere == null) {
            return false;
        }
        return dansLaTolerance(priere.getTime(), instant);
    }
       public static boolean iqamaDoitJouer(StateManager.State etat, LocalDateTime finIqama, LocalDateTime instant) {
        if (etat != StateManager.State.PRAYER || finIqama == null) {
            return false;
        }
        return dansLaTolerance(finIqama, instant);
    }
        private static boolean dansLaTolerance(LocalDateTime evenement, LocalDateTime instant) {
        long ecart = Duration.between(evenement, instant).getSeconds();
        return ecart >= 0 && ecart <= TOLERANCE_SECONDES;
    }
    public static boolean rappelDoitJouer(LocalDateTime debutRappel, LocalDateTime instant) {
    if (debutRappel == null) {
        return false;
    }
    return dansLaTolerance(debutRappel, instant);//methode 
}
  public void onStateChanged(StateManager.State etat, Prayer priere, LocalDateTime instant,  LocalDateTime finIqama) {
      // Vérifier si l'Adhan doit être joué
    if (SoundAlert.adhanDoitJouer(etat, priere, instant)) {
        lecteurAdhan.jouer();
    }
       // Vérifier si le son de l'Iqama doit être joué
    if (SoundAlert.iqamaDoitJouer(etat, finIqama, instant)) {
        lecteurIqama.jouer();
    }  
    }
}
