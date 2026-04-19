![vtp-modified](https://github.com/user-attachments/assets/d8102009-5db7-4e00-8a50-f9a6da434460)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.3.9+-red.svg)](https://maven.apache.org/)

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
- [Configuration](#%EF%B8%8F-configuration)
  - [PostgreSQL Properties](#postgresql-properties)
- [Usage](#-usage)
  - [Spring Boot Starter](#starter-usage)
  - [Maven Plugin – Dump](#maven-plugin--generate-a-dump)
  - [Maven Plugin – Restore](#maven-plugin--restore-a-dump)
- [Modules](#-modules)
- [Build](#-build)
- [License](#-license)

---

## ✨ Features

- 🐘 **PostgreSQL Dump** — Runs `pg_dumpall` with a fluent and configurable API
- 📦 **Maven Artifact** — Generates the dump as a versioned Maven artifact (version number from `pom.xml`)
- 🔄 **Versioned Restore** — Restores a database from a versioned dump stored in a Maven repository
- ⚙️ **Spring Boot Starter** — Auto-configuration for seamless integration into your Spring Boot applications
- ⏱️ **Configurable Timeout** — Ability to set an expiration timeout for dump commands
- 🔧 **Extensible** — Architecture based on the *Template Method* pattern, ready to support other DBMS

---

## 🏗️ Architecture

The project is organized into **4 Maven modules**:

```
dump-and-dumper (parent)
├── dumper-spring-boot-core          # Core logic (CommandService, DumpService, PostgreSQLService)
├── dumper-spring-boot-autoconfigure # Spring Boot auto-configuration
├── dumper-spring-boot-starter       # Spring Boot Starter (single dependency to add)
└── dumper-maven-plugin              # Maven plugin for dump/restore via the Maven lifecycle
```

### Dependency Diagram

```
dumper-spring-boot-starter
├── dumper-spring-boot-autoconfigure
│   └── dumper-spring-boot-core
│       ├── commons-exec
│       ├── commons-lang3
└── spring-boot-starter
```

---

## 📌 Prerequisites

- **Java 17** or higher
- **Maven 3.3.9** or higher
- **PostgreSQL** — The `pg_dumpall` utility (and `psql` for restore) must be available in the `PATH`

---

## 📥 Installation

### Spring Boot Starter

Add the following dependency to your Spring Boot project's `pom.xml`:

```xml
<dependency>
    <groupId>dev.vinyard.dumpanddumper</groupId>
    <artifactId>dumper-spring-boot-starter</artifactId>
    <version>1.0.1</version>
</dependency>
```

The starter automatically includes the core module and auto-configuration. The `CommandService` and `PostgreSQLService` beans are automatically registered in the Spring context (with `@ConditionalOnMissingBean` to allow overriding). The `PostgreSQLProperties` are configurable via `application.properties` / `application.yml` with the `dumper.postgres.*` prefix.

### Maven Plugin

Add the plugin to the `<build>` section of your `pom.xml`:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>dev.vinyard.dumpanddumper</groupId>
            <artifactId>dumper-maven-plugin</artifactId>
            <version>1.0.1</version>
        </plugin>
    </plugins>
</build>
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
dumper.postgres.output-file=dump.bak
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

| Property                           | Type       | Default       | Description                                              |
|------------------------------------|------------|---------------|----------------------------------------------------------|
| `dumper.postgres.host`             | `String`   | `localhost`   | PostgreSQL server host                                   |
| `dumper.postgres.port`             | `int`      | `5432`        | PostgreSQL server port                                   |
| `dumper.postgres.username`         | `String`   | `postgres`    | PostgreSQL username                                      |
| `dumper.postgres.password`         | `String`   | `postgres`    | Password (passed via `PGPASSWORD`)                       |
| `dumper.postgres.output-file`      | `String`   | `dump.bak`    | Output file path for the dump                            |
| `dumper.postgres.timeout`          | `Duration` | `null`        | Maximum duration before the command is killed             |
| `dumper.postgres.globals-only`     | `boolean`  | `false`       | Dump only global objects (roles, tablespaces)             |
| `dumper.postgres.roles-only`       | `boolean`  | `false`       | Dump only roles                                          |
| `dumper.postgres.tablespaces-only` | `boolean`  | `false`       | Dump only tablespaces                                    |
| `dumper.postgres.no-privileges`    | `boolean`  | `false`       | Do not dump privileges (GRANT/REVOKE)                    |
| `dumper.postgres.no-owner`         | `boolean`  | `false`       | Do not dump ownership (ALTER OWNER)                      |
| `dumper.postgres.clean`            | `boolean`  | `false`       | Add DROP commands before CREATE commands                  |
| `dumper.postgres.if-exists`        | `boolean`  | `false`       | Use IF EXISTS when dropping objects                       |
| `dumper.postgres.inserts`          | `boolean`  | `false`       | Dump data as INSERT instead of COPY                      |
| `dumper.postgres.extra-args`       | `String[]` | `{}`          | Additional raw arguments for `pg_dumpall`                |

---

## 🚀 Usage

### Starter Usage

With the Spring Boot starter, beans are auto-configured. You can inject `PostgreSQLService` directly:

```java
@Service
public class MyBackupService {

    private final PostgreSQLService postgreSQLService;

    public MyBackupService(PostgreSQLService postgreSQLService) {
        this.postgreSQLService = postgreSQLService;
    }

    public void backup() throws IOException {
        CommandService.CommandResult result = postgreSQLService.dump();

        if (result.exitCode() == 0) {
            System.out.println("Dump successful!");
            System.out.println(result.stdout());
        } else {
            System.err.println("Error: " + result.stderr());
        }
    }
}
```

You can also customize the configuration via `application.properties`:

```properties
dumper.postgres.host=db.example.com
dumper.postgres.port=5432
dumper.postgres.username=admin
dumper.postgres.password=secret
dumper.postgres.output-file=backup.sql
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

Or provide your own `PostgreSQLService` bean for full control (thanks to `@ConditionalOnMissingBean`, the auto-configured bean will be replaced):

```java
@Configuration
public class DumpConfig {

    @Bean
    public PostgreSQLService postgreSQLService(CommandService commandService) {
        PostgreSQLProperties props = new PostgreSQLProperties();
        props.setHost("db.example.com");
        props.setUsername("admin");
        props.setPassword("secret");
        props.setOutputFile("backup.sql");
        props.setClean(true);
        props.setIfExists(true);
        return new PostgreSQLService(commandService, props);
    }
}
```

### Maven Plugin – Generate a Dump

The Maven plugin generates a dump of your PostgreSQL database and packages it as a **versioned Maven artifact**. The version number is the one defined in the project's `pom.xml`.

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:dump
```

This produces an artifact with your project's Maven coordinates, allowing you to deploy it to a repository:

```bash
mvn deploy
```

The dump is thus versioned (e.g. `1.0`, `1.1-SNAPSHOT`, `2.0`) and can be retrieved by any project with access to the repository.

### Maven Plugin – Restore a Dump

To restore a database from a versioned dump:

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:restore
```

The plugin resolves the dump artifact from your Maven repository (local or remote) using the specified version number, then executes the restore on the target database.

---

## 📦 Modules

| Module                               | Description                                                                 |
|--------------------------------------|-----------------------------------------------------------------------------|
| `dumper-spring-boot-core`            | Project core: `CommandService`, `DumpService`, `PostgreSQLService`, `ArgumentBuilder` |
| `dumper-spring-boot-autoconfigure`   | Spring Boot auto-configuration for automatic bean registration              |
| `dumper-spring-boot-starter`         | Spring Boot Starter — single dependency to add to your projects             |
| `dumper-maven-plugin`                | Maven plugin for dump and restore via the Maven lifecycle                   |

---

## 🔨 Build

```bash
# Clone the project
git clone https://github.com/Viinyard/DumpAndDumper.git
cd DumpAndDumper

# Compile all modules
mvn clean install

# Run the Maven plugin integration tests
mvn clean verify -P run-its -pl dumper-maven-plugin
```

---

## 🗺️ Roadmap

- [ ] **MySQL / MariaDB** support
- [ ] **MongoDB** support
- [ ] Maven `restore` goal for automatic restore
- [x] Configuration via `application.yml` / `application.properties` for the starter
- [ ] Gradle plugin

---

## 📄 License

This project is distributed under the **Apache 2.0** license. See the [LICENSE](dumper-spring-boot-starter/src/main/resources/META-INF/LICENSE) file for details.

---

<p align="center">
  Made with ❤️ by <a href="https://vinyard.dev">Vinyard</a>
</p>
