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
public ArrayList<Prayer> calculate(LocalDate date){
        ArrayList<Prayer> priere=new ArrayList<>();
        System.out.println(joursDepuis2000(date));
    return priere;
    
}

private double joursDepuis2000(LocalDate date){
 double jourJulien = date.getLong(JulianFields.JULIAN_DAY); 
 double D=jourJulien -0.5 - 2451545.0;
 return D;
}
}