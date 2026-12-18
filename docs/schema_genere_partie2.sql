
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gb_client` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `gb_client`;
DROP TABLE IF EXISTS `adresse`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `adresse` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code_postal` varchar(15) DEFAULT NULL,
  `latitude` decimal(9,6) DEFAULT NULL,
  `ligne1` varchar(150) NOT NULL,
  `ligne2` varchar(150) DEFAULT NULL,
  `longitude` decimal(9,6) DEFAULT NULL,
  `quartier` varchar(80) DEFAULT NULL,
  `ville_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_adresse_ville` (`ville_id`),
  CONSTRAINT `fk_adresse_ville` FOREIGN KEY (`ville_id`) REFERENCES `ville` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `actif` bit(1) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  `telephone` varchar(25) DEFAULT NULL,
  `adresse_id` bigint DEFAULT NULL,
  `boutique_inscription_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_client_email` (`email`),
  KEY `idx_client_nom` (`nom`),
  KEY `fk_client_adresse` (`adresse_id`),
  KEY `fk_client_boutique` (`boutique_inscription_id`),
  CONSTRAINT `fk_client_adresse` FOREIGN KEY (`adresse_id`) REFERENCES `adresse` (`id`),
  CONSTRAINT `fk_client_boutique` FOREIGN KEY (`boutique_inscription_id`) REFERENCES `gb_boutique`.`boutique` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `pays`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pays` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code_iso` varchar(2) NOT NULL,
  `nom` varchar(80) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pays_code` (`code_iso`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `ville`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ville` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(80) NOT NULL,
  `pays_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ville_pays` (`nom`,`pays_id`),
  KEY `fk_ville_pays` (`pays_id`),
  CONSTRAINT `fk_ville_pays` FOREIGN KEY (`pays_id`) REFERENCES `pays` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gb_boutique` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `gb_boutique`;
DROP TABLE IF EXISTS `boutique`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `boutique` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `active` bit(1) NOT NULL,
  `code` varchar(20) NOT NULL,
  `devise` varchar(3) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `nom` varchar(100) NOT NULL,
  `telephone` varchar(25) DEFAULT NULL,
  `adresse_id` bigint NOT NULL,
  `gerant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_boutique_code` (`code`),
  UNIQUE KEY `UKkyxe65061lnpschxl1o3q5u8a` (`gerant_id`),
  KEY `fk_boutique_adresse` (`adresse_id`),
  CONSTRAINT `fk_boutique_adresse` FOREIGN KEY (`adresse_id`) REFERENCES `gb_client`.`adresse` (`id`),
  CONSTRAINT `fk_boutique_gerant` FOREIGN KEY (`gerant_id`) REFERENCES `employe` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `employe`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employe` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `actif` bit(1) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `mot_de_passe_hash` varchar(100) NOT NULL,
  `nom` varchar(60) NOT NULL,
  `photo_url` varchar(255) DEFAULT NULL,
  `prenom` varchar(60) NOT NULL,
  `role` enum('ADMIN','GERANT','MAGASINIER','VENDEUR') NOT NULL,
  `username` varchar(50) NOT NULL,
  `adresse_id` bigint DEFAULT NULL,
  `boutique_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_employe_username` (`username`),
  KEY `idx_employe_boutique` (`boutique_id`),
  KEY `fk_employe_adresse` (`adresse_id`),
  CONSTRAINT `fk_employe_adresse` FOREIGN KEY (`adresse_id`) REFERENCES `gb_client`.`adresse` (`id`),
  CONSTRAINT `fk_employe_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `ligne_vente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ligne_vente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `prix_unitaire` decimal(10,2) NOT NULL,
  `quantite` int NOT NULL,
  `film_id` bigint NOT NULL,
  `vente_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_ligne_film` (`film_id`),
  KEY `fk_ligne_vente` (`vente_id`),
  CONSTRAINT `fk_ligne_film` FOREIGN KEY (`film_id`) REFERENCES `gb_stock`.`film` (`id`),
  CONSTRAINT `fk_ligne_vente` FOREIGN KEY (`vente_id`) REFERENCES `vente` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `location`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `location` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_location` datetime(6) NOT NULL,
  `date_retour` datetime(6) DEFAULT NULL,
  `date_retour_prevue` date NOT NULL,
  `prix` decimal(10,2) NOT NULL,
  `statut` enum('EN_COURS','EN_RETARD','PERDUE','RETOURNEE') NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint NOT NULL,
  `employe_id` bigint NOT NULL,
  `exemplaire_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_location_client` (`client_id`),
  KEY `idx_location_boutique_date` (`boutique_id`,`date_location`),
  KEY `fk_location_employe` (`employe_id`),
  KEY `fk_location_exemplaire` (`exemplaire_id`),
  CONSTRAINT `fk_location_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_location_client` FOREIGN KEY (`client_id`) REFERENCES `gb_client`.`client` (`id`),
  CONSTRAINT `fk_location_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`),
  CONSTRAINT `fk_location_exemplaire` FOREIGN KEY (`exemplaire_id`) REFERENCES `gb_stock`.`exemplaire` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `paiement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `paiement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_paiement` datetime(6) NOT NULL,
  `devise` varchar(3) NOT NULL,
  `mode_paiement` enum('CARTE','ESPECES','MOBILE_MONEY','VIREMENT') NOT NULL,
  `montant` decimal(12,2) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint DEFAULT NULL,
  `employe_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `vente_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_paiement_boutique_date` (`boutique_id`,`date_paiement`),
  KEY `fk_paiement_client` (`client_id`),
  KEY `fk_paiement_employe` (`employe_id`),
  KEY `fk_paiement_location` (`location_id`),
  KEY `fk_paiement_vente` (`vente_id`),
  CONSTRAINT `fk_paiement_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_paiement_client` FOREIGN KEY (`client_id`) REFERENCES `gb_client`.`client` (`id`),
  CONSTRAINT `fk_paiement_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`),
  CONSTRAINT `fk_paiement_location` FOREIGN KEY (`location_id`) REFERENCES `location` (`id`),
  CONSTRAINT `fk_paiement_vente` FOREIGN KEY (`vente_id`) REFERENCES `vente` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `vente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_vente` datetime(6) NOT NULL,
  `montant_total` decimal(12,2) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint DEFAULT NULL,
  `employe_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_vente_boutique_date` (`boutique_id`,`date_vente`),
  KEY `fk_vente_client` (`client_id`),
  KEY `fk_vente_employe` (`employe_id`),
  CONSTRAINT `fk_vente_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_vente_client` FOREIGN KEY (`client_id`) REFERENCES `gb_client`.`client` (`id`),
  CONSTRAINT `fk_vente_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gb_stock` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `gb_stock`;
DROP TABLE IF EXISTS `acteur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acteur` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_acteur_nom` (`nom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `categorie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorie` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_categorie_nom` (`nom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `exemplaire`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exemplaire` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code_barre` varchar(40) NOT NULL,
  `disponible` bit(1) NOT NULL,
  `etat` enum('ABIME','BON','NEUF','PERDU','RETIRE') NOT NULL,
  `boutique_id` bigint NOT NULL,
  `film_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exemplaire_code_barre` (`code_barre`),
  KEY `idx_exemplaire_boutique_film` (`boutique_id`,`film_id`),
  KEY `fk_exemplaire_film` (`film_id`),
  CONSTRAINT `fk_exemplaire_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `gb_boutique`.`boutique` (`id`),
  CONSTRAINT `fk_exemplaire_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `film`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `annee_sortie` int DEFAULT NULL,
  `classification` enum('G','NC_17','PG','PG_13','R') DEFAULT NULL,
  `description` text,
  `duree_minutes` int DEFAULT NULL,
  `titre` varchar(200) NOT NULL,
  `langue_id` bigint NOT NULL,
  `langue_originale_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_film_titre` (`titre`),
  KEY `fk_film_langue` (`langue_id`),
  KEY `fk_film_langue_originale` (`langue_originale_id`),
  CONSTRAINT `fk_film_langue` FOREIGN KEY (`langue_id`) REFERENCES `langue` (`id`),
  CONSTRAINT `fk_film_langue_originale` FOREIGN KEY (`langue_originale_id`) REFERENCES `langue` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `film_acteur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_acteur` (
  `film_id` bigint NOT NULL,
  `acteur_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`acteur_id`),
  KEY `fk_film_acteur_acteur` (`acteur_id`),
  CONSTRAINT `fk_film_acteur_acteur` FOREIGN KEY (`acteur_id`) REFERENCES `acteur` (`id`),
  CONSTRAINT `fk_film_acteur_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `film_bonus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_bonus` (
  `film_id` bigint NOT NULL,
  `bonus` enum('BANDE_ANNONCE','COMMENTAIRES','MAKING_OF','SCENES_COUPEES') NOT NULL,
  PRIMARY KEY (`film_id`,`bonus`),
  CONSTRAINT `fk_film_bonus_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `film_categorie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_categorie` (
  `film_id` bigint NOT NULL,
  `categorie_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`categorie_id`),
  KEY `fk_film_categorie_categorie` (`categorie_id`),
  CONSTRAINT `fk_film_categorie_categorie` FOREIGN KEY (`categorie_id`) REFERENCES `categorie` (`id`),
  CONSTRAINT `fk_film_categorie_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `langue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `langue` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code` varchar(5) NOT NULL,
  `nom` varchar(40) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_langue_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `stock_vente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_vente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `quantite` int NOT NULL,
  `seuil_alerte` int NOT NULL,
  `boutique_id` bigint NOT NULL,
  `film_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stock_boutique_film` (`boutique_id`,`film_id`),
  KEY `fk_stock_film` (`film_id`),
  CONSTRAINT `fk_stock_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `gb_boutique`.`boutique` (`id`),
  CONSTRAINT `fk_stock_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `tarif_film`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tarif_film` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `cout_remplacement` decimal(10,2) NOT NULL,
  `duree_location_jours` int NOT NULL,
  `prix_location` decimal(10,2) NOT NULL,
  `prix_vente` decimal(10,2) DEFAULT NULL,
  `boutique_id` bigint NOT NULL,
  `film_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tarif_boutique_film` (`boutique_id`,`film_id`),
  KEY `fk_tarif_film` (`film_id`),
  CONSTRAINT `fk_tarif_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `gb_boutique`.`boutique` (`id`),
  CONSTRAINT `fk_tarif_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

