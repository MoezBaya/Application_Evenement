-- Données d'exemple. À exécuter une seule fois, après schema.sql.
USE gestion_evenements;
SET NAMES utf8mb4;

-- Mots de passe (hachés avec BCrypt) : Admin123!, Organisateur123!, Utilisateur123!
INSERT INTO utilisateurs (id, email, mot_de_passe_hash, nom_complet, role) VALUES
(1, 'admin@test.com', '$2a$10$UfFHT4rXCyd2FhnO5gNR6OHVFeEMDdY39XXvzUWWsZyK2l2KACuoC', 'Alice Admin', 'ADMIN'),
(2, 'organisateur@test.com', '$2a$10$1y0lF9OYyRbbOMfaGPGvAObttL0yC84RPjnTgrBqBqFiG1mLZ4JMy', 'Omar Organisateur', 'ORGANISATEUR'),
(3, 'utilisateur@test.com', '$2a$10$NyChH1hUCa83pCOQQSqhpOOctCYx9SYsG00yk4vAvqZEgvfVcGmqG', 'Ursule Utilisateur', 'UTILISATEUR');

INSERT INTO categories (id, nom) VALUES
(1, 'Conférence'),
(2, 'Atelier'),
(3, 'Sport');

INSERT INTO evenements (id, titre, description, lieu, date_debut, date_fin, capacite, organisateur_id, categorie_id) VALUES
(1, 'Conférence sur l''intelligence artificielle', 'Découvrez les usages actuels de l''IA.', 'Tunis, Cité de la culture', '2027-03-10 09:00:00', '2027-03-10 17:00:00', 100, 2, 1),
(2, 'Atelier Android pour débutants', 'Créez votre première application en Java.', 'Ariana, Technopole El Ghazala', '2027-04-05 14:00:00', '2027-04-05 18:00:00', 20, 2, 2),
(3, 'Course solidaire', 'Une course de 5 km ouverte à tous.', 'La Marsa, la corniche', '2027-05-16 08:30:00', '2027-05-16 11:30:00', 200, 2, 3);

INSERT INTO images_evenement (evenement_id, url) VALUES
(1, 'https://picsum.photos/seed/conference/800/400'),
(2, 'https://picsum.photos/seed/atelier/800/400'),
(3, 'https://picsum.photos/seed/course/800/400');

INSERT INTO inscriptions (utilisateur_id, evenement_id, statut, date_inscription) VALUES
(3, 1, 'CONFIRMEE', CURRENT_TIMESTAMP);
