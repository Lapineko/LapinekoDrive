# LapinekoDrive - 云端存储解决方案

<div align="center">
  
<img src="src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="150" height="150" style="border-radius: 50%; object-fit: cover;">

**轻量级、易用的私有云存储系统**

[中文](#zh-cn) | [English](#en) | [Français](#fr)

</div>

---

<a id="zh-cn"></a>
## [中文] LapinekoDrive - 云端存储解决方案

LapinekoDrive 是一个基于 Java Swing 和 HDFS 的轻量级云存储系统，为用户提供文件上传、下载、共享和管理功能，帮助个人和小型团队轻松管理和共享数据。

### 主要功能

- 📁 文件上传与下载：支持各种类型文件的上传与下载
- 🗂️ 文件管理：创建文件夹、重命名、删除、移动文件
- 🔍 文件搜索：快速查找您需要的文件
- 👥 用户管理：注册、登录和个人信息管理
- 💾 基于 HDFS 的可靠存储：利用 Hadoop 分布式文件系统提供可靠存储
- 🖥️ 友好的图形用户界面：直观易用的操作界面

### 技术栈

- Java Swing：构建桌面图形界面
- HDFS (Hadoop 分布式文件系统)：提供文件存储功能
- MySQL：存储用户信息和文件元数据
- JDBC：数据库连接

### 快速开始

#### 系统要求
- Java JDK 8 或更高版本
- Hadoop 3.x (单节点或集群)
- MySQL 5.7 或更高版本

#### 安装步骤

1. 克隆此仓库
   ```
   git clone https://github.com/Lapineko/LapinekoDrive.git
   ```

2. 配置数据库
   - 使用 `sql/init.sql` 创建必要的数据库和表
   - 在 `config/database.properties` 中更新数据库连接信息

3. 配置 HDFS
   - 确保 Hadoop/HDFS 服务正在运行
   - 在 `src/main/resources/hdfs.properties` 中更新 HDFS URL

4. 构建并运行应用
   ```
   cd LapinekoDrive
   javac -cp .:/path/to/hadoop/libs/* src/main/java/com/clouddrive/main/CloudDriveApplication.java
   java -cp .:/path/to/hadoop/libs/* com.clouddrive.main.CloudDriveApplication
   ```

### 许可证

本项目采用 [Apache License 2.0](LICENSE) 许可证。

---

<a id="en"></a>
## [English] LapinekoDrive - Cloud Storage Solution

LapinekoDrive is a lightweight cloud storage system based on Java Swing and HDFS, providing file upload, download, sharing, and management capabilities to help individuals and small teams easily manage and share data.

### Key Features

- 📁 File Upload & Download: Support for various file types
- 🗂️ File Management: Create folders, rename, delete, and move files
- 🔍 File Search: Quickly find the files you need
- 👥 User Management: Register, login, and manage personal information
- 💾 HDFS-based Reliable Storage: Leverage Hadoop Distributed File System for reliable storage
- 🖥️ Friendly GUI: Intuitive and easy-to-use interface

### Technology Stack

- Java Swing: Building desktop graphical interface
- HDFS (Hadoop Distributed File System): File storage functionality
- MySQL: Storing user information and file metadata
- JDBC: Database connectivity

### Quick Start

#### System Requirements
- Java JDK 8 or higher
- Hadoop 3.x (single node or cluster)
- MySQL 5.7 or higher

#### Installation Steps

1. Clone this repository
   ```
   git clone https://github.com/Lapineko/LapinekoDrive.git
   ```

2. Configure Database
   - Use `sql/init.sql` to create necessary database and tables
   - Update database connection information in `config/database.properties`

3. Configure HDFS
   - Ensure Hadoop/HDFS services are running
   - Update HDFS URL in `src/main/resources/hdfs.properties`

4. Build and Run the Application
   ```
   cd LapinekoDrive
   javac -cp .:/path/to/hadoop/libs/* src/main/java/com/clouddrive/main/CloudDriveApplication.java
   java -cp .:/path/to/hadoop/libs/* com.clouddrive.main.CloudDriveApplication
   ```

### License

This project is licensed under the [Apache License 2.0](LICENSE).

---

<a id="fr"></a>
## [Français] LapinekoDrive - Solution de Stockage en Nuage

LapinekoDrive est un système de stockage en nuage léger basé sur Java Swing et HDFS, offrant des fonctionnalités de téléchargement, de téléversement, de partage et de gestion de fichiers pour aider les individus et les petites équipes à gérer et partager facilement leurs données.

### Fonctionnalités Principales

- 📁 Téléversement et Téléchargement de Fichiers : Prise en charge de divers types de fichiers
- 🗂️ Gestion de Fichiers : Créer des dossiers, renommer, supprimer et déplacer des fichiers
- 🔍 Recherche de Fichiers : Trouvez rapidement les fichiers dont vous avez besoin
- 👥 Gestion des Utilisateurs : Inscription, connexion et gestion des informations personnelles
- 💾 Stockage Fiable basé sur HDFS : Utilisation du système de fichiers distribué Hadoop
- 🖥️ Interface Graphique Conviviale : Interface intuitive et facile à utiliser

### Stack Technologique

- Java Swing : Construction d'interface graphique de bureau
- HDFS (Système de Fichiers Distribué Hadoop) : Fonctionnalité de stockage de fichiers
- MySQL : Stockage des informations utilisateur et des métadonnées de fichiers
- JDBC : Connectivité à la base de données

### Démarrage Rapide

#### Exigences Système
- Java JDK 8 ou supérieur
- Hadoop 3.x (nœud unique ou cluster)
- MySQL 5.7 ou supérieur

#### Étapes d'Installation

1. Cloner ce dépôt
   ```
   git clone https://github.com/Lapineko/LapinekoDrive.git
   ```

2. Configurer la Base de Données
   - Utilisez `sql/init.sql` pour créer la base de données et les tables nécessaires
   - Mettez à jour les informations de connexion à la base de données dans `config/database.properties`

3. Configurer HDFS
   - Assurez-vous que les services Hadoop/HDFS sont en cours d'exécution
   - Mettez à jour l'URL HDFS dans `src/main/resources/hdfs.properties`

4. Compiler et Exécuter l'Application
   ```
   cd LapinekoDrive
   javac -cp .:/path/to/hadoop/libs/* src/main/java/com/clouddrive/main/CloudDriveApplication.java
   java -cp .:/path/to/hadoop/libs/* com.clouddrive.main.CloudDriveApplication
   ```

### Licence

Ce projet est sous licence [Apache License 2.0](LICENSE). 