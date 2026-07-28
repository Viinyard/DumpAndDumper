![vtp-modified](https://github.com/user-attachments/assets/d8102009-5db7-4e00-8a50-f9a6da434460)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9+-red.svg)](https://maven.apache.org/)

**Dump And Dumper** is a tool for **dumping** and **restoring** databases, and storing dumps in your local or remote Maven repository as versioned artifacts.

> 🐘 **Currently, only PostgreSQL is supported.**

---

## 📋 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Prerequisites](#-prerequisites)
- [Installation](#-installation)
  - [Spring Boot Starter](#spring-boot-starter)
  - [Maven Plugin](#maven-plugin)
  - [Maven Archetypes](#maven-archetypes)
- [Configuration](#%EF%B8%8F-configuration)
  - [PostgreSQL Properties](#postgresql-properties)
- [Usage](#-usage)
  - [Spring Boot Starter – Dump](#starter--dump)
  - [Spring Boot Starter – Restore](#starter--restore)
  - [Maven Plugin – Dump](#maven-plugin--generate-a-dump)
  - [Maven Plugin – Package Dump](#maven-plugin--package-dump-as-a-maven-artifact)
  - [Maven Plugin – Restore](#maven-plugin--restore-a-dump)
  - [Archetype – Dump Project](#archetype--generate-a-dump-project)
  - [Archetype – Restore Project](#archetype--generate-a-restore-project)
- [Modules](#-modules)
- [Build](#-build)
- [Roadmap](#%EF%B8%8F-roadmap)
- [License](#-license)

---

## ✨ Features

- 🐘 **PostgreSQL Dump** — Runs `pg_dumpall` with a fluent and configurable API
- 🔄 **PostgreSQL Restore** — Runs `psql` to restore a full cluster dump
- 📦 **Maven Artifact** — Packages the dump as a versioned Maven artifact tied to the project's `pom.xml` version
- 🚀 **One-command Deploy** — Dump, package, and deploy to a Maven repository in a single `mvn deploy`
- ⚙️ **Spring Boot Starter** — Auto-configuration for seamless integration into Spring Boot applications
- 🏗️ **Maven Archetypes** — Ready-to-use project templates for dump and restore workflows
- ⏱️ **Configurable Timeout** — Set an expiration timeout for dump and restore commands
- 🔧 **Extensible** — Architecture based on the *Template Method* pattern, ready to support other DBMS

---

## 🏗️ Architecture

The project is organized into **6 Maven modules**:

```
dump-and-dumper (parent)
├── dumper-spring-boot-core          # Core logic (CommandService, DumpService, PostgreSQLDumpService, PostgreSQLRestoreService)
├── dumper-spring-boot-autoconfigure # Spring Boot auto-configuration
├── dumper-spring-boot-starter       # Spring Boot Starter (single dependency to add)
├── dumper-maven-plugin              # Maven plugin: dump, package-dump, restore goals
├── dump-maven-archetype             # Maven archetype to bootstrap a dump project
└── restore-maven-archetype          # Maven archetype to bootstrap a restore project
```

### Dependency Diagram

```
dumper-spring-boot-starter
├── dumper-spring-boot-autoconfigure
│   └── dumper-spring-boot-core
│       ├── commons-exec
│       ├── commons-lang3
│       └── slf4j-api
└── spring-boot-starter
```

### Core Classes

| Class | Description |
|---|---|
| `CommandService` | Low-level process runner wrapping Apache Commons Exec. Captures `stdout`, `stderr`, exit code and timeout flag. |
| `DumpService` | Abstract base class (*Template Method*) that drives the dump/restore lifecycle: builds arguments, sets the environment, runs the command. |
| `PostgreSQLDumpService` | Concrete `DumpService` that invokes `pg_dumpall`. |
| `PostgreSQLRestoreService` | Concrete `DumpService` that invokes `psql` to restore a dump file. |
| `ArgumentBuilder` | Fluent builder for constructing command-line argument lists. |
| `PostgreSQLProperties` | Spring `@ConfigurationProperties` (`dumper.postgres.*`) shared by dump and restore services. |

---

## 📌 Prerequisites

- **Java 17** or higher
- **Maven 3.9** or higher
- **PostgreSQL** — The `pg_dumpall` utility (for dumps) and `psql` (for restores) must be available in `PATH`

---

## 📥 Installation

### Spring Boot Starter

Add the following dependency to your Spring Boot project's `pom.xml`:

```xml
<dependency>
    <groupId>dev.vinyard.dumpanddumper</groupId>
    <artifactId>dumper-spring-boot-starter</artifactId>
    <version>1.0.2</version>
</dependency>
```

The starter automatically includes the core module and auto-configuration. The following beans are registered in the Spring context (all guarded with `@ConditionalOnMissingBean` to allow overriding):

- `CommandService`
- `PostgreSQLProperties` (configurable via `dumper.postgres.*`)
- `PostgreSQLDumpService`
- `PostgreSQLRestoreService`

### Maven Plugin

Add the plugin to the `<build>` section of your `pom.xml`:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>dev.vinyard.dumpanddumper</groupId>
            <artifactId>dumper-maven-plugin</artifactId>
            <version>1.0.2</version>
        </plugin>
    </plugins>
</build>
```

### Maven Archetypes

The quickest way to get started is to generate a project from one of the two provided archetypes.

#### Dump Archetype

Generates a ready-to-use Maven project that performs a `pg_dumpall` and packages the dump as a versioned Maven artifact:

```bash
mvn archetype:generate \
  -DarchetypeGroupId=dev.vinyard.dumpanddumper \
  -DarchetypeArtifactId=dump-maven-archetype \
  -DarchetypeVersion=1.0.2
```

#### Restore Archetype

Generates a Maven project that resolves a versioned dump artifact from your Maven repository and restores it with `psql`:

```bash
mvn archetype:generate \
  -DarchetypeGroupId=dev.vinyard.dumpanddumper \
  -DarchetypeArtifactId=restore-maven-archetype \
  -DarchetypeVersion=1.0.2
```

---

## ⚙️ Configuration

### PostgreSQL Properties

Properties are configurable via `application.properties` or `application.yml` with the `dumper.postgres` prefix:

```properties
dumper.postgres.host=localhost
dumper.postgres.port=5432
dumper.postgres.username=postgres
dumper.postgres.password=postgres
dumper.postgres.database=postgres
dumper.postgres.output-file=dump.sql
dumper.postgres.input-file=dump.sql
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

| Property | Type | Default | Description |
|---|---|---|---|
| `dumper.postgres.host` | `String` | `localhost` | PostgreSQL server host |
| `dumper.postgres.port` | `int` | `5432` | PostgreSQL server port |
| `dumper.postgres.username` | `String` | `postgres` | PostgreSQL username |
| `dumper.postgres.password` | `String` | `postgres` | Password (passed via `PGPASSWORD`) |
| `dumper.postgres.database` | `String` | `postgres` | Database name used by `psql -d` during restore |
| `dumper.postgres.output-file` | `String` | `dump.bak` | Output file path for the dump (`pg_dumpall --file`) |
| `dumper.postgres.input-file` | `String` | `dump.bak` | Input file path for the restore (`psql --file`) |
| `dumper.postgres.timeout` | `Duration` | `null` | Maximum duration before the command is killed |
| `dumper.postgres.globals-only` | `boolean` | `false` | Dump only global objects (roles, tablespaces) |
| `dumper.postgres.roles-only` | `boolean` | `false` | Dump only roles |
| `dumper.postgres.tablespaces-only` | `boolean` | `false` | Dump only tablespaces |
| `dumper.postgres.no-privileges` | `boolean` | `false` | Do not dump privileges (GRANT/REVOKE) |
| `dumper.postgres.no-owner` | `boolean` | `false` | Do not dump ownership (ALTER OWNER) |
| `dumper.postgres.clean` | `boolean` | `false` | Add DROP commands before CREATE commands |
| `dumper.postgres.if-exists` | `boolean` | `false` | Use IF EXISTS when dropping objects |
| `dumper.postgres.inserts` | `boolean` | `false` | Dump data as INSERT instead of COPY |
| `dumper.postgres.extra-args` | `String[]` | `{}` | Additional raw arguments appended to the command |

---

## 🚀 Usage

### Starter – Dump

With the Spring Boot starter, beans are auto-configured. Inject `PostgreSQLDumpService` directly:

```java
@Service
public class MyBackupService {

    private final PostgreSQLDumpService postgreSQLDumpService;

    public MyBackupService(PostgreSQLDumpService postgreSQLDumpService) {
        this.postgreSQLDumpService = postgreSQLDumpService;
    }

    public void backup() throws IOException {
        CommandService.CommandResult result = postgreSQLDumpService.dump();

        if (result.exitCode() == 0) {
            System.out.println("Dump successful!");
        } else {
            System.err.println("Error: " + result.stderr());
        }
    }
}
```

Configure the connection via `application.properties`:

```properties
dumper.postgres.host=db.example.com
dumper.postgres.port=5432
dumper.postgres.username=admin
dumper.postgres.password=secret
dumper.postgres.output-file=backup.sql
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

### Starter – Restore

Inject `PostgreSQLRestoreService` to restore a database from a dump file:

```java
@Service
public class MyRestoreService {

    private final PostgreSQLRestoreService postgreSQLRestoreService;

    public MyRestoreService(PostgreSQLRestoreService postgreSQLRestoreService) {
        this.postgreSQLRestoreService = postgreSQLRestoreService;
    }

    public void restore() throws IOException {
        CommandService.CommandResult result = postgreSQLRestoreService.restore();

        if (result.exitCode() == 0) {
            System.out.println("Restore successful!");
        } else {
            System.err.println("Error: " + result.stderr());
        }
    }
}
```

Configure the input file via `application.properties`:

```properties
dumper.postgres.host=db.example.com
dumper.postgres.input-file=/backups/backup.sql
```

### Custom Bean (Full Control)

You can provide your own beans; thanks to `@ConditionalOnMissingBean`, they will replace the auto-configured ones:

```java
@Configuration
public class DumpConfig {

    @Bean
    public PostgreSQLProperties postgreSQLProperties() {
        PostgreSQLProperties props = new PostgreSQLProperties();
        props.setHost("db.example.com");
        props.setUsername("admin");
        props.setPassword("secret");
        props.setOutputFile("backup.sql");
        props.setInputFile("backup.sql");
        props.setClean(true);
        props.setIfExists(true);
        return props;
    }
}
```

---

### Maven Plugin – Generate a Dump

The `dump` goal (bound to the `compile` phase by default) runs `pg_dumpall` and saves the output to the build directory:

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:dump
```

Available parameters (all can be set as Maven properties with the `dumper.*` prefix):

| Parameter | Property | Default | Description |
|---|---|---|---|
| `outputDirectory` | `dumper.outputDir` | `${project.build.directory}` | Directory where the dump file is written |
| `outputFile` | `dumper.outputFile` | `dump.sql` | Name of the generated dump file |
| `host` | `dumper.host` | `localhost` | PostgreSQL host |
| `port` | `dumper.port` | `5432` | PostgreSQL port |
| `username` | `dumper.username` | `postgres` | PostgreSQL username |
| `password` | `dumper.password` | `postgres` | PostgreSQL password |
| `database` | `dumper.database` | `postgres` | Database name used with `psql -d` |
| `clean` | `dumper.clean` | `false` | Add DROP before CREATE |
| `ifExists` | `dumper.ifExists` | `false` | Use IF EXISTS when dropping |
| `globalsOnly` | `dumper.globalsOnly` | `false` | Dump only globals |
| `rolesOnly` | `dumper.rolesOnly` | `false` | Dump only roles |
| `tablespacesOnly` | `dumper.tablespacesOnly` | `false` | Dump only tablespaces |
| `noPrivileges` | `dumper.noPrivileges` | `false` | Skip GRANT/REVOKE |
| `noOwner` | `dumper.noOwner` | `false` | Skip ALTER OWNER |
| `inserts` | `dumper.inserts` | `false` | Use INSERT instead of COPY |

### Maven Plugin – Package Dump as a Maven Artifact

The `package-dump` goal (bound to the `package` phase by default) sets the dump file generated by the `dump` goal as the main project artifact, making it installable and deployable to a Maven repository:

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:package-dump
```

You can then deploy it to your repository with:

```bash
mvn deploy
```

The dump is versioned (e.g. `1.0`, `1.1-SNAPSHOT`, `2.0`) using your project's Maven coordinates, allowing any project with access to the repository to retrieve and restore it.

### Maven Plugin – Restore a Dump

The `restore` goal (bound to the `pre-integration-test` phase by default) runs `psql` to restore a dump file:

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:restore
```

| Parameter | Property | Default | Description |
|---|---|---|---|
| `outputDirectory` | `dumper.outputDir` | `${project.build.directory}` | Directory where the dump file is located |
| `inputFile` | `dumper.inputFile` | `dump.sql` | Name of the dump file to restore |
| `host` | `dumper.host` | `localhost` | PostgreSQL host |
| `port` | `dumper.port` | `5432` | PostgreSQL port |
| `username` | `dumper.username` | `postgres` | PostgreSQL username |
| `password` | `dumper.password` | `postgres` | PostgreSQL password |

---

### Archetype – Generate a Dump Project

The `dump-maven-archetype` generates a standalone Maven project pre-configured for dumping a PostgreSQL cluster and deploying the result as a versioned artifact.

```bash
mvn archetype:generate \
  -DarchetypeGroupId=dev.vinyard.dumpanddumper \
  -DarchetypeArtifactId=dump-maven-archetype \
  -DarchetypeVersion=1.0.2 \
  -DgroupId=com.example \
  -DartifactId=my-db-dump \
  -Dversion=1.0.0
```

The generated project includes:
- Two Maven profiles: `localhost` (default) and `remote`
- Pre-configured `dumper-maven-plugin` with all dump flags exposed as Maven properties
- `maven-install-plugin` and `maven-deploy-plugin` set up for the custom `dump` packaging type

Then simply run:

```bash
cd my-db-dump
mvn deploy
```

### Archetype – Generate a Restore Project

The `restore-maven-archetype` generates a Maven project that resolves a versioned dump artifact from a Maven repository and restores it to a PostgreSQL instance.

```bash
mvn archetype:generate \
  -DarchetypeGroupId=dev.vinyard.dumpanddumper \
  -DarchetypeArtifactId=restore-maven-archetype \
  -DarchetypeVersion=1.0.2 \
  -DgroupId=com.example \
  -DartifactId=my-db-restore \
  -Dversion=1.0.0
```

The generated project:
1. Uses `maven-dependency-plugin` to download the dump artifact (identified by `dump-groupId`, `dump-artifactId`, `dump-version`) from the Maven repository into the build directory
2. Runs the `restore` goal to feed it to `psql`

Configure the dump coordinates in the `pom.xml` properties:

```xml
<properties>
    <dump-groupId>com.example</dump-groupId>
    <dump-artifactId>my-db-dump</dump-artifactId>
    <dump-version>1.0.0</dump-version>
    <dump-filename>dump.sql</dump-filename>
    <dumper.host>localhost</dumper.host>
    <dumper.port>5432</dumper.port>
    <dumper.username>postgres</dumper.username>
    <dumper.password>postgres</dumper.password>
    <dumper.database>postgres</dumper.database>
</properties>
```

Then run:

```bash
cd my-db-restore
mvn package
```

---

## 📦 Modules

| Module | Description |
|---|---|
| `dumper-spring-boot-core` | Core logic: `CommandService`, `DumpService`, `PostgreSQLDumpService`, `PostgreSQLRestoreService`, `ArgumentBuilder`, `PostgreSQLProperties` |
| `dumper-spring-boot-autoconfigure` | Spring Boot auto-configuration: registers `CommandService`, `PostgreSQLProperties`, `PostgreSQLDumpService` and `PostgreSQLRestoreService` beans |
| `dumper-spring-boot-starter` | Spring Boot Starter — single dependency to add to your projects |
| `dumper-maven-plugin` | Maven plugin exposing the `dump`, `package-dump`, and `restore` goals |
| `dump-maven-archetype` | Maven archetype to generate a ready-to-use dump project |
| `restore-maven-archetype` | Maven archetype to generate a ready-to-use restore project |

---

## 🔨 Build

```bash
# Clone the project
git clone https://github.com/Viinyard/DumpAndDumper.git
cd DumpAndDumper

# Compile and install all modules
mvn clean install

# Run the Maven plugin integration tests
mvn clean verify -P run-its -pl dumper-maven-plugin
```

---

## 🗺️ Roadmap

- [ ] **MySQL / MariaDB** support
- [ ] **MongoDB** support
- [x] `PostgreSQLRestoreService` — restore via `psql`
- [x] `dump-maven-archetype` — bootstrap a dump project in seconds
- [x] `restore-maven-archetype` — bootstrap a restore project in seconds
- [x] `package-dump` goal — attach the dump file as a Maven artifact
- [x] Configuration via `application.yml` / `application.properties` for the starter
- [ ] Gradle plugin

---

## 📄 License

This project is distributed under the **Apache 2.0** license. See the [LICENSE](dumper-spring-boot-starter/src/main/resources/META-INF/LICENSE) file for details.

---

<p align="center">
  Made with ❤️ by <a href="https://vinyard.dev">Vinyard</a>
</p>
