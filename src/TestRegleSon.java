import core.StateManager.State;
import model.Prayer;
import services.SoundAlert;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TestRegleSon {
    public static void main(String[] args) {
        LocalDate j = LocalDate.of(2026, 12, 8);
        Prayer fajr = new Prayer(Prayer.Type.FAJR, j.atTime(5, 46));
        LocalDateTime fin = j.atTime(6, 11);       // 25 min d'iqama

        System.out.println("-- ADHAN (état IQAMA, prière 05:46)");
        System.out.println(SoundAlert.adhanDoitJouer(State.IQAMA, fajr, j.atTime(5, 46, 0)));  // true
        System.out.println(SoundAlert.adhanDoitJouer(State.IQAMA, fajr, j.atTime(5, 46, 5)));  // true
        System.out.println(SoundAlert.adhanDoitJouer(State.IQAMA, fajr, j.atTime(5, 46, 6)));  // false
        System.out.println(SoundAlert.adhanDoitJouer(State.IQAMA, fajr, j.atTime(6, 0, 0)));   // false : lancé en pleine iqama
        System.out.println(SoundAlert.adhanDoitJouer(State.PRAYER, fajr, j.atTime(5, 46, 0))); // false : mauvais état
        System.out.println(SoundAlert.adhanDoitJouer(State.IQAMA, null, j.atTime(5, 46, 0)));  // false : pas de prière

        System.out.println("-- SON D'IQAMA (état PRAYER, fin 06:11:00)");
        System.out.println(SoundAlert.iqamaDoitJouer(State.PRAYER, fin, j.atTime(6, 11, 0)));  // true
        System.out.println(SoundAlert.iqamaDoitJouer(State.PRAYER, fin, j.atTime(6, 11, 5)));  // true
        System.out.println(SoundAlert.iqamaDoitJouer(State.PRAYER, fin, j.atTime(6, 14, 0)));  // false : lancé en pleine prière
        System.out.println(SoundAlert.iqamaDoitJouer(State.IQAMA, fin, j.atTime(6, 11, 0)));   // false : mauvais état
        System.out.println(SoundAlert.iqamaDoitJouer(State.NORMAL, null, j.atTime(6, 21, 0))); // false
    }
}