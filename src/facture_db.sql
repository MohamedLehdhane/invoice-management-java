-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1:3306
-- Généré le : dim. 13 déc. 2026 à 14:00
-- Version du serveur : 8.4.7
-- Version de PHP : 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `facture_db`
--

-- --------------------------------------------------------

--
-- Structure de la table `client`
--

DROP TABLE IF EXISTS `client`;
CREATE TABLE IF NOT EXISTS `client` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `id_client` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `montant` double NOT NULL,
  `nom` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_jgl6qntfyx72cpgpagc7xoea8` (`id_client`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `client`
--

INSERT INTO `client` (`id`, `id_client`, `montant`, `nom`) VALUES
(3, 'E001', 10077, 'Orange'),
(12, 'C002', 1000, 'Ahmed Bennani'),
(13, 'E002', 130000, 'INWI'),
(18, 'C006', 26788, 'Karim'),
(20, 'C008', 1000, 'Abdo'),
(21, 'C009', 346, 'Orange');

-- --------------------------------------------------------

--
-- Structure de la table `client_entreprise`
--

DROP TABLE IF EXISTS `client_entreprise`;
CREATE TABLE IF NOT EXISTS `client_entreprise` (
  `fidelite` int NOT NULL,
  `id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `client_entreprise`
--

INSERT INTO `client_entreprise` (`fidelite`, `id`) VALUES
(6, 3),
(5, 13);

-- --------------------------------------------------------

--
-- Structure de la table `client_particulier`
--

DROP TABLE IF EXISTS `client_particulier`;
CREATE TABLE IF NOT EXISTS `client_particulier` (
  `id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `client_particulier`
--

INSERT INTO `client_particulier` (`id`) VALUES
(12),
(18),
(20),
(21);

-- --------------------------------------------------------

--
-- Structure de la table `facture`
--

DROP TABLE IF EXISTS `facture`;
CREATE TABLE IF NOT EXISTS `facture` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date_facture` date DEFAULT NULL,
  `client_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKkimq62662qs9wrpfvsw8mcnvf` (`client_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `facture`
--

INSERT INTO `facture` (`id`, `date_facture`, `client_id`) VALUES
(2, '2025-12-07', 3),
(11, '2025-12-20', 3);

-- --------------------------------------------------------

--
-- Structure de la table `facture_postes`
--

DROP TABLE IF EXISTS `facture_postes`;
CREATE TABLE IF NOT EXISTS `facture_postes` (
  `facture_id` bigint NOT NULL,
  `postes_id` bigint NOT NULL,
  UNIQUE KEY `UK_oucyepsk5h6cbeu6lanifyoq4` (`postes_id`),
  KEY `FKjgy8j1xsfsqo9vm4w04waa7sk` (`facture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `facture_postes`
--

INSERT INTO `facture_postes` (`facture_id`, `postes_id`) VALUES
(2, 2),
(11, 11);

-- --------------------------------------------------------

--
-- Structure de la table `poste_facturable`
--

DROP TABLE IF EXISTS `poste_facturable`;
CREATE TABLE IF NOT EXISTS `poste_facturable` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prix_unitaire` double NOT NULL,
  `quantite` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `poste_facturable`
--

INSERT INTO `poste_facturable` (`id`, `description`, `prix_unitaire`, `quantite`) VALUES
(2, 'Facturation principale', 100000, 1),
(11, 'Facturation principale', 100000, 1);

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `client_entreprise`
--
ALTER TABLE `client_entreprise`
  ADD CONSTRAINT `FK96s6c69ecw5wif21dg7cnpe0l` FOREIGN KEY (`id`) REFERENCES `client` (`id`);

--
-- Contraintes pour la table `client_particulier`
--
ALTER TABLE `client_particulier`
  ADD CONSTRAINT `FKsm91fij9wb23nnm7x3wvytuho` FOREIGN KEY (`id`) REFERENCES `client` (`id`);

--
-- Contraintes pour la table `facture`
--
ALTER TABLE `facture`
  ADD CONSTRAINT `FKkimq62662qs9wrpfvsw8mcnvf` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`);

--
-- Contraintes pour la table `facture_postes`
--
ALTER TABLE `facture_postes`
  ADD CONSTRAINT `FK747p4y2tjc1v5nf2npfuryyiy` FOREIGN KEY (`postes_id`) REFERENCES `poste_facturable` (`id`),
  ADD CONSTRAINT `FKjgy8j1xsfsqo9vm4w04waa7sk` FOREIGN KEY (`facture_id`) REFERENCES `facture` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
