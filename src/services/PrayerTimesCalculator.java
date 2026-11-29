package services;
import model.Prayer;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.time.ZoneId;
import java.time.temporal.JulianFields;
public class PrayerTimesCalculator{
    private final double latitude;
    private final double longitude;
    private final ZoneId fuseau_horaire;
    private final double angl_fajr;     
    private final double angl_isha;

    public PrayerTimesCalculator(double latitude ,double longitude,ZoneId fuseau_horaire ,double angl_fajr,double angl_isha){
        this.latitude=latitude;
        this.longitude=longitude;
        this.fuseau_horaire=fuseau_horaire;
        this.angl_fajr=angl_fajr;
        this.angl_isha=angl_isha;
    }
    //methode qui indique les jours ainsi que les heures des priere
public ArrayList<Prayer> calculate(LocalDate date){
        ArrayList<Prayer> priere=new ArrayList<>();
        System.out.println(joursDepuis2000(date));
        double d = joursDepuis2000(date);
        System.out.println(anomalieMoyenne(d));
        System.out.println(longitudeMoyenne(d));
    return priere;
    
}
//transformation de date en jour depuis la date réference 2000
private double joursDepuis2000(LocalDate date){
 double jourJulien = date.getLong(JulianFields.JULIAN_DAY); 
 double D=jourJulien -0.5 - 2451545.0;
 return D;
}
//fonction pour régler le degre renvoyer par q et g pour qu'elle soit entre 0 et 360
private double fixAngle(double angle){
     double resultat = angle - 360 * Math.floor(angle / 360);
     return resultat;
}
private double anomalieMoyenne(double D){
    double g = 357.529 + 0.98560028 * D;
    return fixAngle(g) ;

}
private double longitudeMoyenne(double D){
     double q = 280.459 + 0.98564736 * D;
     return fixAngle(q);
}


}