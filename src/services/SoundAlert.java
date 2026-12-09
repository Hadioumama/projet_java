package services;


import core.StateManager;
import model.Prayer;
import java.time.Duration;
import java.time.LocalDateTime;
public class SoundAlert {
        private static final long TOLERANCE_SECONDES = 5;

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

}
