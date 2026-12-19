package com.devicemanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Lien de consultation lecture seule d'un parc informatique, destiné à un e-mail externe.
 * Le jeton n'est stocké que sous forme de hash SHA-256.
 */
@Entity
@Table(name = "parc_public_share")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcPublicShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parc_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_parc_public_share_parc"))
    private ParcInformatique parc;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "created_by", length = 80)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    /** Indique si le lien peut encore ouvrir le parc. */
    public boolean isActive() {
        return revokedAt == null;
    }
}
