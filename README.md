# Projet JEE / JPA – Boutique de DVD

**École Polytechnique de Thiès – DIC2 GIT 2026/2027 – Dr Samba SIDIBE**
**Étudiant(e) :** _Aicha GADJI_ — **Date :** 18/12/2026

| Dossier / fichier | Contenu |
|---|---|
| `01_schema.sql`, `02_data.sql` | Sauvegarde fournie (structure + données) |
| `03_insert_film.sql` | I-2 : insertion d'un nouveau film |
| `TestJpa/` | I-4 et I-5 : projet JPA standalone (EclipseLink), entités, `ListActeur` |
| `GestionBoutiques/` | II-2 et II-3 : projet Spring Boot conçu from scratch |
| `docs/diagramme/` | II-4 : diagramme MySQL Workbench (PNG) et schéma par zones (PNG, PDF, script) |
| `docs/schema_genere_partie2.sql` | DDL généré automatiquement par Hibernate |
| `docs/sorties/` | Sorties console des programmes |

Environnement : MySQL Server 8.0.44, JDK 21 (Temurin), Maven 3.9, IntelliJ IDEA 2025.3, EclipseLink 5.0.2 (JPA 3.2), Spring Boot 4.2 (Hibernate 7).

---

## Partie I – Récupération des données

### I-1) Restauration de la base

La sauvegarde comporte deux scripts : `01_schema.sql` crée les 3 schémas (`client`, `boutique`, `stock`), les tables, les vues, les triggers, les fonctions et les procédures. `02_data.sql` insère les données. On les exécute dans cet ordre :

```bash
mysql -u root -p < 01_schema.sql
mysql -u root -p < 02_data.sql
```

Vérification (`information_schema.tables`) :

| Schéma | Tables (nombre de lignes) | Vues |
|---|---|---|
| client | country (109), city (600), address (603), customer (599) | customer_list |
| boutique | store (2), staff (2), rental (16 044), payment (16 044) | staff_list, sales_by_store, sales_by_film_category |
| stock | film (1 000), film_text (1 000), actor (200), film_actor (5 462), category (16), film_category (1 000), language (6), inventory (4 581) | film_list, nicer_but_slower_film_list, actor_info |

Les triggers `stock.ins_film`, `upd_film`, `del_film`, `client.customer_create_date`, `boutique.payment_date` et `boutique.rental_date` sont aussi restaurés.

### I-2) Insertion d'un nouveau film

Script `03_insert_film.sql` :

```sql
INSERT INTO stock.film (title, description, release_year, language_id, original_language_id,
                        rental_duration, rental_rate, length, replacement_cost, rating, special_features)
VALUES ('THIES POLYTECHNIQUE',
        'A Epic Story of a Student and an Engineer who must Restore a Database in Senegal',
        2026, 1, NULL, 5, 2.99, 118, 19.99, 'PG-13', 'Trailers,Behind the Scenes');
SET @new_film = LAST_INSERT_ID();
INSERT INTO stock.film_category (film_id, category_id)
       SELECT @new_film, category_id FROM stock.category WHERE name = 'Drama';
INSERT INTO stock.film_actor (actor_id, film_id) VALUES (1, @new_film), (2, @new_film);
```

Le film reçoit l'identifiant **1001**. On le rattache aussi à une catégorie et à deux acteurs pour que la vue `film_list` affiche des informations complètes.

### I-3) Pourquoi le nouveau film est présent dans `film_list` et `film_text` ?

On n'a fait **aucun INSERT** dans `film_text` ni dans `film_list`, et pourtant le film y apparaît :

```
film_text : | 1001 | THIES POLYTECHNIQUE | A Epic Story of a Student and an Engineer ... |
film_list : | 1001 | THIES POLYTECHNIQUE | ... | Drama | 2.99 | 118 | PG-13 | PENELOPE GUINESS, NICK WAHLBERG |
```

