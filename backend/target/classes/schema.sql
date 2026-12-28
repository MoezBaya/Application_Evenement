-- Création de la base et des tables. À exécuter une seule fois.
CREATE DATABASE IF NOT EXISTS gestion_evenements
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_evenements;

CREATE TABLE IF NOT EXISTS utilisateurs (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    email             VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(100) NOT NULL,
    nom_complet       VARCHAR(100) NOT NULL,
    role              VARCHAR(20)  NOT NULL DEFAULT 'UTILISATEUR',
    date_creation     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE,
    image_url VARCHAR(500) NULL
);

CREATE TABLE IF NOT EXISTS evenements (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre           VARCHAR(150)  NOT NULL,
    description     VARCHAR(2000) NOT NULL,
    lieu            VARCHAR(200)  NOT NULL,
    date_debut      DATETIME      NOT NULL,
    date_fin        DATETIME      NOT NULL,
    capacite        INT           NOT NULL,
    organisateur_id BIGINT        NOT NULL,
    categorie_id    BIGINT        NOT NULL,
    date_creation   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organisateur_id) REFERENCES utilisateurs (id),
    FOREIGN KEY (categorie_id) REFERENCES categories (id)
);

CREATE TABLE IF NOT EXISTS inscriptions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id   BIGINT      NOT NULL,
    evenement_id     BIGINT      NOT NULL,
    statut           VARCHAR(20) NOT NULL,
    date_inscription DATETIME    NOT NULL,
    date_presence    DATETIME    NULL,
    UNIQUE (utilisateur_id, evenement_id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs (id) ON DELETE CASCADE,
    FOREIGN KEY (evenement_id) REFERENCES evenements (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS images_evenement (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    evenement_id BIGINT       NOT NULL,
    url          VARCHAR(500) NOT NULL,
    FOREIGN KEY (evenement_id) REFERENCES evenements (id) ON DELETE CASCADE
);
