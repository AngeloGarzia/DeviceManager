package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Machine du parc avec attributs Windows. Les mots de passe restent réservés au super-administrateur.
 */
@Data
@Builder
public class MachineInformatiqueResponse {
    private Long id;
    private Long parcId;
    private Long sectionId;
    private String sectionNom;
    private String nom;
    private String nomAppareil;
    private String fabricant;
    private String modele;
    private String numeroSerie;
    private String typeSysteme;
    private String styletTactile;
    private String osNom;
    private String osVersion;
    private String osEdition;
    private String osBuild;
    private String osArchitecture;
    private String dateInstallationOs;
    private String productId;
    private String proprietaireEnregistre;
    private String organisationEnregistree;
    private String processeur;
    private String ramInstallee;
    private String ramUtilisable;
    private String carteMereFabricant;
    private String carteMereProduit;
    private String biosVersion;
    private String biosDate;
    private String biosMode;
    private String gpu;
    private String disques;
    private String domaineGroupe;
    private String adressesMac;
    private String adressesIp;
    private String utilisateurPrincipal;
    private String secureBoot;
    private String bitlocker;
    private String antivirus;
    private String statut;
    private String notes;
    @Builder.Default
    private List<MachineIdentifiantDto> identifiants = new ArrayList<>();
}