Les raisons sont différentes pour les deux objets :

* **`film_text` est une vraie table, alimentée par un trigger.** Le script de schéma définit `stock.ins_film`, un trigger `AFTER INSERT ON stock.film` :
  ```sql
  CREATE TRIGGER stock.ins_film AFTER INSERT ON stock.film FOR EACH ROW BEGIN
      INSERT INTO stock.film_text (film_id, title, description)
          VALUES (new.film_id, new.title, new.description);
  END;
  ```
  Chaque insertion dans `film` provoque donc automatiquement une insertion dans `film_text`. Les triggers `upd_film` et `del_film` font de même pour la modification et la suppression. `film_text` est une copie dénormalisée (titre + description) qui porte un index **FULLTEXT** pour la recherche plein texte. Historiquement, seul le moteur MyISAM supportait le FULLTEXT, d'où cette table séparée de `film` (InnoDB).
* **`film_list` n'est pas une table mais une vue** (`CREATE VIEW stock.film_list AS SELECT ... FROM film LEFT JOIN film_category ... LEFT JOIN category ... LEFT JOIN film_actor ... LEFT JOIN actor ... GROUP BY film.film_id, category.name`). Une vue ne stocke aucune donnée : c'est une requête enregistrée, ré-exécutée à chaque lecture sur les tables de base. Tout nouveau film de `film` y apparaît donc immédiatement. Comme les jointures sont des `LEFT JOIN`, il y apparaîtrait même sans catégorie ni acteur (avec `NULL`).

### I-4) Projet TestJpa – génération des entités

Projet Maven standalone (Java SE) dans `TestJpa/`, avec le fournisseur **EclipseLink** comme dans le cours, et le pilote MySQL.

Procédure IntelliJ :
1. *View → Tool Windows → Database* → **+ → Data Source → MySQL** (localhost:3306, root). Dans l'onglet *Schemas*, cocher `client`, `boutique` et `stock`.
2. Ajouter la facette JPA au module (*Project Structure → Facets → JPA*), puis dans la fenêtre **Persistence** : clic droit sur l'unité → **Generate Persistence Mapping → By Database Schema** (ou clic droit sur le package → *New → JPA Entities from DB*).
3. Choisir la source de données, sélectionner les 16 tables, le package `sn.edu.ept.testjpa.entities`, cocher les relations, puis *OK*.

On obtient 16 entités et 2 clés composées :

| Schéma | Entités |
|---|---|
| client | `Country`, `City`, `Address`, `Customer` |
| boutique | `Store`, `Staff`, `Rental`, `Payment` |
| stock | `Language`, `Category`, `Actor`, `Film`, `FilmText`, `Inventory`, `FilmActor` (+ `FilmActorId`), `FilmCategory` (+ `FilmCategoryId`) |

