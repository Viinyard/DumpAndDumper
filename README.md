![vtp-modified](https://github.com/user-attachments/assets/d8102009-5db7-4e00-8a50-f9a6da434460)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.3.9+-red.svg)](https://maven.apache.org/)

**Dump And Dumper** est un outil permettant de **dumper** et **restaurer** des bases de données, et de stocker les dumps dans votre repository Maven local ou distant sous forme d'artefacts versionnés.

> 🐘 **Actuellement, seul PostgreSQL est pris en charge.**

---

## 📋 Table des matières

- [Fonctionnalités](#-fonctionnalités)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
  - [Spring Boot Starter](#spring-boot-starter)
  - [Maven Plugin](#maven-plugin)
- [Configuration](#%EF%B8%8F-configuration)
  - [Propriétés PostgreSQL](#propriétés-postgresql)
- [Utilisation](#-utilisation)
  - [Spring Boot Starter](#utilisation-du-starter)
  - [Maven Plugin – Dump](#maven-plugin--générer-un-dump)
  - [Maven Plugin – Restore](#maven-plugin--restaurer-un-dump)
- [Modules](#-modules)
- [Build](#-build)
- [Licence](#-licence)

---

## ✨ Fonctionnalités

- 🐘 **Dump PostgreSQL** — Exécute `pg_dumpall` avec une API fluide et configurable
- 📦 **Artefact Maven** — Génère le dump sous forme d'artefact Maven versionné (numéro de version du `pom.xml`)
- 🔄 **Restauration versionnée** — Restaure une base de données à partir d'un dump versionné stocké dans un repository Maven
- ⚙️ **Spring Boot Starter** — Auto-configuration pour une intégration transparente dans vos applications Spring Boot
- ⏱️ **Timeout configurable** — Possibilité de définir un délai d'expiration pour les commandes de dump
- 🔧 **Extensible** — Architecture basée sur le pattern *Template Method*, prête à supporter d'autres SGBD

---

## 🏗️ Architecture

Le projet est organisé en **4 modules Maven** :

```
dump-and-dumper (parent)
├── dumper-spring-boot-core          # Logique métier (CommandService, DumpService, PostgreSQLService)
├── dumper-spring-boot-autoconfigure # Auto-configuration Spring Boot
├── dumper-spring-boot-starter       # Starter Spring Boot (dépendance unique à ajouter)
└── dumper-maven-plugin              # Plugin Maven pour dump/restore via le cycle de vie Maven
```

### Diagramme de dépendances

```
dumper-spring-boot-starter
├── dumper-spring-boot-autoconfigure
│   └── dumper-spring-boot-core
│       ├── commons-exec
│       ├── commons-lang3
└── spring-boot-starter
```

---

## 📌 Prérequis

- **Java 17** ou supérieur
- **Maven 3.3.9** ou supérieur
- **PostgreSQL** — L'utilitaire `pg_dumpall` (et `psql` pour la restauration) doit être accessible dans le `PATH`

---

## 📥 Installation

### Spring Boot Starter

Ajoutez la dépendance suivante dans le `pom.xml` de votre projet Spring Boot :

```xml
<dependency>
    <groupId>dev.vinyard.dumpanddumper</groupId>
    <artifactId>dumper-spring-boot-starter</artifactId>
    <version>1.0.1</version>
</dependency>
```

Le starter inclut automatiquement le module core et l'auto-configuration. Les beans `CommandService` et `PostgreSQLService` sont automatiquement enregistrés dans le contexte Spring (avec `@ConditionalOnMissingBean` pour permettre le remplacement). Les propriétés `PostgreSQLProperties` sont configurables via `application.properties` / `application.yml` avec le préfixe `dumper.postgres.*`.

### Maven Plugin

Ajoutez le plugin dans la section `<build>` de votre `pom.xml` :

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

### Propriétés PostgreSQL

Les propriétés sont configurables via `application.properties` ou `application.yml` avec le préfixe `dumper.postgres` :

```properties
dumper.postgres.host=localhost
dumper.postgres.port=5432
dumper.postgres.username=postgres
dumper.postgres.password=postgres
dumper.postgres.output-file=dump.bak
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

| Propriété                          | Type       | Défaut        | Description                                              |
|------------------------------------|------------|---------------|----------------------------------------------------------|
| `dumper.postgres.host`             | `String`   | `localhost`   | Hôte du serveur PostgreSQL                               |
| `dumper.postgres.port`             | `int`      | `5432`        | Port du serveur PostgreSQL                               |
| `dumper.postgres.username`         | `String`   | `postgres`    | Nom d'utilisateur PostgreSQL                             |
| `dumper.postgres.password`         | `String`   | `postgres`    | Mot de passe (transmis via `PGPASSWORD`)                 |
| `dumper.postgres.output-file`      | `String`   | `dump.bak`    | Chemin du fichier de sortie du dump                      |
| `dumper.postgres.timeout`          | `Duration` | `null`        | Durée maximale avant l'arrêt forcé de la commande        |
| `dumper.postgres.globals-only`     | `boolean`  | `false`       | Dumper uniquement les objets globaux (rôles, tablespaces)|
| `dumper.postgres.roles-only`       | `boolean`  | `false`       | Dumper uniquement les rôles                              |
| `dumper.postgres.tablespaces-only` | `boolean`  | `false`       | Dumper uniquement les tablespaces                        |
| `dumper.postgres.no-privileges`    | `boolean`  | `false`       | Ne pas dumper les privilèges (GRANT/REVOKE)              |
| `dumper.postgres.no-owner`         | `boolean`  | `false`       | Ne pas dumper les propriétaires (ALTER OWNER)             |
| `dumper.postgres.clean`            | `boolean`  | `false`       | Ajouter des commandes DROP avant les CREATE              |
| `dumper.postgres.if-exists`        | `boolean`  | `false`       | Utiliser IF EXISTS lors des suppressions                 |
| `dumper.postgres.inserts`          | `boolean`  | `false`       | Dumper les données en INSERT au lieu de COPY             |
| `dumper.postgres.extra-args`       | `String[]` | `{}`          | Arguments supplémentaires bruts pour `pg_dumpall`        |

---

## 🚀 Utilisation

### Utilisation du Starter

Avec le starter Spring Boot, les beans sont auto-configurés. Vous pouvez injecter `PostgreSQLService` directement :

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
            System.out.println("Dump réussi !");
            System.out.println(result.stdout());
        } else {
            System.err.println("Erreur : " + result.stderr());
        }
    }
}
```

Vous pouvez également personnaliser la configuration via `application.properties` :

```properties
dumper.postgres.host=db.example.com
dumper.postgres.port=5432
dumper.postgres.username=admin
dumper.postgres.password=secret
dumper.postgres.output-file=backup.sql
dumper.postgres.clean=true
dumper.postgres.if-exists=true
```

Ou fournir votre propre bean `PostgreSQLService` pour un contrôle total (grâce à `@ConditionalOnMissingBean`, le bean auto-configuré sera remplacé) :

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

### Maven Plugin – Générer un dump

Le plugin Maven permet de générer un dump de votre base PostgreSQL et de le packager comme **artefact Maven versionné**. Le numéro de version est celui défini dans le `pom.xml` du projet.

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:dump
```

Cela produit un artefact avec les coordonnées Maven de votre projet, permettant de le déployer dans un repository :

```bash
mvn deploy
```

Le dump est ainsi versionné (ex: `1.0`, `1.1-SNAPSHOT`, `2.0`) et peut être récupéré par n'importe quel projet ayant accès au repository.

### Maven Plugin – Restaurer un dump

Pour restaurer une base de données à partir d'un dump versionné :

```bash
mvn dev.vinyard.dumpanddumper:dumper-maven-plugin:restore
```

Le plugin résout l'artefact du dump depuis votre repository Maven (local ou distant) en utilisant le numéro de version spécifié, puis exécute la restauration sur la base cible.

---

## 📦 Modules

| Module                               | Description                                                                 |
|--------------------------------------|-----------------------------------------------------------------------------|
| `dumper-spring-boot-core`            | Cœur du projet : `CommandService`, `DumpService`, `PostgreSQLService`, `ArgumentBuilder` |
| `dumper-spring-boot-autoconfigure`   | Auto-configuration Spring Boot pour l'enregistrement automatique des beans  |
| `dumper-spring-boot-starter`       | Starter Spring Boot — dépendance unique à ajouter dans vos projets          |
| `dumper-maven-plugin`                | Plugin Maven pour le dump et la restauration via le cycle de vie Maven      |

---

## 🔨 Build

```bash
# Cloner le projet
git clone https://github.com/Viinyard/DumpAndDumper.git
cd DumpAndDumper

# Compiler l'ensemble des modules
mvn clean install

# Lancer les tests d'intégration du plugin Maven
mvn clean verify -P run-its -pl dumper-maven-plugin
```

---

## 🗺️ Roadmap

- [ ] Support de **MySQL / MariaDB**
- [ ] Support de **MongoDB**
- [ ] Goal Maven `restore` pour la restauration automatique
- [x] Configuration via `application.yml` / `application.properties` pour le starter
- [ ] Plugin Gradle

---

## 📄 Licence

Ce projet est distribué sous la licence **Apache 2.0**. Voir le fichier [LICENSE](dumper-spring-boot-starter/src/main/resources/META-INF/LICENSE) pour plus de détails.

---

<p align="center">
  Made with ❤️ by <a href="https://vinyard.dev">Vinyard</a>
</p>

