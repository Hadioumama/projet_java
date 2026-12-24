# Mon Tawkit : diagrammes de classes (corrigés)

## Vue d’ensemble

```mermaid
classDiagram
class Main
class SettingsManager
class Settings
class LanguageManager
class PrayerTimesCalculator
class AppController
class MainFrame
class PrayerDisplay
class StateManager
class Prayer
Main ..> SettingsManager
Main ..> Settings
Main ..> LanguageManager
Main ..> PrayerTimesCalculator
Main ..> AppController
Main ..> MainFrame
MainFrame --> AppController
MainFrame --> Settings
MainFrame --> LanguageManager
MainFrame ..> PrayerTimesCalculator
MainFrame *-- PrayerDisplay
PrayerDisplay *-- StateManager
PrayerDisplay ..> PrayerTimesCalculator
SettingsManager ..> Settings
PrayerTimesCalculator ..> Prayer
```

## Package core

```mermaid
classDiagram
class AppController {
    -timer : Timer
    -listeners : List~ClockListener~
    -derniereSeconde : LocalDateTime
    +addListener(ClockListener)
    +removeListener(ClockListener)
    +start()
    +stop()
    -tick()
}
class ClockListener {
    <<interface>>
    +onSecondChanged(LocalDateTime)
}
class StateManager {
    -etatActuel : State
    -prieres : List~Prayer~
    -priereConcernee : Prayer
    -dureePriere : int
    +setPrieres(List~Prayer~)
    +setDelaiIqama(Type, int)
    +setDureePriere(int)
    +addStateListener(StateListener)
    +getFinIqama() LocalDateTime
}
class DayWatcher {
    -action : Consumer~LocalDate~
    -dernierJour : LocalDate
}
class AzkarSession {
    -dureeMinutes : int
    -auDebut : Runnable
    -aLaFin : Runnable
    -fin : LocalDateTime
    +estEnCours() boolean
}
class StateListener {
    <<interface>>
    +onStateChanged(State, Prayer)
}
class State {
    <<enumeration>>
    NORMAL
    IQAMA
    PRAYER
}
class Prayer {
    -type : Type
    -heure_priere : LocalDateTime
    +getType() Type
    +getTime() LocalDateTime
}
AppController o-- "*" ClockListener
ClockListener <|.. StateManager
ClockListener <|.. DayWatcher
ClockListener <|.. AzkarSession
StateListener <|.. AzkarSession
StateManager o-- "*" StateListener
StateManager --> State
StateManager ..> Prayer
```

## Package model

```mermaid
classDiagram
class Prayer {
    -type : Type
    -heure_priere : LocalDateTime
    +getType() Type
    +getTime() LocalDateTime
}
class Type {
    <<enumeration>>
    FAJR
    SHRQ
    DOHR
    ASR
    MGRB
    ISHA
    NISF
    TULT
}
class City {
    -key, nomFr, nomEn, nomAr : String
    -latitude, longitude : double
    -timeZone : String
    +getName(String) String
}
class Settings {
    -mosqueName, city, timeZone : String
    -latitude, longitude : double
    -fajrAngle, ishaAngle, asrFactor : double
    -language : String
    -backgroundPath, logoPath : String
    -reminderMinutes, reminderSeconds : int
    -adjustments, iqama : int[]
    +getters()
    +setters()
}
class Slide {
    -content : String
    +getContent() String
    +isImage() boolean
    +isLink() boolean
}
class Admin {
    -username : String
    -passwordHash : String
    +getUsername() String
    +getPasswordHash() String
}
Prayer --> Type
```

## Package services

