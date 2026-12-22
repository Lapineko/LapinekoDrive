# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**基於 Java Swing + HDFS + MySQL 的輕量級桌面雲端硬碟應用**

**語言 / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## 簡介

LapinekoDrive 是一個基於 Java Swing 的桌面雲端硬碟（網盤）應用程式。檔案內容儲存在 HDFS（Hadoop 分散式檔案系統）中，使用者資訊與檔案中繼資料則儲存在 MySQL 資料庫中，適合個人或小型團隊在自有 Hadoop 環境上架設私有的檔案儲存與管理工具。

本專案以桌面用戶端形式執行，透過圖形化介面完成註冊登入、檔案上傳下載、目錄管理和檔案搜尋等操作。

## 功能特色

- **使用者帳戶**：支援註冊（使用者名稱、密碼、電子郵件、手機號碼）與登入；新使用者預設分配 5 GB 空間。`sql/init.sql` 會建立初始管理員帳號（10 GB），其使用者名稱與初始密碼見該腳本
- **檔案上傳**：支援多選檔案上傳與拖曳上傳，附進度對話框；上傳前檢查空間配額，同名檔案自動重新命名為 `name(1).ext` 形式
- **檔案下載**：勾選一個或多個檔案批次下載到本機目錄（不支援下載資料夾）
- **目錄管理**：新建資料夾、重新命名（目錄下子項目的路徑同步更新）、刪除（二次確認，刪除目錄時遞迴刪除其內容）
- **檔案搜尋**：依名稱關鍵字模糊搜尋目前使用者的全部檔案與目錄
- **瀏覽與視圖**：左側目錄樹、頂部路徑導覽與返回上一層；縮圖與清單兩種視圖，依副檔名顯示檔案類型圖示
- **空間統計**：狀態列顯示目前帳號的已用空間與總空間進度條

## 技術棧

| 元件 | 用途 |
| --- | --- |
| Java Swing | 桌面圖形化介面 |
| HDFS（Hadoop 3.x） | 檔案內容儲存，路徑形式如 `/user/<使用者名稱>/...` |
| MySQL 5.7+ | 儲存使用者資訊與檔案中繼資料 |
| JDBC（MySQL Connector/J 8.x） | 資料庫連線與存取 |

## 快速開始

### 環境需求

- JDK 8 或更高版本
- Hadoop 3.x，且 HDFS 服務已啟動（預設位址 `hdfs://localhost:9000`）
- MySQL 5.7 或更高版本
- 相依 jar 檔：Hadoop 用戶端 jar（如 hadoop-common、hadoop-hdfs-client 等）與 MySQL Connector/J 8.x。倉庫未內建這些相依套件，需自行準備

> 以上版本需求（含技術棧中的版本號）根據原始碼分析推斷，倉庫未提供相依套件清單，尚未在實際環境中驗證，僅作為建議參考，請依實際環境調整。

### 1. 複製倉庫

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. 初始化資料庫

```bash
mysql -u root -p < sql/init.sql
```

該腳本建立 `clouddrive` 資料庫及 `users`、`files` 兩張資料表，並建立初始管理員帳號（10 GB），其使用者名稱與初始密碼見腳本內容。**請在部署或首次登入前務必修改該帳號的預設密碼。**

### 3. 修改設定

- `config/database.properties`：填寫 `jdbc.url`、`jdbc.username`、`jdbc.password`
- `src/main/resources/hdfs.properties`：依實際環境修改 `hdfs.url`

### 4. 編譯

將準備好的相依 jar 放入 `lib/` 目錄，然後在倉庫根目錄執行（以下 bash 命令適用於 Git Bash / WSL / Linux / macOS）：

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. 執行

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> 編譯與執行命令為根據原始碼整理的參考命令，尚未在實際環境中驗證通過。請在倉庫根目錄下執行：程式按相對路徑讀取 `config/database.properties` 與圖示資源。Windows 下 classpath 分隔符號請使用 `;`，`mkdir`、`find` 等 bash 命令請改用你所用終端機的等效命令。

## 使用說明

1. 啟動後進入登入介面。建議點擊「註冊」建立你自己的帳號並使用該帳號登入；如需使用 `sql/init.sql` 內建的初始管理員帳號，請先查看該腳本取得憑證，並務必在首次使用前修改預設密碼。
2. 主介面左側為目錄樹，右側為檔案區域；頂部工具列提供上傳、下載、新建資料夾、刪除、重新命名、重新整理、視圖切換、返回上一層和搜尋。
3. 上傳：點擊「上傳」選擇一個或多個檔案，或直接將檔案拖入右側檔案區域（暫不支援拖曳資料夾）。
4. 下載：勾選檔案後點擊「下載」，選擇本機儲存目錄。
5. 搜尋：在工具列輸入關鍵字，依檔案名稱模糊搜尋；點擊清除按鈕返回瀏覽模式。
6. 狀態列即時顯示目前帳號的空間使用情況。

## 設定說明

| 檔案 | 說明 |
| --- | --- |
| `config/database.properties` | MySQL 連線資訊，程式以相對路徑讀取，需從倉庫根目錄執行 |
| `src/main/resources/hdfs.properties` | HDFS 位址，從 classpath 讀取，預設 `hdfs://localhost:9000` |
| `sql/init.sql` | 資料庫初始化腳本（建庫、建表、內建管理員帳號） |

## 專案結構

```
LapinekoDrive/
├── config/database.properties      # 資料庫連線設定
├── sql/init.sql                    # 資料庫初始化腳本
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # 程式進入點 CloudDriveApplication
    │   ├── view/                   # Swing 介面（登入、註冊、主介面）
    │   ├── controller/             # 商業邏輯（使用者、檔案）
    │   ├── dao/                    # 資料庫存取
    │   ├── model/                  # 資料模型（User、CloudFile）
    │   └── util/                   # HDFS、資料庫等工具類別
    └── resources/
        ├── hdfs.properties         # HDFS 設定
        └── icons/                  # 介面圖示與 Logo
```

## 已知限制

- 登入及修改密碼邏輯直接比對明文密碼，密碼以明文形式儲存於資料庫，僅適合在可信任環境中測試使用
- 倉庫未提供 Maven/Gradle 建構腳本，需手動編譯並自備相依 jar，亦不包含自動化測試
- 暫不支援資料夾拖曳上傳、檔案移動、分享連結及多端同步等功能

## 參與貢獻

歡迎透過 Issue 回報問題或提交 Pull Request，流程與規範見 [CONTRIBUTING.md](../../CONTRIBUTING.md)。

## 授權條款

本專案基於 [Apache License 2.0](../../LICENSE) 開源，詳情見 [LICENSE](../../LICENSE) 檔案。
