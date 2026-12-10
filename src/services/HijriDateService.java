package services;
import java.time.LocalDate;
import java.time.chrono.HijrahDate;//contient calendrier calculé à l'avance pour l'Arabie saoudite

public class HijriDateService{
    private int decalageJours = 0;
    private static final String[] MOIS_HIJRI = {
    "Muharram",
    "Safar",
    "Rabi al-Awwal",
    "Rabi al-Thani",
    "Joumada al-Oula",
    "Joumada Al-Thania",
    "Rajab",
    "Chaabane",
    "Ramadan",
    "Chawwal",
    "Dhou al-Qi'da",
    "Dhou al-Hijja"
};

    public void setDecalageJours(int jours){
        this.decalageJours=jours;
    }
      public HijrahDate versHijri(LocalDate date) {
        return HijrahDate.from(date.plusDays(decalageJours));
    }
     public int getAnnee(LocalDate date) {
        return versHijri(date).get(java.time.temporal.ChronoField.YEAR);
    }
     public int getMois(LocalDate date) {
        return versHijri(date).get(java.time.temporal.ChronoField.MONTH_OF_YEAR);
    }

    public int getJour(LocalDate date) {
        return versHijri(date).get(java.time.temporal.ChronoField.DAY_OF_MONTH);
    }
    //méthode pour récuperer le nom du mois 
    public String getNomMois(LocalDate date){
        int mois = getMois(date);
        return MOIS_HIJRI[mois-1];//car la liste commence de 0 donc on doit -1 pour récupere la vrai correspondant dans la liste 
    }
    //méthode pour fabriquer le texte complet
    public String getDateHijriTexte(LocalDate date){
        int jour=getJour(date);
        String mois =getNomMois(date);
        int annee=getAnnee(date);

        return jour + " " +mois + " "+annee;


    }
}