```mermaid
classDiagram
direction LR
class SettingsManager {
    -filePath : String
    +load() Settings
    +save(Settings) boolean
}
class Settings {
    -mosqueName, city, timeZone : String
    -latitude, longitude : double
    -fajrAngle, ishaAngle, asrFactor : double
    -language : String
    -backgroundPath, logoPath : String
    -reminderMinutes, reminderSeconds : int
    -adjustments, iqama : int[]
    +getters()
    +setters()
}
class AuthService {
    -filePath : String
    +compteExiste() boolean
    +creerCompte(String, String) boolean
    +login(String, String) boolean
}
class Admin {
    -username : String
    -passwordHash : String
    +getUsername() String
    +getPasswordHash() String
}
class AnnouncementManager {
    +loadAnnouncements()
    +loadSlides()
    +saveSlides(List)
    +reset()
}
class Slide {
    -content : String
    +getContent() String
    +isImage() boolean
    +isLink() boolean
}
class AzkarManager {
    -chemin : String
    +load() List~Slide~
}
class CityManager {
    -chemin : String
    +load() List~City~
}
class City {
    -key, nomFr, nomEn, nomAr : String
    -latitude, longitude : double
    -timeZone : String
    +getName(String) String
}
class PrayerTimesCalculator {
    -latitude, longitude : double
    -fuseau_horaire : ZoneId
    -facteurAsr : double
    +calculate(LocalDate) List~Prayer~
    +calculateJours(LocalDate, int)
    +prochainePriere(List, LocalDateTime)$ Prayer
}
class Prayer {
    -type : Type
    -heure_priere : LocalDateTime
    +getType() Type
    +getTime() LocalDateTime
}
class ReminderRules {
    +prochainePriereAvecAdhan()$
    +debutRappel()$
    +rappelActif()$
}
class WeatherService {
    +load(double, double) List~Day~
}
class Day {
    <<record>>
    date
    tempMax
    tempMin
    code
}
class SoundAlert {
    -lecteurAdhan : SoundPlayer
    -lecteurIqama : SoundPlayer
    +adhanDoitJouer()$
    +iqamaDoitJouer()$
    +rappelDoitJouer()$
}
class SoundPlayer {
    -clip : Clip
    +charger(String)
    +jouer()
    +arreter()
}
class State {
    <<enumeration>>
    NORMAL
    IQAMA
    PRAYER
}
class LanguageManager {
    -language : String
    -textes : Properties
    +get(String) String
    +isRightToLeft() boolean
}
class HijriDateService {
    -decalageJours : int
    +getDateHijriTexte(LocalDate)
}
SettingsManager ..> Settings
AuthService ..> Admin
AnnouncementManager ..> Slide
AzkarManager ..> Slide
CityManager ..> City
PrayerTimesCalculator ..> Prayer
ReminderRules ..> Prayer
WeatherService ..> Day
SoundAlert *-- "2" SoundPlayer
SoundAlert ..> Prayer
SoundAlert ..> State
```

## ui : la fenêtre principale

```mermaid
classDiagram
direction LR
class MainFrame
class JFrame
class ClockPanel
class DatePanel
class WeatherPanel
class SlidesPanel
class TickerPanel
class BlackScreenPanel
class BackgroundPanel
class CardPanel
class PrayerDisplay
class AnnouncementManager
class WeatherService
class LigneMeteo
class AzkarSession
class AzkarManager
JFrame <|-- MainFrame
MainFrame *-- ClockPanel
MainFrame *-- DatePanel
MainFrame *-- WeatherPanel
MainFrame *-- SlidesPanel
MainFrame *-- TickerPanel
MainFrame *-- BlackScreenPanel
MainFrame *-- BackgroundPanel
MainFrame *-- CardPanel
MainFrame *-- PrayerDisplay
MainFrame *-- AnnouncementManager
CardPanel o-- TickerPanel
WeatherPanel *-- WeatherService
WeatherPanel *-- LigneMeteo
MainFrame ..> AzkarSession
MainFrame ..> AzkarManager
ClockListener <|.. ClockPanel
ClockListener <|.. DatePanel
ClockListener <|.. WeatherPanel
ClockListener <|.. SlidesPanel
ClockListener <|.. BlackScreenPanel
```

## ui : la partie prière

```mermaid
classDiagram
direction LR
class PrayerDisplay
class NextPrayerPanel
class PrayerTimesPanel
class IqamaPanel
class ReminderPanel
class StateManager
class SoundPlayer
class SoundAlert
class ReminderRules
class DayWatcher
class ReminderListener
<<interface>> ReminderListener
class PrayerTimesCalculator
PrayerDisplay *-- NextPrayerPanel
PrayerDisplay *-- PrayerTimesPanel
PrayerDisplay *-- IqamaPanel
PrayerDisplay *-- ReminderPanel
PrayerDisplay *-- StateManager
PrayerDisplay ..> SoundPlayer
PrayerDisplay ..> SoundAlert
PrayerDisplay ..> ReminderRules
PrayerDisplay ..> DayWatcher
ReminderPanel o-- "*" ReminderListener
ReminderPanel ..> ReminderRules
NextPrayerPanel ..> PrayerTimesCalculator
ClockListener <|.. NextPrayerPanel
ClockListener <|.. PrayerTimesPanel
ClockListener <|.. IqamaPanel
ClockListener <|.. ReminderPanel
ClockListener <|.. StateManager
ClockListener <|.. DayWatcher
```

## ui : connexion et réglages

```mermaid
classDiagram
direction LR
class LoginDialog
class JDialog
class CreateAccountDialog
class SettingsFrame
class MainFrame
class AuthService
class LanguageManager
class Settings
class AnnouncementManager
class CityManager
class SettingsManager
JDialog <|-- LoginDialog
JDialog <|-- CreateAccountDialog
JDialog <|-- SettingsFrame
MainFrame ..> LoginDialog
MainFrame ..> CreateAccountDialog
MainFrame ..> SettingsFrame
MainFrame ..> AuthService
LoginDialog --> AuthService
CreateAccountDialog --> AuthService
LoginDialog --> LanguageManager
CreateAccountDialog --> LanguageManager
SettingsFrame --> LanguageManager
SettingsFrame --> Settings
SettingsFrame *-- AnnouncementManager
SettingsFrame ..> CityManager
SettingsFrame ..> SettingsManager
```
