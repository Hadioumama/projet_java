package core;

//bibliothéque de date et heure
import  java.time.LocalDateTime;

/*Interface qui va etre défini dans 
les panneau qui utilise heure chaque seconde */

public interface ClockListener{
    void onSecondChanged(LocalDateTime dateActuelle);
}