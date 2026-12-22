# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**Java Swing + HDFS + MySQL로 만든 가벼운 데스크톱 클라우드 드라이브**

**언어 / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## 소개

LapinekoDrive는 Java Swing 기반의 데스크톱 클라우드 드라이브 애플리케이션입니다. 파일 내용은 HDFS(Hadoop 분산 파일 시스템)에 저장되고, 사용자 정보와 파일 메타데이터는 MySQL 데이터베이스에 저장됩니다. 자체 Hadoop 환경에서 개인 또는 소규모 팀이 사용할 사설 파일 저장·관리 도구를 구축하려는 경우에 적합합니다.

이 프로젝트는 데스크톱 클라이언트로 실행되며, 그래픽 인터페이스를 통해 회원가입·로그인, 파일 업로드·다운로드, 디렉터리 관리, 파일 검색 등을 수행할 수 있습니다.

## 주요 기능

- **사용자 계정**: 회원가입(이름, 비밀번호, 이메일, 전화번호) 및 로그인 지원. 신규 사용자에게 기본 5GB 공간을 할당합니다. 또한 `sql/init.sql`에는 초기 관리자 계정(10GB)이 포함되어 있으며, 해당 계정의 이름과 초기 비밀번호는 스크립트에 명시되어 있습니다
- **파일 업로드**: 여러 파일 선택 업로드와 드래그 앤 드롭 업로드를 지원하며 진행률 대화 상자를 표시합니다. 업로드 전 공간 할당량을 확인하고, 이름이 겹치면 `name(1).ext` 형식으로 자동 변경됩니다
- **파일 다운로드**: 체크박스로 선택한 하나 이상의 파일을 로컬 디렉터리에 일괄 다운로드합니다(폴더 다운로드는 지원하지 않음)
- **디렉터리 관리**: 폴더 만들기, 이름 바꾸기(하위 항목의 경로도 함께 갱신), 삭제(확인 후 실행하며, 디렉터리 삭제 시 내용을 재귀적으로 삭제)
- **파일 검색**: 이름 키워드로 현재 사용자의 모든 파일과 디렉터리를 퍼지 검색합니다
- **탐색 및 보기**: 왼쪽 디렉터리 트리, 상단 경로 탐색 및 뒤로 가기 버튼. 썸네일 보기와 목록 보기를 전환할 수 있으며 확장자에 따라 파일 형식 아이콘이 표시됩니다
- **공간 사용량**: 상태 표시줄에 현재 계정의 사용 공간 대비 전체 공간 진행률 표시줄이 나타납니다

## 기술 스택

| 구성 요소 | 용도 |
| --- | --- |
| Java Swing | 데스크톱 그래픽 인터페이스 |
| HDFS(Hadoop 3.x) | 파일 내용 저장. 경로 형식은 `/user/<사용자 이름>/...` |
| MySQL 5.7+ | 사용자 정보와 파일 메타데이터 저장 |
| JDBC(MySQL Connector/J 8.x) | 데이터베이스 연결 및 접근 |

## 빠른 시작

### 요구 사항

- JDK 8 이상
- Hadoop 3.x 및 실행 중인 HDFS 서비스(기본 주소 `hdfs://localhost:9000`)
- MySQL 5.7 이상
- 의존성 JAR: Hadoop 클라이언트 JAR(hadoop-common, hadoop-hdfs-client 등)과 MySQL Connector/J 8.x. 저장소에 포함되어 있지 않으므로 직접 준비해야 합니다

> 위의 버전 요구 사항(기술 스택의 버전 번호 포함)은 소스 코드 분석에서 추정한 것으로, 저장소에 의존성 목록이 없고 실제 환경에서 검증되지 않았습니다. 권장 사항으로 참고하여 실제 환경에 맞게 조정하십시오.

### 1. 저장소 클론

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. 데이터베이스 초기화

```bash
mysql -u root -p < sql/init.sql
```

이 스크립트는 `clouddrive` 데이터베이스와 `users`, `files` 두 테이블을 생성하고 초기 관리자 계정(10GB)을 추가합니다. 해당 계정의 이름과 초기 비밀번호는 스크립트에 명시되어 있습니다. **배포 또는 첫 로그인 전에 반드시 이 계정의 기본 비밀번호를 변경하십시오.**

### 3. 설정 수정

- `config/database.properties`: `jdbc.url`, `jdbc.username`, `jdbc.password` 입력
- `src/main/resources/hdfs.properties`: 환경에 맞게 `hdfs.url` 수정

### 4. 컴파일

