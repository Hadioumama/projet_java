package services;
import model.Prayer;
import java.time.LocalDateTime;
import java.util.List;
public class ReminderRules {
    private static boolean aAdhan(Prayer.Type type){
        return type == Prayer.Type.FAJR || type == Prayer.Type.DOHR
            || type == Prayer.Type.ASR || type == Prayer.Type.MGRB
            || type == Prayer.Type.ISHA;
    }
    public static Prayer prochainePriereAvecAdhan(List<Prayer> prieres, LocalDateTime instant){
       for (Prayer p : prieres) {
            if (aAdhan(p.getType()) && p.getTime().isAfter(instant)) {
                return p;
            }
        }
        return null;
    }
    public static LocalDateTime debutRappel(Prayer priere, int minutesAvant){
        if(priere == null || minutesAvant <= 0)
        {
            return null;
        }
        return priere.getTime().minusMinutes(minutesAvant);//pour soustraire un nombre de minutes a une date ou une heure
    }
    public static boolean rappelActif(List<Prayer> prieres, LocalDateTime instant,int minutesAvant, int dureeSecondes){
         Prayer suivante = prochainePriereAvecAdhan(prieres, instant);
        LocalDateTime debut = debutRappel(suivante, minutesAvant);
        if (debut == null) {
            return false;
        }
        LocalDateTime fin = debut.plusSeconds(dureeSecondes);
        if (fin.isAfter(suivante.getTime())) {
            fin = suivante.getTime();
        }
        return !instant.isBefore(debut) && instant.isBefore(fin);
    }
}
