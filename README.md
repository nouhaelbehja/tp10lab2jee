# TP 10 — Client Android REST avec Retrofit

Application Android native en Java pour consulter, créer, modifier et supprimer des comptes bancaires. Retrofit envoie les requêtes à l’API du TP 8. Les boutons **JSON** et **XML** sélectionnent le format de la liste, des créations et des modifications. L’affichage utilise `RecyclerView`.

## Personnalisation

Le titulaire, l’agence, la devise et le statut sont affichés dans chaque carte et éditables dans le formulaire. La date se choisit dans un calendrier et la suppression demande une confirmation.

## Démarrage

Prérequis — JDK 17, Android Studio compatible avec Android Gradle Plugin 9.3.1, SDK Android 36 et un émulateur ou appareil Android 8.0 (API 26) ou supérieur.

1. Démarrer le serveur `tp8lab2jee` sur le port `8082`.
2. Ouvrir le dossier `tp10lab2jee` dans Android Studio et synchroniser le projet Gradle.
3. Démarrer un émulateur Android, choisir la variante `debug` et lancer le module `app`.

La variante debug contacte l’API de la machine hôte à l’adresse `http://10.0.2.2:8082/`. Depuis un terminal configuré avec le SDK Android, le wrapper permet de construire et installer l’application.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

Sur un appareil USB autorisé, créer une redirection locale avec `adb reverse tcp:8082 tcp:8082`, puis lancer `.\gradlew.bat installDebug "-PcompteApiUrl=http://127.0.0.1:8082/"`. La configuration HTTP locale est réservée à la variante debug et aux adresses de développement prévues.

## Vérification

1. Lancer le client et vérifier que les comptes apparaissent en **JSON**.
2. Basculer en **XML** et contrôler que les mêmes comptes sont chargés.
3. En XML, créer un compte, modifier son solde et désactiver son statut.
4. Repasser en JSON pour vérifier que les changements sont visibles, puis supprimer le compte.

## Captures

![](captures/01-api-json-xml.png)
