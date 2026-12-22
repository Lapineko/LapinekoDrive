# LapinekoDrive

<div align="center">
<img src="../../src/main/resources/icons/logo.png" alt="LapinekoDrive Logo" width="120">
</div>

<p align="center">
  <img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="License: Apache-2.0">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java: 8+">
  <img src="https://img.shields.io/badge/Storage-HDFS-lightgrey.svg" alt="Storage: HDFS">
</p>

**Una unidad en la nube ligera de escritorio, creada con Java Swing + HDFS + MySQL**

**Idioma / Language:** [简体中文](../../README.md) | [正體中文](zh-TW.md) | [English](en.md) | [Français](fr.md) | [Deutsch](de.md) | [日本語](ja.md) | [Español](es.md) | [한국어](ko.md)

## Acerca de

LapinekoDrive es una aplicación de unidad en la nube de escritorio desarrollada con Java Swing. El contenido de los archivos se almacena en HDFS (Hadoop Distributed File System), mientras que las cuentas de usuario y los metadatos de los archivos se guardan en una base de datos MySQL. Está dirigida a personas y pequeños equipos que quieren disponer de almacenamiento y gestión de archivos privada sobre su propio entorno Hadoop.

El proyecto se ejecuta como cliente de escritorio y ofrece una interfaz gráfica para el registro y el inicio de sesión, la subida y descarga de archivos, la gestión de directorios y la búsqueda de archivos.

## Características

- **Cuentas de usuario**: registro (nombre de usuario, contraseña, correo electrónico, número de teléfono) e inicio de sesión; los usuarios nuevos reciben 5 GB de cuota de forma predeterminada. `sql/init.sql` también crea una cuenta de administrador inicial (10 GB); su nombre de usuario y su contraseña inicial están indicados en ese script
- **Subida de archivos**: selección múltiple y arrastrar y soltar con diálogo de progreso; se comprueba la cuota antes de subir y los conflictos de nombre se resuelven automáticamente con el formato `name(1).ext`
- **Descarga de archivos**: seleccione uno o varios archivos mediante las casillas de verificación y descárguelos en lote a un directorio local (no se pueden descargar carpetas)
- **Gestión de directorios**: crear carpetas, renombrar (las rutas de los elementos hijos se actualizan) y eliminar (con confirmación; al eliminar un directorio se borra su contenido de forma recursiva)
- **Búsqueda de archivos**: búsqueda aproximada por palabra clave sobre el nombre, en todos los archivos y directorios del usuario actual
- **Navegación y vistas**: árbol de directorios a la izquierda, navegación por ruta y botón de volver arriba; vistas de miniaturas y de lista, con iconos de tipo de archivo según la extensión
- **Control de espacio**: la barra de estado muestra una barra de progreso del espacio usado frente al espacio total de la cuenta actual

## Tecnologías

| Componente | Finalidad |
| --- | --- |
| Java Swing | Interfaz gráfica de escritorio |
| HDFS (Hadoop 3.x) | Almacenamiento del contenido de los archivos, con rutas como `/user/<nombre de usuario>/...` |
| MySQL 5.7+ | Almacena las cuentas de usuario y los metadatos de los archivos |
| JDBC (MySQL Connector/J 8.x) | Conexión y acceso a la base de datos |

## Inicio rápido

### Requisitos

- JDK 8 o superior
- Hadoop 3.x con el servicio HDFS en ejecución (dirección predeterminada `hdfs://localhost:9000`)
- MySQL 5.7 o superior
- JAR de dependencias: JAR de cliente de Hadoop (por ej. hadoop-common, hadoop-hdfs-client) y MySQL Connector/J 8.x. El repositorio no los incluye y deben obtenerse por separado

> Los requisitos de versión anteriores (incluidos los números de versión de la sección de tecnologías) se deducen del análisis del código fuente; el repositorio no incluye un manifiesto de dependencias y no se han verificado en un entorno real. Tómelos como sugerencias y adáptelos a su entorno.

### 1. Clonar el repositorio

```bash
git clone https://github.com/Lapineko/LapinekoDrive.git
cd LapinekoDrive
```

### 2. Inicializar la base de datos

```bash
mysql -u root -p < sql/init.sql
```

Este script crea la base de datos `clouddrive` y las tablas `users` y `files`, e inserta una cuenta de administrador inicial (10 GB). El nombre de usuario y la contraseña inicial de esta cuenta están indicados en el script. **Asegúrese de cambiar la contraseña predeterminada de esta cuenta antes de desplegar la aplicación o de iniciar sesión por primera vez.**

