# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**Ein schlanker Desktop-Cloud-Speicher auf Basis von Java Swing + HDFS + MySQL**

**Sprache / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## Über das Projekt

LapinekoDrive ist eine Desktop-Cloud-Speicher-Anwendung auf Basis von Java Swing. Dateiinhalte werden in HDFS (Hadoop Distributed File System) gespeichert, Benutzerkonten und Dateimetadaten in einer MySQL-Datenbank. Das Projekt richtet sich an Einzelpersonen und kleine Teams, die auf ihrer eigenen Hadoop-Umgebung einen privaten Speicher und eine Dateiverwaltung betreiben möchten.

Die Anwendung läuft als Desktop-Client und bietet eine grafische Oberfläche für Registrierung und Anmeldung, Datei-Upload und -Download, Verzeichnisverwaltung und Dateisuche.

## Funktionen

- **Benutzerkonten**: Registrierung (Benutzername, Passwort, E-Mail, Telefonnummer) und Anmeldung; neue Benutzer erhalten standardmäßig 5 GB Kontingent. `sql/init.sql` legt außerdem ein initiales Administratorkonto (10 GB) an; Benutzername und Anfangspasswort sind in diesem Skript angegeben
- **Datei-Upload**: Mehrfachauswahl und Drag-and-Drop mit Fortschrittsdialog; vor dem Upload wird das Kontingent geprüft, Namenskonflikte werden automatisch als `name(1).ext` aufgelöst
- **Datei-Download**: Ein oder mehrere Dateien per Kontrollkästchen auswählen und gebündelt in ein lokales Verzeichnis herunterladen (Ordner können nicht heruntergeladen werden)
- **Verzeichnisverwaltung**: Ordner anlegen, umbenennen (Pfade der Unterelemente werden mitaktualisiert) und löschen (mit Bestätigung; beim Löschen eines Verzeichnisses wird sein Inhalt rekursiv entfernt)
- **Dateisuche**: Unscharfe Suche über alle Dateien und Verzeichnisse des aktuellen Benutzers anhand eines Namensstichworts
- **Navigation und Ansichten**: Verzeichnisbaum links, Pfadnavigation und Zurück-Schaltfläche oben; Miniatur- und Listenansicht mit Dateityp-Symbolen nach Dateiendung
- **Kontingentanzeige**: Die Statusleiste zeigt einen Fortschrittsbalken für belegten und gesamten Speicherplatz des aktuellen Kontos

## Technologiestack

| Komponente | Zweck |
| --- | --- |
| Java Swing | Grafische Desktop-Oberfläche |
| HDFS (Hadoop 3.x) | Speicherung der Dateiinhalte, Pfade wie `/user/<Benutzername>/...` |
| MySQL 5.7+ | Speicherung von Benutzerkonten und Dateimetadaten |
| JDBC (MySQL Connector/J 8.x) | Datenbankverbindung und -zugriff |

## Schnellstart

### Voraussetzungen

- JDK 8 oder höher
- Hadoop 3.x mit laufendem HDFS-Dienst (Standardadresse `hdfs://localhost:9000`)
- MySQL 5.7 oder höher
- Abhängigkeits-JARs: Hadoop-Client-JARs (z. B. hadoop-common, hadoop-hdfs-client) und MySQL Connector/J 8.x. Diese sind nicht im Repository enthalten und müssen separat beschafft werden

> Die oben genannten Versionsangaben (einschließlich der Versionsnummern im Technologiestack) werden aus der Codeanalyse abgeleitet; das Repository enthält kein Abhängigkeitsmanifest, und sie wurden in keiner realen Umgebung verifiziert. Bitte als Vorschläge verstehen und an die eigene Umgebung anpassen.

### 1. Repository klonen

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. Datenbank initialisieren

```bash
mysql -u root -p < sql/init.sql
```

Dieses Skript legt die Datenbank `clouddrive` sowie die Tabellen `users` und `files` an und fügt ein initiales Administratorkonto (10 GB) ein, dessen Benutzername und Anfangspasswort im Skript stehen. **Ändern Sie unbedingt das Standardpasswort dieses Kontos, bevor Sie die Anwendung bereitstellen oder sich zum ersten Mal anmelden.**

### 3. Konfiguration anpassen

- `config/database.properties`: `jdbc.url`, `jdbc.username` und `jdbc.password` eintragen
- `src/main/resources/hdfs.properties`: `hdfs.url` an die eigene Umgebung anpassen

### 4. Kompilieren

