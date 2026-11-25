package core;
import javax.swing.Timer;
import java.time.temporal.ChronoUnit;
import java.util.List;
import  java.time.LocalDateTime;
import java.util.concurrent.CopyOnWriteArrayList;

public class AppController {
    //les attributs
    private static final int INTERVALLE_MS = 200;//au lieu d'écire directement 200 dans le contructeur on déclare la variable,private: accessible uniquement dans la classe, final: sa valeur ne peut etre plus modifier
    private Timer timer; //variable qui fait réference a un timer 
    private List<ClockListener> listeners=new CopyOnWriteArrayList<>();
    LocalDateTime derniereSeconde=null;

    //le constructeur
    public AppController(){
        timer= new Timer(INTERVALLE_MS,e->tick());
    }

    //les méthodes 
    public void addListener (ClockListener  listener){}
    public void removeListener(ClockListener listener){}
    public void start(){}
    public void stop(){}
    private void tick(){}
}