### 3. Editar la configuración

- `config/database.properties`: indique `jdbc.url`, `jdbc.username` y `jdbc.password`
- `src/main/resources/hdfs.properties`: ajuste `hdfs.url` a su entorno

### 4. Compilar

Coloque los JAR de dependencias en un directorio `lib/` y ejecute lo siguiente desde la raíz del repositorio (estos comandos bash son válidos en Git Bash / WSL / Linux / macOS):

```bash
mkdir -p lib out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

### 5. Ejecutar

```bash
java -cp "out:src/main/resources:lib/*" com.clouddrive.main.CloudDriveApplication
```

> Los comandos de compilación y ejecución son comandos de referencia elaborados a partir del código fuente y no se han verificado en un entorno real. Ejecute la aplicación desde la raíz del repositorio: lee `config/database.properties` y los recursos de iconos mediante rutas relativas. En Windows, use `;` como separador del classpath y sustituya los comandos bash como `mkdir` y `find` por los equivalentes de su terminal.

## Uso

1. Al arrancar aparece la ventana de inicio de sesión. Se recomienda pulsar «Registrarse» para crear su propia cuenta e iniciar sesión con ella. Si necesita usar la cuenta de administrador inicial integrada en `sql/init.sql`, consulte las credenciales en ese script y asegúrese de cambiar la contraseña predeterminada antes del primer uso.
2. La ventana principal muestra el árbol de directorios a la izquierda y el área de archivos a la derecha; la barra de herramientas ofrece las acciones de subir, descargar, crear carpeta, eliminar, renombrar, actualizar, cambiar de vista, volver atrás y buscar.
3. Subida: pulse «Subir» para elegir uno o varios archivos, o arrastre archivos directamente al área de archivos (aún no se admite arrastrar carpetas).
4. Descarga: marque los archivos deseados, pulse «Descargar» y elija un directorio local de destino.
5. Búsqueda: escriba una palabra clave en la barra de herramientas para buscar de forma aproximada por nombre de archivo; pulse el botón con el icono de X para limpiar la búsqueda y volver a la vista normal.
6. La barra de estado muestra en tiempo real el uso de espacio de la cuenta actual.

## Configuración

| Archivo | Descripción |
| --- | --- |
| `config/database.properties` | Datos de conexión de MySQL, leídos mediante una ruta relativa; la aplicación debe iniciarse desde la raíz del repositorio |
| `src/main/resources/hdfs.properties` | Dirección de HDFS, leída desde el classpath; predeterminada `hdfs://localhost:9000` |
| `sql/init.sql` | Script de inicialización de la base de datos (crea la base de datos, las tablas y la cuenta de administrador integrada) |

## Estructura del proyecto

```
LapinekoDrive/
├── config/database.properties      # Configuración de conexión a la base de datos
├── sql/init.sql                    # Script de inicialización de la base de datos
└── src/main/
    ├── java/com/clouddrive/
    │   ├── main/                   # Punto de entrada CloudDriveApplication
    │   ├── view/                   # Interfaz Swing (inicio de sesión, registro, ventana principal)
    │   ├── controller/             # Lógica de negocio (usuarios, archivos)
    │   ├── dao/                    # Acceso a la base de datos
    │   ├── model/                  # Modelos de datos (User, CloudFile)
    │   └── util/                   # Utilidades (HDFS, base de datos, etc.)
    └── resources/
        ├── hdfs.properties         # Configuración de HDFS
        └── icons/                  # Iconos de la interfaz y logotipo
```

## Limitaciones conocidas

- El inicio de sesión y el cambio de contraseña comparan contraseñas en texto plano, y estas se almacenan sin cifrar en la base de datos; úselo solo en entornos de confianza y para pruebas
- El repositorio no incluye ningún script de compilación de Maven/Gradle: la compilación es manual y el usuario debe aportar los JAR de dependencias; tampoco incluye pruebas automatizadas
- Aún no se admiten la subida de carpetas mediante arrastrar y soltar, el movimiento de archivos, los enlaces para compartir ni la sincronización entre dispositivos

## Contribuir

Puede abrir un Issue para informar de problemas o enviar un Pull Request. Consulte [CONTRIBUTING.md](../../CONTRIBUTING.md) para conocer el procedimiento y las normas.

## Licencia

Este proyecto es de código abierto bajo la [Apache License 2.0](../../LICENSE). Consulte el archivo [LICENSE](../../LICENSE) para más detalles.
