import model.Prayer;
import services.ReminderRules;
import java.time.LocalDate;
import java.util.List;

public class TestRegleRappel {
    public static void main(String[] args) {
        LocalDate j = LocalDate.of(2026, 12, 8);
        List<Prayer> liste = List.of(
                new Prayer(Prayer.Type.FAJR, j.atTime(5, 46)),
                new Prayer(Prayer.Type.SHRQ, j.atTime(7, 20)),
                new Prayer(Prayer.Type.DOHR, j.atTime(12, 19)),
                new Prayer(Prayer.Type.ASR, j.atTime(15, 0)));

        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 30, 59), 15, 30)); // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 31, 0), 15, 30));  // true
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 31, 29), 15, 30)); // true
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 31, 30), 15, 30)); // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 45, 59), 15, 30)); // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 46, 0), 15, 30));  // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(7, 10, 0), 15, 30));  // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(12, 4, 0), 15, 30));  // true
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 31, 0), 0, 30));   // false
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 31, 0), 15, 3000)); // true
        System.out.println(ReminderRules.rappelActif(liste, j.atTime(5, 46, 0), 15, 3000)); // false
    }
}