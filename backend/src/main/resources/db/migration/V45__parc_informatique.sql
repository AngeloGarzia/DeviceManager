-- Parc informatique casino (parallèle aux ateliers) + sections + machines Windows.

CREATE TABLE parc_informatique (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(160) NOT NULL,
    casino_id BIGINT NOT NULL,
    coordonnees_id BIGINT NULL,
    utilise BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parc_informatique_casino (casino_id),
    CONSTRAINT fk_parc_informatique_casino FOREIGN KEY (casino_id) REFERENCES casino (id),
    CONSTRAINT fk_parc_informatique_coordonnees FOREIGN KEY (coordonnees_id) REFERENCES coordonnees (id)
);

CREATE TABLE parc_informatique_responsable (
    parc_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (parc_id, user_id),
    CONSTRAINT fk_parc_resp_parc FOREIGN KEY (parc_id) REFERENCES parc_informatique (id) ON DELETE CASCADE,
    CONSTRAINT fk_parc_resp_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE parc_section (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parc_id BIGINT NOT NULL,
    nom VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parc_section_nom (parc_id, nom),
    CONSTRAINT fk_parc_section_parc FOREIGN KEY (parc_id) REFERENCES parc_informatique (id) ON DELETE CASCADE
);

CREATE TABLE machine_informatique (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parc_id BIGINT NOT NULL,
    section_id BIGINT NULL,
    nom VARCHAR(160) NOT NULL,
    -- Identification Windows (msinfo32 / Paramètres > Système > Informations)
    nom_appareil VARCHAR(160) NULL,
    fabricant VARCHAR(120) NULL,
    modele VARCHAR(120) NULL,
    numero_serie VARCHAR(120) NULL,
    type_systeme VARCHAR(80) NULL,
    stylet_tactile VARCHAR(80) NULL,
    -- Système d'exploitation
    os_nom VARCHAR(160) NULL,
    os_version VARCHAR(80) NULL,
    os_edition VARCHAR(120) NULL,
    os_build VARCHAR(80) NULL,
    os_architecture VARCHAR(40) NULL,
    date_installation_os VARCHAR(80) NULL,
    product_id VARCHAR(80) NULL,
    proprietaire_enregistre VARCHAR(160) NULL,
    organisation_enregistree VARCHAR(160) NULL,
    -- Matériel
    processeur VARCHAR(200) NULL,
    ram_installee VARCHAR(80) NULL,
    ram_utilisable VARCHAR(80) NULL,
    carte_mere_fabricant VARCHAR(120) NULL,
    carte_mere_produit VARCHAR(120) NULL,
    bios_version VARCHAR(120) NULL,
    bios_date VARCHAR(80) NULL,
    bios_mode VARCHAR(40) NULL,
    gpu VARCHAR(200) NULL,
    disques TEXT NULL,
    -- Réseau / domaine
    domaine_groupe VARCHAR(160) NULL,
    adresses_mac VARCHAR(255) NULL,
    adresses_ip VARCHAR(255) NULL,
    utilisateur_principal VARCHAR(120) NULL,
    -- Sécurité Windows
    secure_boot VARCHAR(40) NULL,
    bitlocker VARCHAR(80) NULL,
    antivirus VARCHAR(120) NULL,
    statut VARCHAR(40) NOT NULL DEFAULT 'EN_SERVICE',
    notes TEXT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_machine_informatique_nom_parc (parc_id, nom),
    CONSTRAINT fk_machine_informatique_parc FOREIGN KEY (parc_id) REFERENCES parc_informatique (id),
    CONSTRAINT fk_machine_informatique_section FOREIGN KEY (section_id) REFERENCES parc_section (id)
);

CREATE TABLE machine_identifiant (
    id BIGINT NOT NULL AUTO_INCREMENT,
    machine_id BIGINT NOT NULL,
    type_compte VARCHAR(40) NOT NULL,
    identifiant VARCHAR(160) NULL,
    mot_de_passe_chiffre TEXT NULL,
    commentaire VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_machine_identifiant_machine FOREIGN KEY (machine_id) REFERENCES machine_informatique (id) ON DELETE CASCADE
);

INSERT INTO parc_informatique (nom, casino_id, utilise)
SELECT CONCAT('Parc informatique — ', c.nom), c.id, c.utilise
FROM casino c
WHERE NOT EXISTS (
    SELECT 1 FROM parc_informatique p WHERE p.casino_id = c.id
);
