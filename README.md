# BiblioJDBCL3

Application console Java (JDBC pur) pour gérer les livres, les étudiants et les emprunts de la bibliothèque.

## Prérequis

- Java 17+
- Maven
- PostgreSQL 15+ ou MySQL 8+ (ou Docker)

## Création de la base de données

Avec Docker :

```bash
# PostgreSQL
docker compose up -d postgres

# ou MySQL
docker compose up -d mysql
```

Sans Docker, créer une base `biblio_l3` (utilisateur `biblio`, mot de passe `biblio`), puis exécuter :
- PostgreSQL : `sql/schema-postgres.sql` puis `sql/data.sql`
- MySQL : `sql/schema-mysql.sql` puis `sql/data.sql`

## Configuration de `db.properties`

Copier le fichier d'exemple et vérifier les identifiants :

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Pour utiliser MySQL au lieu de PostgreSQL, décommenter la ligne `db.url` correspondante dans `src/main/resources/db.properties`.

## Compilation et lancement

Compiler le projet :

```bash
mvn clean package
```

Lancer l'application :

```bash
mvn exec:java
```
