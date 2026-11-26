package core;
import javax.swing.Timer;
import java.time.temporal.ChronoUnit;
import java.util.List;
import  java.time.LocalDateTime;
import java.util.concurrent.CopyOnWriteArrayList;


public class AppController {
    //les attributs
    private static final int INTERVALLE_MS = 200;//au lieu d'écire directement 200 dans le contructeur on déclare la variable,private: accessible uniquement dans la classe, final: sa valeur ne peut etre plus modifier
    private Timer timer; //variable qui fait réference a un timer: un objet qui exécute automatiquement une action a unintervalle sans besoin de relancer , c'est le battement de coeur de l'application
    private List<ClockListener>  listeners =new CopyOnWriteArrayList<>();
    private LocalDateTime derniereSeconde=null;

    //le constructeur
    public AppController(){
        timer= new Timer(INTERVALLE_MS,e->tick());
    }
    //les méthodes 
    public void addListener (ClockListener listener){
    
    if (listener ==null || listeners.contains(listener)){ //ignore les doublons(pour que écouteur de reçoit pas le signal deux fois par seconde ) 
        return;
    }
       listeners.add(listener);
    }

    public void removeListener(ClockListener listener){
     listeners.remove(listener);
    }
    public void start(){
          if (timer.isRunning()){
        return;   
    }
    derniereSeconde=null;
    tick();
    timer.start();//fonction de timer déja prédéfinie
    }
    public void stop(){
         timer.stop();
    }
    private void tick(){
        int i=0;
        LocalDateTime secondeActuelle = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        if(secondeActuelle.equals( derniereSeconde)){
            return;
        }
        derniereSeconde=secondeActuelle;
       for (ClockListener l : listeners) {
         l.onSecondChanged(secondeActuelle);
}
        }
    }

