package core;
import model.Prayer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class StateManager implements ClockListener {
public enum State {NORMAL, IQAMA, PRAYER};
private EnumMap<Prayer.Type, Integer> delaisIqama= new EnumMap<>(Prayer.Type.class);//délais iqama associe a chaque priere
private int dureePriere = 10;//duré de la priere 10 min par défaut
private State etatActuel = State.NORMAL;//mémorise l'état actuel de l'application
private List<StateListener> listeners = new CopyOnWriteArrayList<>(); //les  objets qui vont etre informé lorsque état  change  
private List<Prayer> prieres = new ArrayList<>();
private Prayer priereConcernee=null;
private LocalDateTime instantCourant;

public LocalDateTime getInstantCourant() {//détecter le moment de changement d'état
    return instantCourant;
}


public interface StateListener {
    void onStateChanged(StateManager.State newState, Prayer prayer);
}


//enregistrer la liste des prières calculées pour que StateManager puisse les utiliser pour déterminer l'état de l'application.
public void setPrieres(List<Prayer> prieres) {
    this.prieres = new ArrayList<>(prieres);
}//enregistrer la liste des prières calculées pour que StateManager puisse les utiliser pour déterminer l'état de l'application.
public void setDelaiIqama(Prayer.Type type, int delai){
       delaisIqama.put(type, delai);//utilise put pour associer le délai a la priere

}
// inscrire un écouteur qui sera informé lorsque l'état de l'application change 
public void addStateListener(StateListener listener) {
    if (listener == null || listeners.contains(listener)) {
        return;
    }
    listeners.add(listener);
}
//pour distinguer les5 prieres qui déclenchent adhan(vraie pour FAJR, DOHR, ASSR, MGRB et ISHA)
private boolean aAdhan(Prayer.Type type) {
    return type == Prayer.Type.FAJR
        || type == Prayer.Type.DOHR
        || type == Prayer.Type.ASR
        || type == Prayer.Type.MGRB
        || type == Prayer.Type.ISHA;
}
//trouver la derniere  priere ayant un adhan dont l'heure est deja arrivé ou passé par rapport a un instant donné 
private Prayer dernierePriereAvecAdhan(LocalDateTime instant){
   Prayer derniere=null;
   for (Prayer prayer:prieres){
    if (aAdhan(prayer.getType()) &&
    !prayer.getTime().isAfter(instant)){
        derniere=prayer;
    }
   }
    return derniere;
}
public void setDureePriere(int minutes) {
    this.dureePriere = minutes;
}
//determine automatiquement l'état de l'application en fonction de l'heure actuelle et des horaires de priere
private State calculerEtat(LocalDateTime instant){
//cherche dernier priere qui posséde adhan
  Prayer  derniere=dernierePriereAvecAdhan(instant);
//vérifier si aucune priere n'a été trouver 
if (derniere==null){
    priereConcernee=null;
    return State.NORMAL;
}
//calculer la fin de l'iqama=d'attent configuré + heure de adhan
  LocalDateTime iqamaFin = finIqama(derniere);
LocalDateTime priereFin= iqamaFin.plusMinutes(dureePriere );
    //determiner si on est a l'iqama ou Prayer
  if (instant.isBefore(iqamaFin)) {
        priereConcernee = derniere;
        return State.IQAMA;
    }
  
  if (instant.isBefore(priereFin)){
    priereConcernee=derniere;
    return State.PRAYER;
  }
     priereConcernee=null;
    return State.NORMAL;
}
//informé tout les écouteur inscrit lorsqu'un changement d'état doit être signalé.
private  void notifier(){
     for (StateListener listener : listeners) {
        listener.onStateChanged(etatActuel, priereConcernee);
    }
}
@Override

public void onSecondChanged(LocalDateTime date) {
    instantCourant = date;
    // Mémoriser l'ancienne prière
    Prayer anciennePriere = priereConcernee;
    // Calculer le nouvel état
    State nouvelEtat = calculerEtat(date);
    //Vérifier si l'état ou la prière a changé
if (nouvelEtat != etatActuel || !memePriere(priereConcernee, anciennePriere)) {        // Mettre à jour l'état actuel
        etatActuel = nouvelEtat;
        // Prévenir les écouteurs
        notifier();
    }
 }
 public LocalDateTime getFinIqama(){
    if(priereConcernee==null){
        return null;
    }
      return finIqama(priereConcernee);
 }
 private LocalDateTime finIqama(Prayer prayer) {
    int delai = delaisIqama.getOrDefault(prayer.getType(), 0);

    return prayer.getTime().plusMinutes(delai);
}
//deux prières de même type et même heure sont considérées comme identiques, donc aucun faux signal pour ne pas avoir déclencher l'adhan deux fois, ni changer d'écran deux fois,
private boolean memePriere(Prayer a, Prayer b) {
    if (a == null || b == null) {
        return a == b;
    }
    return a.getType() == b.getType() && a.getTime().equals(b.getTime());
}
public interface ReminderListener {
    void onReminderStarted(Prayer priere);
}
}