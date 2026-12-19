package com.devicemanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Machine du parc informatique. Appartient à un seul parc, éventuellement à une section.
 * Les attributs reprennent les informations système Windows.
 */
@Entity
@Table(
        name = "machine_informatique",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_machine_informatique_nom_parc",
                columnNames = {"parc_id", "nom"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineInformatique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "parc_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_machine_informatique_parc"))
    private ParcInformatique parc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id",
            foreignKey = @ForeignKey(name = "fk_machine_informatique_section"))
    private ParcSection section;

    @Column(nullable = false, length = 160)
    private String nom;

    @Column(name = "nom_appareil", length = 160)
    private String nomAppareil;
    @Column(length = 120)
    private String fabricant;
    @Column(length = 120)
    private String modele;
    @Column(name = "numero_serie", length = 120)
    private String numeroSerie;
    @Column(name = "type_systeme", length = 80)
    private String typeSysteme;
    @Column(name = "stylet_tactile", length = 80)
    private String styletTactile;

    @Column(name = "os_nom", length = 160)
    private String osNom;
    @Column(name = "os_version", length = 80)
    private String osVersion;
    @Column(name = "os_edition", length = 120)
    private String osEdition;
    @Column(name = "os_build", length = 80)
    private String osBuild;
    @Column(name = "os_architecture", length = 40)
    private String osArchitecture;
    @Column(name = "date_installation_os", length = 80)
    private String dateInstallationOs;
    @Column(name = "product_id", length = 80)
    private String productId;
    @Column(name = "proprietaire_enregistre", length = 160)
    private String proprietaireEnregistre;
    @Column(name = "organisation_enregistree", length = 160)
    private String organisationEnregistree;

    @Column(length = 200)
    private String processeur;
    @Column(name = "ram_installee", length = 80)
    private String ramInstallee;
    @Column(name = "ram_utilisable", length = 80)
    private String ramUtilisable;
    @Column(name = "carte_mere_fabricant", length = 120)
    private String carteMereFabricant;
    @Column(name = "carte_mere_produit", length = 120)
    private String carteMereProduit;
    @Column(name = "bios_version", length = 120)
    private String biosVersion;
    @Column(name = "bios_date", length = 80)
    private String biosDate;
    @Column(name = "bios_mode", length = 40)
    private String biosMode;
    @Column(length = 200)
    private String gpu;
    @Column(columnDefinition = "TEXT")
    private String disques;

    @Column(name = "domaine_groupe", length = 160)
    private String domaineGroupe;
    @Column(name = "adresses_mac", length = 255)
    private String adressesMac;
    @Column(name = "adresses_ip", length = 255)
    private String adressesIp;
    @Column(name = "utilisateur_principal", length = 120)
    private String utilisateurPrincipal;

    @Column(name = "secure_boot", length = 40)
    private String secureBoot;
    @Column(length = 80)
    private String bitlocker;
    @Column(length = 120)
    private String antivirus;

    @Column(nullable = false, length = 40)
    @Builder.Default
    private String statut = "EN_SERVICE";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "machine", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MachineIdentifiant> identifiants = new ArrayList<>();
}
