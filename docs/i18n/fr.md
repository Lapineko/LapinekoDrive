# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**Un cloud personnel léger de bureau, basé sur Java Swing + HDFS + MySQL**

**Langue / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## Présentation

LapinekoDrive est une application de cloud personnel de bureau développée avec Java Swing. Les contenus des fichiers sont stockés dans HDFS (Hadoop Distributed File System), tandis que les comptes utilisateurs et les métadonnées des fichiers sont conservés dans une base de données MySQL. Il s'adresse aux particuliers et aux petites équipes souhaitant déployer un outil privé de stockage et de gestion de fichiers sur leur propre environnement Hadoop.

Le projet s'exécute sous forme de client de bureau et offre une interface graphique pour l'inscription et la connexion, le téléversement et le téléchargement de fichiers, la gestion des répertoires et la recherche de fichiers.

## Fonctionnalités

- **Comptes utilisateurs** : inscription (nom d'utilisateur, mot de passe, e-mail, numéro de téléphone) et connexion ; chaque nouvel utilisateur reçoit par défaut 5 Go d'espace. `sql/init.sql` crée également un compte administrateur initial (10 Go) ; son nom d'utilisateur et son mot de passe initial sont indiqués dans ce script
- **Téléversement de fichiers** : sélection multiple et glisser-déposer avec boîte de dialogue de progression ; le quota est vérifié avant le téléversement et les conflits de noms sont résolus automatiquement sous la forme `name(1).ext`
- **Téléchargement de fichiers** : sélection d'un ou plusieurs fichiers par cases à cocher et téléchargement groupé vers un répertoire local (les dossiers ne peuvent pas être téléchargés)
- **Gestion des répertoires** : création de dossiers, renommage (les chemins des éléments enfants sont mis à jour), suppression (avec confirmation ; la suppression d'un répertoire efface récursivement son contenu)
- **Recherche de fichiers** : recherche approximative par mot-clé sur le nom, dans l'ensemble des fichiers et répertoires de l'utilisateur courant
- **Navigation et vues** : arborescence des répertoires à gauche, navigation par chemin et bouton retour en haut ; vues en vignettes et en liste, avec icônes de type de fichier selon l'extension
- **Suivi de l'espace** : la barre d'état affiche une jauge de progression de l'espace utilisé par rapport à l'espace total du compte courant

## Stack technique

| Composant | Rôle |
| --- | --- |
| Java Swing | Interface graphique de bureau |
| HDFS (Hadoop 3.x) | Stockage des contenus de fichiers, avec des chemins de la forme `/user/<nom d'utilisateur>/...` |
| MySQL 5.7+ | Stockage des comptes utilisateurs et des métadonnées de fichiers |
| JDBC (MySQL Connector/J 8.x) | Connexion et accès à la base de données |

## Démarrage rapide

### Prérequis

- JDK 8 ou supérieur
- Hadoop 3.x avec le service HDFS démarré (adresse par défaut `hdfs://localhost:9000`)
- MySQL 5.7 ou supérieur
- JAR de dépendances : JAR clients Hadoop (par ex. hadoop-common, hadoop-hdfs-client) et MySQL Connector/J 8.x. Ces dépendances ne sont pas incluses dans le dépôt et doivent être obtenues séparément

> Les versions indiquées ci-dessus (y compris dans la stack technique) sont déduites de l'analyse du code source ; le dépôt ne fournit aucun manifeste de dépendances et elles n'ont pas été vérifiées dans un environnement réel. Considérez-les comme des suggestions et adaptez-les à votre environnement.

### 1. Cloner le dépôt

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. Initialiser la base de données

```bash
mysql -u root -p < sql/init.sql
```

Ce script crée la base `clouddrive` ainsi que les tables `users` et `files`, et insère un compte administrateur initial (10 Go) dont le nom d'utilisateur et le mot de passe initial sont indiqués dans le script. **Veillez à modifier le mot de passe par défaut de ce compte avant le déploiement ou la première connexion.**

### 3. Modifier la configuration

- `config/database.properties` : renseigner `jdbc.url`, `jdbc.username` et `jdbc.password`
- `src/main/resources/hdfs.properties` : adapter `hdfs.url` à votre environnement

### 4. Compiler

Placez les JAR de dépendances dans un répertoire `lib/`, puis exécutez depuis la racine du dépôt (ces commandes bash s'appliquent à Git Bash / WSL / Linux / macOS) :

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. Exécuter

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> Les commandes de compilation et d'exécution sont des commandes de référence établies à partir du code source et n'ont pas été vérifiées dans un environnement réel. Lancez l'application depuis la racine du dépôt : elle lit `config/database.properties` et les ressources d'icônes via des chemins relatifs. Sous Windows, utilisez `;` comme séparateur de classpath et remplacez les commandes bash comme `mkdir` et `find` par les équivalents de votre terminal.

## Utilisation

1. Au démarrage, la fenêtre de connexion s'ouvre. Il est recommandé de cliquer sur « S'inscrire » pour créer votre propre compte et de vous connecter avec celui-ci. Si vous devez utiliser le compte administrateur initial intégré à `sql/init.sql`, consultez ce script pour connaître ses identifiants et veillez à modifier le mot de passe par défaut avant la première utilisation.
2. La fenêtre principale affiche l'arborescence des répertoires à gauche et la zone de fichiers à droite ; la barre d'outils propose le téléversement, le téléchargement, la création de dossier, la suppression, le renommage, l'actualisation, le changement de vue, le retour et la recherche.
3. Téléversement : cliquez sur « Téléverser » pour choisir un ou plusieurs fichiers, ou glissez directement des fichiers dans la zone de fichiers (le glisser-déposer de dossiers n'est pas encore pris en charge).
4. Téléchargement : cochez les fichiers souhaités, cliquez sur « Télécharger », puis choisissez un répertoire local de destination.
5. Recherche : saisissez un mot-clé dans la barre d'outils pour une recherche approximative par nom de fichier ; cliquez sur le bouton d'effacement de la recherche (icône X) pour revenir à la vue normale.
6. La barre d'état affiche en temps réel l'utilisation de l'espace du compte courant.

## Configuration

| Fichier | Description |
| --- | --- |
| `config/database.properties` | Informations de connexion MySQL, lues via un chemin relatif ; l'application doit être lancée depuis la racine du dépôt |
| `src/main/resources/hdfs.properties` | Adresse HDFS, lue depuis le classpath ; `hdfs://localhost:9000` par défaut |
| `sql/init.sql` | Script d'initialisation de la base de données (création de la base, des tables et du compte administrateur intégré) |

## Structure du projet

```
LapinekoDrive/
├── config/database.properties      # Configuration de connexion à la base de données
├── sql/init.sql                    # Script d'initialisation de la base de données
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # Point d'entrée CloudDriveApplication
    │   ├── view/                   # Interface Swing (connexion, inscription, fenêtre principale)
    │   ├── controller/             # Logique métier (utilisateurs, fichiers)
    │   ├── dao/                    # Accès aux données
    │   ├── model/                  # Modèles de données (User, CloudFile)
    │   └── util/                   # Classes utilitaires (HDFS, base de données, etc.)
    └── resources/
        ├── hdfs.properties         # Configuration HDFS
        └── icons/                  # Icônes de l'interface et logo
```

## Limites connues

- La connexion et le changement de mot de passe comparent les mots de passe en clair, qui sont stockés en clair dans la base de données ; à utiliser uniquement dans un environnement de confiance, pour des tests
- Le dépôt ne fournit aucun script de build Maven/Gradle : la compilation est manuelle et les JAR de dépendances doivent être fournis par l'utilisateur ; aucun test automatisé n'est inclus
- Le glisser-déposer de dossiers, le déplacement de fichiers, les liens de partage et la synchronisation multi-appareils ne sont pas encore pris en charge

## Contribuer

N'hésitez pas à ouvrir une Issue pour signaler un problème ou à soumettre une Pull Request. Consultez [CONTRIBUTING.md](../../CONTRIBUTING.md) pour le déroulement et les règles.

## Licence

Ce projet est open source sous [Apache License 2.0](../../LICENSE). Voir le fichier [LICENSE](../../LICENSE) pour plus de détails.
