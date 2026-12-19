-- Liens de consultation lecture seule du parc informatique, envoyés par e-mail.

CREATE TABLE parc_public_share (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parc_id BIGINT NOT NULL,
    email VARCHAR(160) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    created_by VARCHAR(80) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_sent_at TIMESTAMP(6) NULL,
    revoked_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_parc_public_share_token (token_hash),
    KEY idx_parc_public_share_parc (parc_id),
    CONSTRAINT fk_parc_public_share_parc FOREIGN KEY (parc_id) REFERENCES parc_informatique (id) ON DELETE CASCADE
);
