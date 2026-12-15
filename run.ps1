# Compile puis lance l'application (ou les vérifications automatiques avec -Test).
# À exécuter depuis la racine du projet :
#     .\run.ps1            lance l'application
#     .\run.ps1 -Test      lance les vérifications automatiques (SelfCheck)
# Si Windows refuse d'exécuter le script :
#     powershell -ExecutionPolicy Bypass -File .\run.ps1
param([switch]$Test)

# On repart d'un dossier bin vide : pas de vieux fichiers compilés mélangés aux nouveaux
if (Test-Path bin) { Remove-Item -Recurse -Force bin }

$fichiers = (Get-ChildItem -Recurse src -Filter *.java).FullName
if ($Test) { $fichiers += (Resolve-Path test/SelfCheck.java).Path }

javac -d bin $fichiers
if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur de compilation : corrige-la avant de lancer." -ForegroundColor Red
    exit 1
}

if ($Test) {
    java -cp "bin;src/resources" SelfCheck
} else {
    java -cp "bin;src/resources" Main
}