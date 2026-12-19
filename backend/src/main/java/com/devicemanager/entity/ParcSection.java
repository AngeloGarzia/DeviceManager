package com.devicemanager.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Section d'un parc informatique (restaurant, bureau, accueil, etc.).
 */
@Entity
@Table(
        name = "parc_section",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_parc_section_nom",
                columnNames = {"parc_id", "nom"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "parc_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_parc_section_parc"))
    private ParcInformatique parc;

    @Column(nullable = false, length = 120)
    private String nom;
}
