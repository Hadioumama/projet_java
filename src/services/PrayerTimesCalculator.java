package services;
import model.Prayer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.time.Duration;
import java.util.ArrayList;
import java.time.ZoneId;
import java.util.Map;
import java.util.EnumMap;//claase qui permet de stocker les paires clé,valeur pour associer chaque prriere a une heure
import java.time.ZoneOffset;
import java.time.temporal.JulianFields;
public class PrayerTimesCalculator{
    private final double latitude;//position par rapport a l'équateur nord/sud
    private final double longitude;//est/ouest
    private final ZoneId fuseau_horaire;//heure local de lieu
    private final double angl_fajr;     
    private final double angl_isha;
    private static final double ANGLE_HORIZON=0.8833;//angle pour lever de soleil et marghib
    private double facteurAsr = 1.0;   // 1 = standard, 2 = hanafite 
    private final Map<Prayer.Type,Integer> ajustement  =new EnumMap<>(Prayer.Type.class);//liste des minutes de décalage des priere

    public PrayerTimesCalculator(double latitude ,double longitude,ZoneId fuseau_horaire ,double angl_fajr,double angl_isha){
        this.latitude=latitude;
        this.longitude=longitude;
        this.fuseau_horaire=fuseau_horaire;
        this.angl_fajr=angl_fajr;
        this.angl_isha=angl_isha;
    }
    //methode qui indique les jours ainsi que les heures des priere
   public List<Prayer> calculate(LocalDate date){
    //liste de objet prayer chacun représente la prriere, le type , l'heure
    List<Prayer> priere=new ArrayList<>();
    double d = joursDepuis2000(date);
    double dhuhr	=calculerDhuhr(d, date);
    double Asr =   calculerAsr(d, date);
    double fajr	=dhuhr - angleHoraire(angl_fajr, d);
    double lever	=dhuhr - angleHoraire(ANGLE_HORIZON, d);
    double maghrib	=dhuhr + angleHoraire(ANGLE_HORIZON, d);
    double isha	=dhuhr + angleHoraire(angl_isha, d);//angle se differe de ANGLE_HORIZON c'est pas comme lever et maghrib    
priere.add(new Prayer(Prayer.Type.FAJR, enDateHeure(date, fajr,    Prayer.Type.FAJR)));
priere.add(new Prayer(Prayer.Type.SHRQ, enDateHeure(date, lever,   Prayer.Type.SHRQ)));
priere.add(new Prayer(Prayer.Type.DOHR, enDateHeure(date, dhuhr,   Prayer.Type.DOHR)));
priere.add(new Prayer(Prayer.Type.ASR, enDateHeure(date, Asr,     Prayer.Type.ASR)));
priere.add(new Prayer(Prayer.Type.MGRB, enDateHeure(date, maghrib, Prayer.Type.MGRB)));
priere.add(new Prayer(Prayer.Type.ISHA, enDateHeure(date, isha,    Prayer.Type.ISHA)));
    return priere;
    
}
public void setFacteurAsr(double facteurAsr) {
    this.facteurAsr = facteurAsr;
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
//pour calculer le sinus d'un degré 
private double sinDeg(double angle){
    return Math.sin(Math.toRadians(angle));
}
// calcule de vrai position de soleil qui courigge q car q c'est une valeur moyenne 
private double longitudeEcliptique(double D){
double g = anomalieMoyenne(D);
double q = longitudeMoyenne(D);
 double L = q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2*g);
 return fixAngle(L);
}
//calcule de l'inclinaison de l'axe de la terre qui est la cause des saisons 
private double inclinaison(double D){

double e = 23.439 - 0.00000036 * D ;
return e;
}
//transformation de radian en degré 
private double arcSingDeg(double x){
    return Math.toDegrees(Math.asin(x));
}
//calcule de délinaison de soleil position par rapport a l'équateur terrestre

private double declinaison(double D){
    double L=inclinaison(D);
    double e=longitudeEcliptique(D);
    double δ=arcSingDeg(sinDeg(e)*sinDeg(L));
    return δ;
}
//calcule de diffrnce entre le midi réel et le midi moyen pour obtenir lheure exacte de duhr
private double cosDeg(double angle) {
    return Math.cos(Math.toRadians(angle));
}
//calcule angle en radians des coordonnées x et y
public static double arcTan2Deg(double y, double x) {
    return Math.toDegrees(Math.atan2(y, x));
}
//il raméne un nombre d'heure entre 0 et 24 
private  double fixHour(double h){
    return h - 24 * Math.floor(h / 24);
}
private double equationDuTemps(double D){
    double e=inclinaison(D);
    double L=longitudeEcliptique(D);
    double q=longitudeMoyenne(D);
   
    //position de soleil réel
    double RA  = fixHour(arcTan2Deg(cosDeg(e) * sinDeg(L), cosDeg(L))/ 15);
    double Eqt=q/15-RA;
    //garder l'équation du temps petite et proche de 0
    if (Eqt < -12) {
    Eqt = Eqt + 24;
} else if (Eqt > 12) {
    Eqt = Eqt - 24;
}
   double angle = arcTan2Deg(cosDeg(e) * sinDeg(L), cosDeg(L));
    return Eqt;
}
//calcule de décalage entre heure local et heure de réference mondiale (UTC)
private double decalageHoraire(LocalDate date){
      return date.atTime(12, 0).atZone(ZoneOffset.ofHours(0)).getOffset().getTotalSeconds() / 3600.0;
}
private double calculerDhuhr(double D, LocalDate date){
    double dhuhr=12+decalageHoraire(date) - longitude/15 - equationDuTemps(D);
    return fixHour(dhuhr);
}
//fonction pour calcule de l'heure de Asr
private double calculerAsr(double D,LocalDate date){
    double A=declinaison(D);
    double C=calculerDhuhr(D, date);
    double ombre= facteurAsr + Math.tan(Math.toRadians(Math.abs(latitude - A)));
    double angleSoleil=arcTan2Deg(1,ombre);
    double dureeAsr = angleHoraire(-angleSoleil , D);
      double Asr = C + dureeAsr;
    return Asr;
}
// Math.acos renvoie des radians, il faut convertir en degrés po
// ur les utiliser par la suite dans la formule
private double arcCosDeg(double x) {
    return Math.toDegrees(Math.acos(x));
}
//pour calculer la durré qui s'écoule entre midi solaire et une angle dans la zone afin de l'ajouter ou retirer de dhuhr
private double angleHoraire(double angle, double D){
double delta=declinaison(D);
double num=-sinDeg(angle)-sinDeg(latitude)*sinDeg(delta);
double deno=cosDeg(latitude)*cosDeg(delta);
double M=arcCosDeg(num/deno);
double duree=M/15;
return duree;
}
//fonction  pour ajouter le décalage en  minutes des priere,determine ajustement
public void setAjustement(Prayer.Type type , int minutes){
    ajustement.put(type,minutes);
}
 //conversion des heure décimale en LocalTimeDate : 2026-11-30T15:59 en  appliquant un ajustement en minutes
private LocalDateTime enDateHeure(LocalDate date, double heures,Prayer.Type type) {
    long minutes = Math.round(heures * 60) + ajustement.getOrDefault(type, 0);//ajout de l'ajustement a l'heure réel calculer 
    return date.atStartOfDay().plusMinutes(minutes);
}

//méthode pour savoir la prochaine priere
public static  Prayer prochainePriere(List<Prayer> priere,LocalDateTime instantpriere){
   for (Prayer p : priere){
   if (p.getTime().isAfter(instantpriere)) {
            return p;//retourne immédiatement heure apres instant donné
        }
  }
    return null;//retourne null car il s'occupe de la liste de ce jour et ne pas de jour suivant pour qu'il retourne fajr
}  


//L'action : recalculer et distribuer les listes des prieres
//une méthode qui concat&ne plusieurs jours
public List<Prayer> calculateJours(LocalDate premierJour, int nombreJours) {
    List<Prayer> resultat = new ArrayList<>();
    for (int i = 0; i < nombreJours; i++) {
        resultat.addAll(calculate(premierJour.plusDays(i)));
    }
    return resultat;
}
}