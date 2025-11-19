# Gestion des Étudiants

Une application de bureau simple pour la gestion des étudiants, développée avec JavaFX, Gradle et MySQL.

## Fonctionnalités

- Authentification des utilisateurs.
- Ajout, modification, suppression et affichage des étudiants.
- Interface utilisateur intuitive construite avec JavaFX.

## Technologies Utilisées

- **Langage** : Java 24
- **Framework UI** : OpenJFX (JavaFX) 24
- **Gestion de projet** : Gradle
- **Base de données** : MySQL

## Prérequis

Avant de commencer, assurez-vous d'avoir installé les éléments suivants :
- JDK 24 ou une version plus récente.
- Un serveur de base de données MySQL.

## Installation et Lancement

1.  **Clonez le dépôt**
    ```sh
    git clone <url-du-repo>
    cd <nom-du-dossier>
    ```

2.  **Configuration de la base de données**
    - Assurez-vous que votre serveur MySQL est en cours d'exécution.
    - Créez une nouvelle base de données nommée `javafxdb`.
      ```sql
      CREATE DATABASE IF NOT EXISTS javafxdb;
      ```
    - Exécutez le script `app/src/main/java/org/example/script/init.sql` pour créer la table `etudiants`.

3.  **Configuration de la connexion**
    - Ouvrez le fichier `app/src/main/resources/application.properties`.
    - Modifiez les propriétés `db.url`, `db.user`, et `db.password` pour correspondre à votre configuration MySQL.
      ```properties
      db.url=jdbc:mysql://localhost:3306/javafxdb
      db.user=votre_utilisateur
      db.password=votre_mot_de_passe
      ```

4.  **Lancer l'application**
    Utilisez le wrapper Gradle pour exécuter l'application.
    ```sh
    # Pour Linux/macOS
    ./gradlew run

    # Pour Windows
    gradlew.bat run
    ```

## Structure du Projet

```
.
├── app/
│   ├── build.gradle                # Fichier de configuration Gradle
│   └── src/
│       ├── main/
│       │   ├── java/org/example/
│       │   │   ├── Main.java       # Point d'entrée de l'application
│       │   │   ├── controller/     # Contrôleurs FXML (Login, Dashboard)
│       │   │   ├── dao/            # Data Access Objects (ex: StudentDAO)
│       │   │   ├── model/          # Modèles de données (ex: Student)
│       │   │   └── script/
│       │   │       └── init.sql    # Script d'initialisation de la BDD
│       │   └── resources/
│       │       ├── *.fxml          # Fichiers de vue FXML
│       │       ├── styles.css      # Feuille de style
│       │       └── application.properties # Propriétés de l'application
│       └── test/                   # Code de test
└── gradlew                         # Wrapper Gradle
```
