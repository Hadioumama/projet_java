package core;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Consumer;//une fonction qui reçoit une date enpramétres et exécute une action sans retourner un résultat

public class DayWatcher implements ClockListener {

    private final Consumer<LocalDate> action;
    private LocalDate dernierJour = null;
      public DayWatcher(Consumer<LocalDate> action) {
        this.action = action;
    }
    @Override
    //récupere la date
    //vérifier si le jour a changé 
    //mémoriser le nouveau jour
    //exécuter l'action 
    public void onSecondChanged(LocalDateTime date) {
        LocalDate jour = date.toLocalDate();
        if (!jour.equals(dernierJour)) {
            dernierJour = jour;
            action.accept(jour);//exécute cette action en lui donnant un nouveau jours
        }
    }
}

