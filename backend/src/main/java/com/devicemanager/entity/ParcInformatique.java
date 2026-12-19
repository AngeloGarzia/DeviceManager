package com.devicemanager.entity;

import com.devicemanager.entity.coordonnees.Coordonnees;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Parc informatique d'un casino — pendant organisationnel de l'atelier,
 * avec des attributs propres (sections, machines Windows).
 */
@Entity
@Table(name = "parc_informatique")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcInformatique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nom;

    /** Un casino possède exactement un parc informatique. */
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "casino_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_parc_informatique_casino"))
    private Casino casino;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "coordonnees_id", foreignKey = @ForeignKey(name = "fk_parc_informatique_coordonnees"))
    private Coordonnees coordonnees;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "parc_informatique_responsable",
            joinColumns = @JoinColumn(name = "parc_id",
                    foreignKey = @ForeignKey(name = "fk_parc_resp_parc")),
            inverseJoinColumns = @JoinColumn(name = "user_id",
                    foreignKey = @ForeignKey(name = "fk_parc_resp_user"))
    )
    @Builder.Default
    private Set<User> responsables = new HashSet<>();

    @Column(name = "utilise", nullable = false)
    @Builder.Default
    private boolean utilise = true;

    @OneToMany(mappedBy = "parc", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ParcSection> sections = new ArrayList<>();
}
