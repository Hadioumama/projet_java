import core.DayWatcher;
import java.time.LocalDateTime;

public class TestJour {
    public static void main(String[] args) {
        DayWatcher guetteur = new DayWatcher(
                jour -> System.out.println("NOUVEAU JOUR : " + jour));

        guetteur.onSecondChanged(LocalDateTime.of(2026, 12, 8, 23, 59, 58));
        guetteur.onSecondChanged(LocalDateTime.of(2026, 12, 8, 23, 59, 59));
        guetteur.onSecondChanged(LocalDateTime.of(2026, 12, 9, 0, 0, 0));
        guetteur.onSecondChanged(LocalDateTime.of(2026, 12, 9, 0, 0, 1));
        guetteur.onSecondChanged(LocalDateTime.of(2026, 12, 12, 8, 0, 0));
    }
}