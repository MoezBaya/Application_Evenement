-- Seulement si la base gestion_evenements existe déjà sans la colonne image_url.
-- (Avec ddl-auto=update, Hibernate l'ajoute aussi tout seul au démarrage.)
USE gestion_evenements;
ALTER TABLE categories ADD COLUMN image_url VARCHAR(500) NULL;
