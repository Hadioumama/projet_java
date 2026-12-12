import model.Prayer;
import ui.ReminderPanel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TestBandeau {
    public static void main(String[] args) {
        LocalDate j = LocalDate.of(2026, 12, 8);
        List<Prayer> liste = List.of(
                new Prayer(Prayer.Type.FAJR, j.atTime(5, 46)),
                new Prayer(Prayer.Type.SHRQ, j.atTime(7, 20)),
                new Prayer(Prayer.Type.DOHR, j.atTime(12, 19)));

        ReminderPanel bandeau = new ReminderPanel();
        bandeau.setPrieres(liste);
        bandeau.setRappel(15, 30, "Préparez-vous pour la prière");
        bandeau.addReminderListener(p -> System.out.println("   RAPPEL : " + p.getType()));

        LocalDateTime[] instants = {
                j.atTime(5, 30, 59), j.atTime(5, 31, 0), j.atTime(5, 31, 29),
                j.atTime(5, 31, 30), j.atTime(5, 45, 59), j.atTime(5, 46, 0),
                j.atTime(7, 10, 0), j.atTime(12, 4, 0), j.atTime(12, 4, 1)
        };
        for (LocalDateTime t : instants) {
            System.out.println("-- " + t);
            bandeau.onSecondChanged(t);
        }
    }
}