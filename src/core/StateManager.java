package core;
import model.Prayer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class StateManager {
    public enum State  {NORMAL, IQAMA, PRAYER};
    public interface StateListener{
        void onStateChanged(StateManager.State newState);//méthode appelé  losqu'un changement d'état se produit

    }
private EnumMap<Prayer.Type, Integer> delaisIqama;//délais iqama associe a chaque priere
private static final int DUREE_PRIERE = 10;//duré de la priere 10 min par défaut
private State etatActuel = State.NORMAL;//mémorise l'état actuel de l'application
private List<StateListener> listeners = new ArrayList<>(); //les  objets qui vont etre informé lorsque état  change  
private List<Prayer> prieres = new ArrayList<>();
//enregistrer la liste des prières calculées pour que StateManager puisse les utiliser pour déterminer l'état de l'application.
public void setPrieres(List<Prayer> prieres) {
    this.prieres = new ArrayList<>(prieres);
}//enregistrer la liste des prières calculées pour que StateManager puisse les utiliser pour déterminer l'état de l'application.
public void setDelaiIqama(Prayer.Type type, int delai){
       delaisIqama.put(type, delai);//utilise put pour associer le délai a la priere

}
// inscrire un écouteur qui sera informé lorsque l'état de l'application change 
public void addStateListener(StateListener listener){
     listeners.add(listener);
}
public void onSecondChanged(LocalDateTime date ){

}
}
