import services.HijriDateService;
import java.time.LocalDate;

public class TestHijri {
    private static void afficher(HijriDateService s, LocalDate d) {
        System.out.println(d + "  ->  " + s.getJour(d) + "/" + s.getMois(d) + "/" + s.getAnnee(d));
    }

    public static void main(String[] args) {
        HijriDateService service = new HijriDateService();
        afficher(service, LocalDate.of(2026, 12, 6));    // Tawkit : 25 / 6 / 1448
        afficher(service, LocalDate.of(2026, 12, 7));
        afficher(service, LocalDate.of(2026, 6, 17));    // proche du 1er Mouharram 1448
        afficher(service, LocalDate.of(2026, 2, 20));    // pendant le Ramadan 1447

        service.setDecalageJours(-1);
        afficher(service, LocalDate.of(2026, 12, 6));    // avec −1 jour
    

LocalDate aujourdHui = LocalDate.now();

String dateHijri = service.getDateHijriTexte(aujourdHui);

System.out.println(dateHijri);

    }
}