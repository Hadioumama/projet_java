# Mon Tawkit : affichage d'horaires de prière pour mosquée (Java / Swing)

Application de bureau inspirée de TAWKIT.NET, écrite en Java avec Swing, sans aucune bibliothèque externe.
Elle affiche l'heure, les horaires de prière, le compte à rebours jusqu'à la prochaine prière, la date hijri,
la météo, un texte défilant et un diaporama, et joue l'adhan, l'iqama et les rappels.

## Lancer l'application

Prérequis : un JDK 17 ou plus (`java -version` et `javac -version` doivent répondre).

```powershell
.\run.ps1          # compile puis lance l'application
.\run.ps1 -Test    # compile puis lance les vérifications automatiques
```

Sans le script, depuis la racine du projet :

```powershell
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "bin;src/resources" Main
```

Il faut toujours lancer le programme **depuis la racine du projet** : les fichiers de langue, de sons et de
villes sont lus avec un chemin relatif (`src/resources/...`).

## Les touches

| Touche ou geste | Effet |
|---|---|
| `S` | ouvre les paramètres (connexion administrateur) |
| `B` ou double-clic sur l'horloge | écran noir avec l'heure ; un clic le retire |
| 7 clics rapides sur la météo | réinitialisation (connexion administrateur + confirmation) |
| `Echap` | ferme l'application |

## Compte administrateur

- Au **premier appui sur S**, l'application demande de créer l'identifiant et le mot de passe.
- Ensuite, `S` demande la connexion.
- Le mot de passe n'est jamais écrit en clair : le fichier `admin.properties` contient son empreinte SHA-256.
- Mot de passe oublié : supprimer `admin.properties`, puis appuyer sur `S` pour en créer un nouveau.

## Les paramètres (touche S)

| Onglet | Contenu |
|---|---|
| Mosquée | nom, ville (liste de villes), latitude, longitude, fuseau horaire |
| Calcul | angles du Fajr et de l'Isha, facteur de l'Asr, rappel avant la prière |
| Prières | ajustement en minutes et délai d'iqama de chaque prière |
| Langue | français, anglais, arabe (redémarrage nécessaire) |
| Apparence | image d'arrière-plan |
| Annonces | texte défilant et diapositives (textes ou images) |
| Fichier | exporter et importer les paramètres |

## Fichiers créés par l'application (à la racine, non envoyés sur GitHub)

| Fichier | Contenu |
|---|---|
| `settings.properties` | tous les paramètres |
| `admin.properties` | le compte administrateur |
| `announcements.txt` | une annonce du texte défilant par ligne |
| `slides.txt` | une diapositive par ligne (texte ou chemin d'une image) |

## Structure du code

```
src/
├── Main.java                  point de départ
├── core/                      le moteur de temps et les états
│   ├── AppController          timer unique : annonce chaque seconde à tous les écouteurs
│   ├── ClockListener          la règle pour recevoir cette annonce
│   ├── DayWatcher             détecte le changement de jour
│   └── StateManager           état de l'écran : normal, iqama, prière
├── model/                     les données
│   ├── Prayer, Settings, Slide, Admin, City
├── services/                  la logique, sans Swing
│   ├── PrayerTimesCalculator  heures de prière
│   ├── HijriDateService       date hijri
│   ├── SoundPlayer, SoundAlert, ReminderRules   sons et rappels
│   ├── SettingsManager        lecture et écriture de settings.properties
│   ├── LanguageManager        textes dans la langue choisie
│   ├── AuthService            compte administrateur
│   ├── AnnouncementManager    annonces et diapositives
│   ├── CityManager            liste des villes
│   └── WeatherService         météo (Open-Meteo)
├── ui/                        l'affichage
│   ├── MainFrame              la fenêtre principale
│   ├── PrayerDisplay          compte à rebours, tableau des prières, iqama, rappel
│   ├── ClockPanel, NextPrayerPanel, PrayerTimesPanel, IqamaPanel, ReminderPanel
│   ├── WeatherPanel, TickerPanel, SlidesPanel
│   ├── BackgroundPanel, BlackScreenPanel
│   └── SettingsFrame, LoginDialog, CreateAccountDialog
└── resources/
    ├── i18n/   fr.properties, en.properties, ar.properties
    ├── data/   cities.txt
    ├── audio/  adhan.wav, iqama.wav, rappel.wav
    └── images/
test/
└── SelfCheck.java             vérifications automatiques
```

## Règles de l'équipe

- **Un seul timer** dans toute l'application (`AppController`). Les panneaux qui ont besoin de l'heure
  implémentent `ClockListener` et s'inscrivent : ils n'ont jamais leur propre timer.
- Les classes de `services` et `model` ne connaissent pas Swing.
- Aucun texte visible écrit en dur dans le code : tout passe par `LanguageManager` et les fichiers `i18n`.
  Quand on ajoute un texte, on l'ajoute dans **les trois** fichiers de langue (`.\run.ps1 -Test` signale les oublis).
- Une branche Git par personne ou par fonctionnalité ; on met à jour sa branche avec `git pull origine main`
  avant de travailler.

## Vérifications automatiques

`.\run.ps1 -Test` lance `test/SelfCheck.java`. Il vérifie, avec des fichiers temporaires :
la sauvegarde et la lecture des paramètres, le compte administrateur, les annonces et diapositives,
la liste des villes, les diapositives, et que les trois fichiers de langue ont les mêmes clés.

## Limites connues

- Le changement de langue, de ville ou d'angles de calcul s'applique au redémarrage (les annonces, le fond
  et la météo se mettent à jour immédiatement).
- Les chemins des sons, des langues et des villes sont relatifs à la racine du projet : l'application ne
  peut pas encore être lancée depuis un `.jar` seul.
- Le hachage du mot de passe n'est pas « salé » et le nombre d'essais de connexion n'est pas limité.

## Équipe

- Étudiant A : moteur de temps, calcul des prières, états, sons, rappels, affichage des prières.
- Étudiante B : paramètres, compte administrateur, langues, météo, annonces, diaporama, fond, écran noir.