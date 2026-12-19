-- Journal des événements de vie MAS (création, réserve, vente, destruction, remise en service).
CREATE TABLE mas_evenement (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    mas_id       BIGINT       NOT NULL,
    atelier_id   BIGINT       NOT NULL,
    type_event   VARCHAR(40)  NOT NULL,
    occurred_at  DATETIME(6)  NOT NULL,
    mas_numero   VARCHAR(80)  NOT NULL,
    detail       VARCHAR(500) NULL,
    CONSTRAINT fk_mas_evenement_mas FOREIGN KEY (mas_id) REFERENCES mas (id) ON DELETE CASCADE,
    CONSTRAINT fk_mas_evenement_atelier FOREIGN KEY (atelier_id) REFERENCES atelier (id),
    INDEX idx_mas_evenement_atelier_date (atelier_id, occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Créations déjà enregistrées : la FIT est ouverte avec la MAS.
INSERT INTO mas_evenement (mas_id, atelier_id, type_event, occurred_at, mas_numero, detail)
SELECT m.id, m.atelier_id, 'CREATION', f.created_at, m.numero, 'Création de la MAS'
FROM mas m
JOIN fit f ON f.mas_id = m.id;

-- Changements de statut déjà inscrits sur la FIT (motifs par défaut de l'application).
INSERT INTO mas_evenement (mas_id, atelier_id, type_event, occurred_at, mas_numero, detail)
SELECT f.mas_id, f.atelier_id, 'MISE_EN_RESERVE', l.created_at, m.numero, l.motif_nature_operations
FROM fit_ligne l
JOIN fit f ON f.id = l.fit_id
JOIN mas m ON m.id = f.mas_id
WHERE f.mas_id IS NOT NULL
  AND l.motif_nature_operations LIKE 'Machine en réserve%';

INSERT INTO mas_evenement (mas_id, atelier_id, type_event, occurred_at, mas_numero, detail)
SELECT f.mas_id, f.atelier_id, 'VENTE', l.created_at, m.numero, l.motif_nature_operations
FROM fit_ligne l
JOIN fit f ON f.id = l.fit_id
JOIN mas m ON m.id = f.mas_id
WHERE f.mas_id IS NOT NULL
  AND l.motif_nature_operations LIKE 'Vente%';

INSERT INTO mas_evenement (mas_id, atelier_id, type_event, occurred_at, mas_numero, detail)
SELECT f.mas_id, f.atelier_id, 'DESTRUCTION', l.created_at, m.numero, l.motif_nature_operations
FROM fit_ligne l
JOIN fit f ON f.id = l.fit_id
JOIN mas m ON m.id = f.mas_id
WHERE f.mas_id IS NOT NULL
  AND l.motif_nature_operations LIKE 'Destruction%';

INSERT INTO mas_evenement (mas_id, atelier_id, type_event, occurred_at, mas_numero, detail)
SELECT f.mas_id, f.atelier_id, 'REMISE_EN_SERVICE', l.created_at, m.numero, l.motif_nature_operations
FROM fit_ligne l
JOIN fit f ON f.id = l.fit_id
JOIN mas m ON m.id = f.mas_id
WHERE f.mas_id IS NOT NULL
  AND l.motif_nature_operations LIKE 'Remise en service%';
