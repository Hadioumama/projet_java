import core.DayWatcher;
import core.StateManager;
import model.Prayer;
import services.PrayerTimesCalculator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class TestRafraichissement {

    private static void tick(DayWatcher g, StateManager e, LocalDateTime t) {
        System.out.println("-- " + t);
        g.onSecondChanged(t);   // le guetteur AVANT l'état, comme dans l'application
        e.onSecondChanged(t);
    }

    public static void main(String[] args) {
        PrayerTimesCalculator calc = new PrayerTimesCalculator(
                34.020882, -6.841650, ZoneId.of("Africa/Casablanca"), 19, 17);

        StateManager etats = new StateManager();
        etats.setDelaiIqama(Prayer.Type.FAJR, 25);
        etats.setDelaiIqama(Prayer.Type.DOHR, 15);
        etats.setDelaiIqama(Prayer.Type.ASR, 15);
        etats.setDelaiIqama(Prayer.Type.MGRB, 10);
        etats.setDelaiIqama(Prayer.Type.ISHA, 15);
        etats.addStateListener((etat, priere) -> System.out.println(
                "   CHANGEMENT : " + etat + " " + (priere == null ? "aucune" : priere.getType())));

        DayWatcher guetteur = new DayWatcher(jour -> {
            System.out.println("RAFRAICHISSEMENT pour " + jour);
            etats.setPrieres(calc.calculateJours(jour.minusDays(1), 3));
        });

        tick(guetteur, etats, LocalDateTime.of(2026, 12, 8, 4, 0, 0));
        tick(guetteur, etats, LocalDateTime.of(2026, 12, 8, 5, 50, 0));

        // remplacement de la liste PENDANT l'iqama : ne doit rien signaler
        etats.setPrieres(calc.calculateJours(LocalDate.of(2026, 12, 7), 3));
        tick(guetteur, etats, LocalDateTime.of(2026, 12, 8, 5, 50, 1));

        tick(guetteur, etats, LocalDateTime.of(2026, 12, 9, 0, 0, 0));
        tick(guetteur, etats, LocalDateTime.of(2026, 12, 9, 5, 50, 0));
        tick(guetteur, etats, LocalDateTime.of(2026, 12, 12, 12, 30, 0));   // saut de plusieurs jours
    }
}