Ajustements faits après la génération :
* `@Table(name = "...", schema = "client|boutique|stock")` sur chaque entité, car les tables sont réparties sur 3 schémas.
* Tables d'association `film_actor` et `film_category` (clé primaire composée) mappées par `@EmbeddedId` + `@MapsId`.
* Types MySQL particuliers : `ENUM` (rating) et `SET` (special_features) mappés en `String`, `YEAR` en `Short` (paramètre JDBC `yearIsDateType=false`), `GEOMETRY` en `byte[]` en lecture seule, `BLOB` en `@Lob byte[]`.
* `last_update` en `insertable = false, updatable = false`, car la valeur est gérée par MySQL (`DEFAULT CURRENT_TIMESTAMP ON UPDATE ...`).
* `persistence.xml` : `schema-generation.database.action = none`, pour ne **jamais** modifier la base restaurée. Le mot de passe est passé par la classe `JpaUtil` (variable d'environnement `DB_PASSWORD`).

Le programme `VerifMapping` lit chaque entité et parcourt des relations entre schémas pour valider le mapping (`docs/sorties/VerifMapping.txt`) :

```
Country : 109   City : 600   Address : 603   Customer : 599   Store : 2   Staff : 2
Rental : 16044  Payment : 16044   Language : 6   Category : 16   Actor : 200   Film : 1001
FilmText : 1001  FilmActor : 5464  FilmCategory : 1001  Inventory : 4581
Dernier film (I-2) : 1001 - THIES POLYTECHNIQUE (2026, PG-13, langue : English)
  acteurs : PENELOPE GUINESS, NICK WAHLBERG — catégorie : Drama — film_text : THIES POLYTECHNIQUE
Jointure inter-schémas : MARY SMITH | boutique 1 gérée par Mike | ville : Sasebo, Japan
```

### I-5) Programme ListActeur

```java
public class ListActeur {
    public static void main(String[] args) {
        EntityManagerFactory emf = JpaUtil.createEmf(); // Persistence.createEntityManagerFactory("DvdPU", props)
        EntityManager em = emf.createEntityManager();
        try {
            List<Actor> acteurs = em
                    .createQuery("SELECT a FROM Actor a ORDER BY a.actorId", Actor.class)
                    .getResultList();
            System.out.println("=== Liste des acteurs (" + acteurs.size() + ") ===");
            for (Actor a : acteurs)
                System.out.printf("%-5d | %-15s | %-15s%n", a.getActorId(), a.getFirstName(), a.getLastName());
        } finally {
            em.close();
            emf.close();
        }
    }
}
```

Exécution : `mvn compile exec:java` dans `TestJpa/` (ou *Run* dans IntelliJ). Extrait de la sortie (200 acteurs, voir `docs/sorties/ListActeur.txt`) :

```
=== Liste des acteurs (200) ===
ID    | PRENOM          | NOM
1     | PENELOPE        | GUINESS
2     | NICK            | WAHLBERG
3     | ED              | CHASE
...
200   | THORA           | TEMPLE
```

---

## Partie II – Gestion de plusieurs boutiques

### II-1) Limites du modèle existant

**1. Des types d'identifiants trop petits pour une chaîne de boutiques**

| Colonne | Type | Valeur maximale | Conséquence |
|---|---|---|---|
| `store.store_id` | TINYINT UNSIGNED | 255 | 255 boutiques au maximum |
| `staff.staff_id` | TINYINT UNSIGNED | 255 | **255 employés pour toute la chaîne** |
| `payment.payment_id` | SMALLINT UNSIGNED | 65 535 | voir ci-dessous |
| `customer_id`, `address_id`, `film_id`, `city_id` | SMALLINT UNSIGNED | 65 535 | plafonds rapidement atteints |

Mesure faite sur les données restaurées : 16 044 paiements pour 2 boutiques entre le 24/05/2005 et le 14/02/2006. Le plafond de 65 535 paiements serait donc atteint en environ 3 ans avec 2 boutiques, et en **moins d'un an avec 10 boutiques**. Ensuite, plus aucun paiement ne pourrait être enregistré.

**2. Un modèle pensé pour 2 boutiques, avec des rattachements trop rigides**
* Un client (`customer.store_id NOT NULL`) appartient à **une seule boutique**. Un même client qui loue dans deux boutiques doit être créé deux fois, sans historique commun ni fidélité commune.
* Un employé (`staff.store_id`) ne peut appartenir qu'à une boutique. Il n'existe pas de notion de rôle (vendeur, magasinier, administrateur de la chaîne). Seul le gérant est identifiable, par `store.manager_staff_id`.
* Il y a une dépendance circulaire `store ↔ staff` : un gérant est un staff qui a lui-même un `store_id`. Il faut désactiver les contrôles de clés étrangères (ou utiliser un `ALTER TABLE` après coup) pour créer une boutique.
* Aucune entité ne représente le propriétaire ou la chaîne. Rien ne permet de regrouper les boutiques ni de produire des statistiques globales de façon propre.

**3. Des prix globaux, pas par boutique**
`rental_rate`, `rental_duration` et `replacement_cost` sont des colonnes de `film`. Le prix est donc identique dans toutes les boutiques, et modifier un prix modifie rétroactivement le « prix » de toutes les locations passées (la location ne mémorise pas le prix appliqué). Il n'y a pas non plus de notion de devise : le montant `DECIMAL(5,2)` est limité à 999,99, une valeur incompatible avec le franc CFA.

**4. La vente n'est pas gérée**
La boutique *vend* des DVD, mais le modèle ne gère que la **location** (`rental`, `inventory` = un exemplaire loué). Il n'y a pas de table de ventes, de lignes de vente, ni de stock en quantité, et pas d'alerte de réapprovisionnement.

**5. Un découpage en schémas incohérent et beaucoup de dépendances croisées**
`client.address` sert aussi aux boutiques et aux employés. `client.customer` référence `boutique.store`, et `stock.inventory` référence lui aussi `boutique.store`. Les trois schémas sont donc fortement couplés : on ne peut ni les déployer, ni les sauvegarder, ni les restaurer indépendamment. De plus, `customer` et `payment` portent des informations redondantes (`payment.customer_id` est déjà déductible de `rental`).

**6. Une logique métier cachée dans la base, et une redondance**
* Des triggers (`ins_film`, `upd_film`, `del_film`, `customer_create_date`, `payment_date`, `rental_date`), des vues, des fonctions et des procédures (`inventory_in_stock`, `film_in_stock`...) contiennent des règles de gestion **invisibles pour JPA/Spring**. Le cache de premier niveau JPA ne voit pas les lignes créées par un trigger, et les vues ne peuvent pas être générées par `ddl-auto`.
* `film_text` duplique `film` (titre, description) : cette redondance n'est maintenue que par les triggers.

**7. Des types propres à MySQL, difficiles à mapper et à faire évoluer**
`ENUM` (rating), `SET` (special_features), `YEAR`, `GEOMETRY NOT NULL` (obligation de fournir une position pour toute adresse) et `BLOB` (photo stockée dans la base). Pour ajouter une valeur à un `ENUM` ou à un `SET`, il faut un `ALTER TABLE`. Ces types ne sont pas portables vers un autre SGBD.

**8. Sécurité, concurrence et traçabilité**
* Mot de passe en `VARCHAR(40)`, c'est-à-dire un **SHA-1** non salé, un algorithme obsolète. `username` n'est pas unique.
* Il n'y a pas de colonne de version : aucun verrouillage optimiste n'est possible quand plusieurs caisses travaillent en même temps.
* `last_update` ne dit ni qui a modifié ni ce qui a été créé. Les dates sont en `DATETIME` sans fuseau horaire.
* Il n'y a pas de suppression logique pour les films ou les boutiques (seulement `active` pour les clients et les employés).

### II-2) Solution proposée from scratch : projet `GestionBoutiques`

Principes de la nouvelle conception :
* On garde le **même SGBD MySQL** et la séparation en 3 schémas métier, mais avec de **nouveaux noms** (`gb_client`, `gb_boutique`, `gb_stock`) pour ne pas écraser la base restaurée.
* Tous les identifiants sont des `BIGINT` (aucun plafond réaliste). Une classe mère `@MappedSuperclass BaseEntity` regroupe `id`, `@Version version` (verrouillage optimiste), `created_at` et `updated_at` (audit via `@PrePersist`/`@PreUpdate`).
* Le **client est commun à la chaîne** : la boutique d'inscription n'est qu'une information. Un client peut louer à Thiès et acheter à Dakar.
* Les employés ont un **rôle** (`ADMIN`, `GERANT`, `VENDEUR`, `MAGASINIER`) et un `username` unique. Le mot de passe est un hash (BCrypt prévu avec Spring Security). La photo est une URL et non un BLOB.
* **Tarifs par boutique** (`TarifFilm` : prix de location, durée, prix de vente, coût de remplacement). Une **devise** est définie par boutique et par paiement. Le **prix est figé** dans chaque location et chaque ligne de vente.
* **Gestion de la vente** : `Vente`, `LigneVente` (composition, cascade) et `StockVente` (quantité et seuil d'alerte par boutique). Un `Paiement` se rapporte à une location **ou** à une vente, avec un mode de paiement (`ESPECES`, `CARTE`, `MOBILE_MONEY`, `VIREMENT`).
* Le catalogue (`Film`, `Acteur`, `Categorie`, `Langue`) est commun. Les `Exemplaire` (copies louables) sont rattachés à une boutique et portent un code-barres unique et un état.
* Les `ENUM`/`SET` MySQL sont remplacés par des `enum` Java (`@Enumerated(STRING)`), et le `SET` par une `@ElementCollection` (table `film_bonus`). Les tables d'association sont `@ManyToMany`. Il n'y a **plus de trigger, ni de `film_text`, ni de vue** : la logique est dans l'application.

Mapping (package `sn.edu.ept.gestionboutiques.entities`) :

| Schéma | Entité | Relations principales |
|---|---|---|
| gb_client | `Pays`, `Ville`, `Adresse`, `Client` | Ville → Pays, Adresse → Ville, Client → Adresse, Client → Boutique (inscription) |
| gb_boutique | `Boutique` | → Adresse, `@OneToOne` gérant → Employe |
| | `Employe` | → Boutique, → Adresse, `Role` enum |
| | `Location` | → Boutique, Exemplaire, Client, Employe ; `StatutLocation` enum |
| | `Vente` / `LigneVente` | `@OneToMany(mappedBy, cascade = ALL, orphanRemoval)` ; LigneVente → Film |
| | `Paiement` | → Boutique, Client, Employe, Location ou Vente ; `ModePaiement` enum |
| gb_stock | `Film` | → Langue (×2), `@ManyToMany` Categorie et Acteur, `@ElementCollection` Bonus |
| | `Langue`, `Categorie`, `Acteur` | — |
| | `TarifFilm`, `Exemplaire`, `StockVente` | → Boutique, → Film (contraintes d'unicité boutique+film) |

Exemple de mapping :

```java
@Entity
@Table(name = "film", catalog = Schemas.STOCK, indexes = @Index(name = "idx_film_titre", columnList = "titre"))
public class Film extends BaseEntity {
    @Column(nullable = false, length = 200) private String titre;
    @Enumerated(EnumType.STRING) @Column(length = 10) private Classification classification;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "langue_id") private Langue langue;
    @ManyToMany
    @JoinTable(name = "film_acteur", catalog = Schemas.STOCK,
               joinColumns = @JoinColumn(name = "film_id"), inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    private Set<Acteur> acteurs = new HashSet<>();
    @ElementCollection @CollectionTable(name = "film_bonus", catalog = Schemas.STOCK)
    @Enumerated(EnumType.STRING) private Set<Bonus> bonus = EnumSet.noneOf(Bonus.class);
    // ...
}
```

> Sous MySQL, un « schéma » est un *catalogue* (une base de données). On utilise donc l'attribut `catalog` de `@Table` pour que Hibernate préfixe correctement les tables (`gb_stock.film`).

Le projet contient aussi des **repositories Spring Data JPA** (un par entité). Une **API REST** est prête pour le front Angular, avec CORS ouvert pour `http://localhost:4200` :
* `GET /api/boutiques`, `GET /api/boutiques/{id}`
* `GET /api/films?titre=...`, `GET /api/films/{id}/disponibilite?boutique={id}`

Enfin, la classe `DonneesDemo` insère un jeu d'essai au premier démarrage : 2 boutiques (Dakar, Thiès) avec des tarifs différents, des exemplaires, une location à Thiès et une vente à Dakar pour **le même client**.

### II-3) Génération automatique des schémas

`application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gb_boutique?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.hbm2ddl.create_namespaces=true
```

`createDatabaseIfNotExist` crée `gb_boutique`, et `create_namespaces` permet à Hibernate de créer `gb_client` et `gb_stock`. `ddl-auto=update` crée ensuite les tables, les clés étrangères (y compris **entre schémas**), les index et les contraintes d'unicité.

Lancement : `mvn spring-boot:run` (ou `java -jar target/GestionBoutiques-0.0.1-SNAPSHOT.jar`). Résultat :

```
Started GestionBoutiquesApplication in 14.05 seconds
Donnees de demonstration inserees : 2 boutiques, 2 films, 3 exemplaires, 1 location, 1 vente
```

| Schéma | Tables générées |
|---|---|
| gb_client | pays, ville, adresse, client |
| gb_boutique | boutique, employe, location, vente, ligne_vente, paiement |
| gb_stock | langue, categorie, acteur, film, film_categorie, film_acteur, film_bonus, tarif_film, exemplaire, stock_vente |

On obtient 20 tables et 35 clés étrangères, dont 11 entre schémas, par exemple `gb_boutique.location.exemplaire_id → gb_stock.exemplaire` et `gb_stock.tarif_film.boutique_id → gb_boutique.boutique`. Le DDL complet est dans `docs/schema_genere_partie2.sql`.

Test de l'API :
```
GET /api/boutiques → [{"id":1,"code":"DKR-01","nom":"DVD Shop Dakar","ville":"Dakar","pays":"Senegal","devise":"XOF","gerant":"Awa Diop"},
                      {"id":2,"code":"THS-01","nom":"DVD Shop Thies",...,"gerant":"Moussa Fall"}]
GET /api/films/1/disponibilite?boutique=2 → {"titre":"Atlantique","boutique":"DVD Shop Thies","exemplairesDisponibles":1}
```

### II-4) Affichage et export du schéma

Le schéma généré a été extrait de la base par reverse engineering (lecture de `information_schema.columns` et `information_schema.key_column_usage`). Il est dessiné avec une zone par schéma, comme le diagramme de l'énoncé, puis exporté en **PNG** et **PDF** :
* `docs/diagramme/schema_gestion_boutiques.png`
* `docs/diagramme/schema_gestion_boutiques.pdf`
* script : `docs/diagramme/genere_diagramme.py`

**Avec MySQL Workbench** : *Database → Reverse Engineer…* → connexion « Local instance MySQL80 » → cocher `gb_client`, `gb_boutique`, `gb_stock` → *Import MySQL Table Objects* → *Execute* → *Arrange → Autolayout* → *File → Export → Export as PNG*. Le diagramme EER obtenu (20 tables) est dans `docs/diagramme/schema_workbench.png` :

![Diagramme EER MySQL Workbench](docs/diagramme/schema_workbench.png)

Le même schéma, présenté avec une zone de couleur par schéma comme le diagramme de l'énoncé :

![Schéma GestionBoutiques par schéma](docs/diagramme/schema_gestion_boutiques.png)

---

## Exécuter le projet

```bash
# Partie I
mysql -u root -p < 01_schema.sql && mysql -u root -p < 02_data.sql
mysql -u root -p < 03_insert_film.sql
cd TestJpa && mvn compile exec:java                                                   # ListActeur
mvn exec:java -Dexec.mainClass=sn.edu.ept.testjpa.VerifMapping                       # contrôle du mapping
# Partie II
cd ../GestionBoutiques && mvn spring-boot:run                                         # http://localhost:8081/api/boutiques
```

> Le mot de passe MySQL n'est pas versionné : il est lu dans la variable d'environnement `DB_PASSWORD` (PowerShell : `$env:DB_PASSWORD="..."`, bash : `export DB_PASSWORD=...`). L'utilisateur (`root`) se change dans `persistence.xml` et `application.properties`.
