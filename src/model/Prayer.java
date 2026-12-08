package model;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class Prayer{
    public enum Type{  FAJR, SHRQ, DOHR, ASR, MGRB, ISHA, NISF, TULT}
    private final Type  type;//enumeration appelé type 
    private final LocalDateTime heure_priere;
    public Prayer(Type type, LocalDateTime time){
    this.type=type;
    this.heure_priere=time;
 
 }
 public Type getType(){
    return type;
 }
  public LocalDateTime getTime(){
    return heure_priere;
 }

}