준비한 의존성 JAR을 `lib/` 디렉터리에 넣고, 저장소 루트에서 다음을 실행합니다(이 bash 명령은 Git Bash / WSL / Linux / macOS에서 사용할 수 있습니다):

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. 실행

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> 컴파일 및 실행 명령은 소스 코드에서 정리한 참고용 명령이며 실제 환경에서 검증되지 않았습니다. 저장소 루트 디렉터리에서 실행해야 합니다. 프로그램이 상대 경로로 `config/database.properties`와 아이콘 리소스를 읽기 때문입니다. Windows에서는 클래스패스 구분자로 `;`를 사용하고, `mkdir`, `find` 같은 bash 명령은 사용 중인 터미널의 해당 명령으로 바꾸십시오.

## 사용 방법

1. 시작하면 로그인 창이 나타납니다. “회원가입”을 눌러 직접 계정을 만든 후 그 계정으로 로그인하는 것을 권장합니다. `sql/init.sql`에 포함된 초기 관리자 계정을 사용해야 한다면 스크립트에서 자격 증명을 확인하고, 처음 사용하기 전에 반드시 기본 비밀번호를 변경하십시오.
2. 메인 창은 왼쪽에 디렉터리 트리, 오른쪽에 파일 영역이 표시되며, 상단 도구 모음에 업로드, 다운로드, 새 폴더, 삭제, 이름 바꾸기, 새로 고침, 보기 전환, 뒤로 가기, 검색이 있습니다.
3. 업로드: “업로드”를 눌러 하나 이상의 파일을 선택하거나, 파일을 오른쪽 파일 영역으로 바로 끌어다 놓습니다(폴더 드래그 앤 드롭은 아직 지원하지 않음).
4. 다운로드: 원하는 파일에 체크한 후 “다운로드”를 누르고 로컬 저장 디렉터리를 선택합니다.
5. 검색: 도구 모음에 키워드를 입력하면 파일 이름으로 퍼지 검색하며, 검색 지우기 버튼(X 아이콘)으로 검색을 초기화하고 일반 보기로 돌아갑니다.
6. 상태 표시줄에 현재 계정의 공간 사용량이 실시간으로 표시됩니다.

## 설정 설명

| 파일 | 설명 |
| --- | --- |
| `config/database.properties` | MySQL 연결 정보. 상대 경로로 읽으므로 저장소 루트에서 실행해야 합니다 |
| `src/main/resources/hdfs.properties` | HDFS 주소. 클래스패스에서 읽으며 기본값은 `hdfs://localhost:9000`입니다 |
| `sql/init.sql` | 데이터베이스 초기화 스크립트(데이터베이스·테이블 생성, 기본 관리자 계정 추가) |

## 프로젝트 구조

```
LapinekoDrive/
├── config/database.properties      # 데이터베이스 연결 설정
├── sql/init.sql                    # 데이터베이스 초기화 스크립트
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # 진입점 CloudDriveApplication
    │   ├── view/                   # Swing 화면(로그인, 회원가입, 메인 창)
    │   ├── controller/             # 비즈니스 로직(사용자, 파일)
    │   ├── dao/                    # 데이터베이스 접근
    │   ├── model/                  # 데이터 모델(User, CloudFile)
    │   └── util/                   # 유틸리티(HDFS, 데이터베이스 등)
    └── resources/
        ├── hdfs.properties         # HDFS 설정
        └── icons/                  # 인터페이스 아이콘 및 로고
```

## 알려진 제한 사항

- 로그인 및 비밀번호 변경 로직이 평문 비밀번호를 직접 비교하며, 비밀번호가 데이터베이스에 평문으로 저장됩니다. 신뢰할 수 있는 환경에서 테스트 용도로만 사용하십시오
- 저장소에 Maven/Gradle 빌드 스크립트가 없어 수동으로 컴파일하고 의존성 JAR을 직접 준비해야 하며, 자동화 테스트도 포함되어 있지 않습니다
- 폴더 드래그 앤 드롭 업로드, 파일 이동, 공유 링크, 여러 기기 간 동기화는 아직 지원하지 않습니다

## 기여

Issue로 문제를 보고하거나 Pull Request를 보내 주시기 바랍니다. 절차와 규정은 [CONTRIBUTING.md](../../CONTRIBUTING.md)를 참고하십시오.

## 라이선스

이 프로젝트는 [Apache License 2.0](../../LICENSE)에 따라 오픈 소스로 공개됩니다. 자세한 내용은 [LICENSE](../../LICENSE) 파일을 참조하십시오.