Die Abhängigkeits-JARs in ein Verzeichnis `lib/` legen und anschließend im Repository-Stammverzeichnis ausführen (diese bash-Befehle gelten für Git Bash / WSL / Linux / macOS):

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. Starten

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> Die Kompilier- und Startbefehle sind Referenzbefehle, die aus dem Code abgeleitet wurden, und wurden in keiner realen Umgebung verifiziert. Die Anwendung muss aus dem Repository-Stammverzeichnis gestartet werden: Sie liest `config/database.properties` und die Icon-Ressourcen über relative Pfade. Unter Windows ist `;` als Classpath-Trennzeichen zu verwenden; bash-Befehle wie `mkdir` und `find` sind durch die Entsprechungen Ihres Terminals zu ersetzen.

## Verwendung

1. Beim Start erscheint das Anmeldefenster. Es wird empfohlen, auf „Registrieren“ zu klicken, ein eigenes Konto zu erstellen und sich damit anzumelden. Falls Sie das in `sql/init.sql` integrierte initiale Administratorkonto benötigen, entnehmen Sie die Zugangsdaten diesem Skript und ändern Sie unbedingt vor der ersten Verwendung das Standardpasswort.
2. Das Hauptfenster zeigt links den Verzeichnisbaum und rechts den Dateibereich; die Symbolleiste bietet Upload, Download, neuer Ordner, Löschen, Umbenennen, Aktualisieren, Ansichtswechsel, Zurück und Suche.
3. Upload: Auf „Hochladen“ klicken, um eine oder mehrere Dateien auszuwählen, oder Dateien direkt in den Dateibereich ziehen (Ordner-Drag-and-Drop wird noch nicht unterstützt).
4. Download: Gewünschte Dateien markieren, auf „Herunterladen“ klicken und ein lokales Zielverzeichnis wählen.
5. Suche: Ein Stichwort in die Symbolleiste eingeben, um unscharf nach Dateinamen zu suchen; mit einem Klick auf das X-Symbol neben dem Suchfeld die Suche zurücksetzen und zur normalen Ansicht zurückkehren.
6. Die Statusleiste zeigt die Speichernutzung des aktuellen Kontos in Echtzeit an.

## Konfiguration

| Datei | Beschreibung |
| --- | --- |
| `config/database.properties` | MySQL-Verbindungsdaten, werden über einen relativen Pfad gelesen; die Anwendung muss aus dem Repository-Stammverzeichnis gestartet werden |
| `src/main/resources/hdfs.properties` | HDFS-Adresse, wird aus dem Classpath gelesen; Standard `hdfs://localhost:9000` |
| `sql/init.sql` | Datenbank-Initialisierungsskript (erstellt Datenbank, Tabellen und das integrierte Administratorkonto) |

## Projektstruktur

```
LapinekoDrive/
├── config/database.properties      # Datenbank-Verbindungskonfiguration
├── sql/init.sql                    # Datenbank-Initialisierungsskript
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # Einstiegspunkt CloudDriveApplication
    │   ├── view/                   # Swing-Oberfläche (Anmeldung, Registrierung, Hauptfenster)
    │   ├── controller/             # Fachlogik (Benutzer, Dateien)
    │   ├── dao/                    # Datenbankzugriff
    │   ├── model/                  # Datenmodelle (User, CloudFile)
    │   └── util/                   # Hilfsklassen (HDFS, Datenbank usw.)
    └── resources/
        ├── hdfs.properties         # HDFS-Konfiguration
        └── icons/                  # Oberflächen-Icons und Logo
```

## Bekannte Einschränkungen

- Anmeldung und Passwortänderung vergleichen Klartextpasswörter; Passwörter werden im Klartext in der Datenbank gespeichert. Nur für Tests in vertrauenswürdigen Umgebungen geeignet
- Das Repository enthält kein Maven/Gradle-Buildskript; das Kompilieren erfolgt manuell und die Abhängigkeits-JARs müssen selbst bereitgestellt werden. Automatisierte Tests sind nicht enthalten
- Drag-and-Drop-Upload von Ordnern, Dateiverschiebung, Freigabelinks und geräteübergreifende Synchronisation werden derzeit nicht unterstützt

## Mitwirken

Fehlermeldungen und Pull Requests sind willkommen. Ablauf und Richtlinien siehe [CONTRIBUTING.md](../../CONTRIBUTING.md).

## Lizenz

Dieses Projekt ist als Open Source unter der [Apache License 2.0](../../LICENSE) veröffentlicht. Details siehe [LICENSE](../../LICENSE)-Datei.
