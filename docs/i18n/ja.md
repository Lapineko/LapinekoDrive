# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**Java Swing + HDFS + MySQL で構築した軽量デスクトップ・クラウドドライブ**

**言語 / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## 概要

LapinekoDrive は Java Swing で構築されたデスクトップ向けクラウドドライブアプリケーションです。ファイルの内容は HDFS（Hadoop 分散ファイルシステム）に保存され、ユーザー情報とファイルのメタデータは MySQL データベースに保存されます。自前の Hadoop 環境でプライベートなファイルストレージと管理ツールを運用したい個人や小規模チームに適しています。

本プロジェクトはデスクトップクライアントとして動作し、登録・ログイン、ファイルのアップロード／ダウンロード、ディレクトリ管理、ファイル検索などを GUI で行えます。

## 主な機能

- **ユーザーアカウント**: 登録（ユーザー名、パスワード、メールアドレス、電話番号）とログインに対応。新規ユーザーにはデフォルトで 5 GB の容量が割り当てられ、`sql/init.sql` には `admin`/`admin` アカウント（10 GB）が組み込まれています
- **ファイルのアップロード**: 複数ファイルの選択アップロードとドラッグ＆ドロップによるアップロードに対応し、進捗ダイアログを表示します。アップロード前に容量クォータをチェックし、同名ファイルは `name(1).ext` 形式に自動でリネームされます
- **ファイルのダウンロード**: チェックボックスで選択した 1 つ以上のファイルを、ローカルのディレクトリへ一括ダウンロードできます（フォルダーのダウンロードは不可）
- **ディレクトリ管理**: フォルダーの新規作成、リネーム（配下の項目のパスも連動して更新）、削除（確認ダイアログ付き。ディレクトリを削除すると内容も再帰的に削除）
- **ファイル検索**: 名前のキーワードによるあいまい検索で、現在のユーザーの全ファイルとディレクトリを対象に検索します
- **閲覧とビュー**: 左側のディレクトリツリー、上部のパスナビゲーションと「一つ上へ」ボタン。サムネイル表示とリスト表示を切り替えでき、拡張子に応じたファイル種類のアイコンが表示されます
- **容量の表示**: ステータスバーに、現在のアカウントの使用量と総容量のプログレスバーが表示されます

## 技術スタック

| コンポーネント | 用途 |
| --- | --- |
| Java Swing | デスクトップ GUI |
| HDFS（Hadoop 3.x） | ファイル内容の保存。パスは `/user/<ユーザー名>/...` 形式 |
| MySQL 5.7+ | ユーザー情報とファイルメタデータの保存 |
| JDBC（MySQL Connector/J 8.x） | データベース接続・アクセス |

## クイックスタート

### 動作要件

- JDK 8 以上
- Hadoop 3.x（HDFS サービスが起動していること。デフォルトアドレス `hdfs://localhost:9000`）
- MySQL 5.7 以上
- 依存 JAR: Hadoop クライアント JAR（hadoop-common、hadoop-hdfs-client など）と MySQL Connector/J 8.x。これらはリポジトリに同梱されていないため、別途用意してください

### 1. リポジトリをクローン

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. データベースを初期化

```bash
mysql -u root -p < sql/init.sql
```

このスクリプトは `clouddrive` データベースと `users`、`files` の 2 つのテーブルを作成し、デフォルトの管理者アカウント `admin`/`admin` を登録します。

### 3. 設定を変更

- `config/database.properties`: `jdbc.url`、`jdbc.username`、`jdbc.password` を記入
- `src/main/resources/hdfs.properties`: 環境に合わせて `hdfs.url` を変更

### 4. コンパイル

用意した依存 JAR を `lib/` ディレクトリに配置し、リポジトリのルートで以下を実行します:

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. 実行

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> リポジトリのルートディレクトリで実行してください。プログラムは `config/database.properties` とアイコンリソースを相対パスで読み込みます。Windows ではクラスパスの区切り文字に `;` を使用してください。

## 使い方

1. 起動するとログイン画面が表示されます。`admin`/`admin` でログインするか、「登録」をクリックして新しいアカウントを作成します。
2. メイン画面は左側がディレクトリツリー、右側がファイル表示エリアです。上部のツールバーに、アップロード、ダウンロード、フォルダー新規作成、削除、リネーム、更新、表示切替、「一つ上へ」、検索があります。
3. アップロード: 「アップロード」をクリックして 1 つ以上のファイルを選択するか、ファイルを右側のエリアに直接ドラッグします（フォルダーのドラッグ＆ドロップは未対応です）。
4. ダウンロード: ファイルにチェックを入れて「ダウンロード」をクリックし、ローカルの保存先ディレクトリを選択します。
5. 検索: ツールバーにキーワードを入力するとファイル名であいまい検索します。クリアボタンで閲覧モードに戻ります。
6. ステータスバーに現在のアカウントの容量使用状況がリアルタイムで表示されます。

## 設定について

| ファイル | 説明 |
| --- | --- |
| `config/database.properties` | MySQL の接続情報。相対パスで読み込むため、リポジトリのルートから起動する必要があります |
| `src/main/resources/hdfs.properties` | HDFS のアドレス。クラスパスから読み込み、デフォルトは `hdfs://localhost:9000` |
| `sql/init.sql` | データベース初期化スクリプト（データベース・テーブル作成、管理者アカウントの登録） |

## プロジェクト構成

```
LapinekoDrive/
├── config/database.properties      # データベース接続設定
├── sql/init.sql                    # データベース初期化スクリプト
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # エントリーポイント CloudDriveApplication
    │   ├── view/                   # Swing 画面（ログイン、登録、メイン画面）
    │   ├── controller/             # ビジネスロジック（ユーザー、ファイル）
    │   ├── dao/                    # データベースアクセス
    │   ├── model/                  # データモデル（User、CloudFile）
    │   └── util/                   # ユーティリティ（HDFS、データベースなど）
    └── resources/
        ├── hdfs.properties         # HDFS 設定
        └── icons/                  # 画面アイコンとロゴ
```

## 既知の制限事項

- ログインおよびパスワード変更の処理は平文のパスワードを直接比較しており、パスワードはデータベースに平文で保存されます。信頼できる環境でのテスト利用に限ってください
- リポジトリには Maven/Gradle のビルドスクリプトがなく、手動でコンパイルし依存 JAR を自分で用意する必要があります。自動テストも含まれていません
- フォルダーのドラッグ＆ドロップアップロード、ファイルの移動、共有リンク、複数端末間の同期には未対応です

## コントリビューション

Issue による不具合報告や Pull Request を歓迎します。手順と規約は [CONTRIBUTING.md](../../CONTRIBUTING.md) をご覧ください。

## ライセンス

本プロジェクトは [Apache License 2.0](../../LICENSE) の下でオープンソースとして公開されています。詳細は [LICENSE](../../LICENSE) ファイルをご覧ください。
