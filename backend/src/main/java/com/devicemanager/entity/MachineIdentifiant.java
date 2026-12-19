package com.devicemanager.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Compte / secret associé à une machine (session Windows, admin local, BIOS, BitLocker…).
 * Le mot de passe est stocké chiffré et n'est restitué qu'au super-administrateur.
 */
@Entity
@Table(name = "machine_identifiant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineIdentifiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_machine_identifiant_machine"))
    private MachineInformatique machine;

    @Column(name = "type_compte", nullable = false, length = 40)
    private String typeCompte;

    @Column(length = 160)
    private String identifiant;

    @Column(name = "mot_de_passe_chiffre", columnDefinition = "TEXT")
    private String motDePasseChiffre;

    @Column(length = 255)
    private String commentaire;
}
