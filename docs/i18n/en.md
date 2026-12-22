# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**A lightweight desktop cloud drive built with Java Swing + HDFS + MySQL**

**Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## About

LapinekoDrive is a desktop cloud drive application built with Java Swing. File contents are stored in HDFS (Hadoop Distributed File System), while user accounts and file metadata are stored in a MySQL database. It is intended for individuals or small teams who want to run private file storage and management on their own Hadoop environment.

The project runs as a desktop client and provides a graphical interface for registration and login, file upload and download, directory management, and file search.

## Features

- **User accounts**: registration (username, password, email, phone number) and login; new users receive 5 GB of quota by default. `sql/init.sql` also creates an initial administrator account (10 GB); its username and initial password can be found in that script
- **File upload**: multi-select upload and drag-and-drop upload with a progress dialog; quota is checked before upload, and name conflicts are resolved automatically as `name(1).ext`
- **File download**: select one or more files with checkboxes and download them in batch to a local directory (folders cannot be downloaded)
- **Directory management**: create folders, rename (child paths are updated accordingly), and delete (with confirmation; deleting a directory removes its contents recursively)
- **File search**: fuzzy search across all of the current user's files and directories by name keyword
- **Browsing and views**: directory tree on the left, path navigation and a back button on top; thumbnail and list views with file-type icons based on the extension
- **Quota usage**: the status bar shows a progress bar of used vs. total space for the current account

## Tech Stack

| Component | Purpose |
| --- | --- |
| Java Swing | Desktop graphical interface |
| HDFS (Hadoop 3.x) | File content storage, with paths like `/user/<username>/...` |
| MySQL 5.7+ | Stores user accounts and file metadata |
| JDBC (MySQL Connector/J 8.x) | Database connectivity |

## Quick Start

### Prerequisites

- JDK 8 or later
- Hadoop 3.x with the HDFS service running (default address `hdfs://localhost:9000`)
- MySQL 5.7 or later
- Dependency JARs: Hadoop client JARs (e.g. hadoop-common, hadoop-hdfs-client) and MySQL Connector/J 8.x. These are not bundled in the repository and must be obtained separately

> The version requirements above (including the version numbers in the tech stack) are inferred from source code analysis; the repository provides no dependency manifest, and they have not been verified in a real environment. Treat them as suggestions and adjust them to your environment.

### 1. Clone the repository

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. Initialize the database

```bash
mysql -u root -p < sql/init.sql
```

This script creates the `clouddrive` database and the `users` and `files` tables, and inserts an initial administrator account (10 GB); its username and initial password can be found in the script. **Be sure to change this account's default password before deploying or logging in for the first time.**

### 3. Edit the configuration

- `config/database.properties`: set `jdbc.url`, `jdbc.username`, and `jdbc.password`
- `src/main/resources/hdfs.properties`: adjust `hdfs.url` for your environment

### 4. Compile

Place the dependency JARs into a `lib/` directory, then run the following from the repository root (these bash commands apply to Git Bash / WSL / Linux / macOS):

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. Run

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> The compile and run commands are reference commands derived from the source code and have not been verified in a real environment. Run the application from the repository root: it reads `config/database.properties` and the icon resources via relative paths. On Windows, use `;` as the classpath separator, and replace bash commands such as `mkdir` and `find` with the equivalents of your terminal.

## Usage

1. On startup the login window appears. It is recommended to click "Register" to create your own account and sign in with it. If you need the initial administrator account built into `sql/init.sql`, look up its credentials in that script and be sure to change the default password before first use.
2. The main window shows a directory tree on the left and the file area on the right; the toolbar provides upload, download, new folder, delete, rename, refresh, view toggle, back, and search.
3. Upload: click "Upload" to pick one or more files, or drag files directly into the file area (dragging folders is not supported yet).
4. Download: check the files you want and click "Download", then choose a local target directory.
5. Search: type a keyword in the toolbar to fuzzy-search by file name; click the clear button to return to browsing mode.
6. The status bar shows the current account's space usage in real time.

## Configuration

| File | Description |
| --- | --- |
| `config/database.properties` | MySQL connection settings, read via a relative path; the app must be started from the repository root |
| `src/main/resources/hdfs.properties` | HDFS address, read from the classpath; defaults to `hdfs://localhost:9000` |
| `sql/init.sql` | Database initialization script (creates the database, tables, and the built-in initial administrator account) |

## Project Structure

```
LapinekoDrive/
├── config/database.properties      # Database connection settings
├── sql/init.sql                    # Database initialization script
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # Entry point CloudDriveApplication
    │   ├── view/                   # Swing UI (login, register, main window)
    │   ├── controller/             # Business logic (users, files)
    │   ├── dao/                    # Database access
    │   ├── model/                  # Data models (User, CloudFile)
    │   └── util/                   # Utilities (HDFS, database, etc.)
    └── resources/
        ├── hdfs.properties         # HDFS configuration
        └── icons/                  # UI icons and logo
```

## Known Limitations

- Login and password changes compare plaintext passwords, and passwords are stored in the database in plaintext; use only in trusted environments for testing
- The repository provides no Maven/Gradle build script, so compilation is manual and dependency JARs must be supplied by the user; no automated tests are included
- Drag-and-drop upload of folders, file moving, share links, and multi-device sync are not supported yet

## Contributing

Feel free to open an Issue to report problems or submit a Pull Request. See [CONTRIBUTING.md](../../CONTRIBUTING.md) for the workflow and guidelines.

## License

This project is open-sourced under the [Apache License 2.0](../../LICENSE). See the [LICENSE](../../LICENSE) file for details.
