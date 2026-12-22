# LapinekoDrive

<div align="center">
<img src="src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**基于 Java Swing + HDFS + MySQL 的轻量级桌面云盘应用**

**语言 / Language:** [简体中文](README.md) | [正體中文](docs/i18n/zh-TW.md) | [English](docs/i18n/en.md) | [Français](docs/i18n/fr.md) | [Deutsch](docs/i18n/de.md) | [日本語](docs/i18n/ja.md) | [Español](docs/i18n/es.md) | [한국어](docs/i18n/ko.md)

## 简介

LapinekoDrive 是一个基于 Java Swing 的桌面云盘（网盘）应用。文件内容存储在 HDFS（Hadoop 分布式文件系统）中，用户信息与文件元数据存储在 MySQL 数据库中，适合个人或小型团队在自有 Hadoop 环境上搭建私有的文件存储与管理工具。

本项目以桌面客户端形式运行，通过图形界面完成注册登录、文件上传下载、目录管理和文件搜索等操作。

## 功能特性

- **用户账户**：支持注册（用户名、密码、邮箱、手机号）与登录；新用户默认分配 5 GB 空间。`sql/init.sql` 会创建初始管理员账号（10 GB），其用户名与初始密码见该脚本
- **文件上传**：支持多选文件上传与拖拽上传，带进度对话框；上传前检查空间配额，同名文件自动重命名为 `name(1).ext` 形式
- **文件下载**：勾选一个或多个文件批量下载到本地目录（不支持下载文件夹）
- **目录管理**：新建文件夹、重命名（目录下子项路径同步更新）、删除（二次确认，删除目录时递归删除其内容）
- **文件搜索**：按名称关键字模糊搜索当前用户的全部文件与目录
- **浏览与视图**：左侧目录树、顶部路径导航与返回上一级；缩略图与列表两种视图，按扩展名显示文件类型图标
- **空间统计**：状态栏显示当前账号的已用空间与总空间进度条

## 技术栈

| 组件 | 用途 |
| --- | --- |
| Java Swing | 桌面图形界面 |
| HDFS（Hadoop 3.x） | 文件内容存储，路径形如 `/user/<用户名>/...` |
| MySQL 5.7+ | 存储用户信息与文件元数据 |
| JDBC（MySQL Connector/J 8.x） | 数据库连接与访问 |

## 快速开始

### 环境要求

- JDK 8 或更高版本
- Hadoop 3.x，且 HDFS 服务已启动（默认地址 `hdfs://localhost:9000`）
- MySQL 5.7 或更高版本
- 依赖 jar 包：Hadoop 客户端 jar（如 hadoop-common、hadoop-hdfs-client 等）与 MySQL Connector/J 8.x。仓库未内置这些依赖，需自行准备

> 以上版本要求（含技术栈中的版本号）根据源码分析推断，仓库未提供依赖清单，尚未在实际环境中验证，仅作为建议参考，请按实际环境调整。

### 1. 克隆仓库

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

该脚本创建 `clouddrive` 数据库及 `users`、`files` 两张表，并创建初始管理员账号（10 GB），其用户名与初始密码见脚本内容。**请在部署或首次登录前务必修改该账号的默认密码。**

### 3. 修改配置

- `config/database.properties`：填写 `jdbc.url`、`jdbc.username`、`jdbc.password`
- `src/main/resources/hdfs.properties`：按实际环境修改 `hdfs.url`

### 4. 编译

将准备好的依赖 jar 放入 `lib/` 目录，然后在仓库根目录执行（以下 bash 命令适用于 Git Bash / WSL / Linux / macOS）：

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. 运行

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> 编译与运行命令为根据源码整理的参考命令，尚未在实际环境中验证通过。请在仓库根目录下运行：程序按相对路径读取 `config/database.properties` 和图标资源。Windows 下 classpath 分隔符请使用 `;`，`mkdir`、`find` 等 bash 命令请改用你所用终端的等效命令。

## 使用说明

1. 启动后进入登录界面。建议点击“注册”创建你自己的账号并使用该账号登录；如需使用 `sql/init.sql` 内置的初始管理员账号，请先查看该脚本获取凭据，并务必在首次使用前修改默认密码。
2. 主界面左侧为目录树，右侧为文件区域；顶部工具栏提供上传、下载、新建文件夹、删除、重命名、刷新、视图切换、返回上一级和搜索。
3. 上传：点击“上传”选择一个或多个文件，或直接将文件拖入右侧文件区域（暂不支持拖拽文件夹）。
4. 下载：勾选文件后点击“下载”，选择本地保存目录。
5. 搜索：在工具栏输入关键词，按文件名模糊搜索；点击清除按钮返回浏览模式。
6. 状态栏实时显示当前账号的空间使用情况。

## 配置说明

| 文件 | 说明 |
| --- | --- |
| `config/database.properties` | MySQL 连接信息，程序以相对路径读取，需从仓库根目录运行 |
| `src/main/resources/hdfs.properties` | HDFS 地址，从 classpath 读取，默认 `hdfs://localhost:9000` |
| `sql/init.sql` | 数据库初始化脚本（建库、建表、内置管理员账号） |

## 项目结构

```
LapinekoDrive/
├── config/database.properties      # 数据库连接配置
├── sql/init.sql                    # 数据库初始化脚本
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # 程序入口 CloudDriveApplication
    │   ├── view/                   # Swing 界面（登录、注册、主界面）
    │   ├── controller/             # 业务逻辑（用户、文件）
    │   ├── dao/                    # 数据库访问
    │   ├── model/                  # 数据模型（User、CloudFile）
    │   └── util/                   # HDFS、数据库等工具类
    └── resources/
        ├── hdfs.properties         # HDFS 配置
        └── icons/                  # 界面图标与 Logo
```

## 已知限制

- 登录及修改密码逻辑直接比较明文密码，密码以明文形式存储于数据库，仅适合在可信环境中测试使用
- 仓库未提供 Maven/Gradle 构建脚本，需手动编译并自备依赖 jar，亦不包含自动化测试
- 暂不支持文件夹拖拽上传、文件移动、共享外链及多端同步等功能

## 参与贡献

欢迎通过 Issue 反馈问题或提交 Pull Request，流程与规范见 [CONTRIBUTING.md](CONTRIBUTING.md)。

## 许可证

本项目基于 [Apache License 2.0](LICENSE) 开源，详情见 [LICENSE](LICENSE) 文件。
