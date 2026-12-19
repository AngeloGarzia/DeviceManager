package com.devicemanager.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Création / mise à jour d'une machine informatique.
 */
@Data
public class MachineInformatiqueRequest {

    @NotBlank(message = "Le nom de la machine est obligatoire")
    @Size(max = 160)
    private String nom;

    private Long sectionId;

    @Size(max = 160) private String nomAppareil;
    @Size(max = 120) private String fabricant;
    @Size(max = 120) private String modele;
    @Size(max = 120) private String numeroSerie;
    @Size(max = 80) private String typeSysteme;
    @Size(max = 80) private String styletTactile;
    @Size(max = 160) private String osNom;
    @Size(max = 80) private String osVersion;
    @Size(max = 120) private String osEdition;
    @Size(max = 80) private String osBuild;
    @Size(max = 40) private String osArchitecture;
    @Size(max = 80) private String dateInstallationOs;
    @Size(max = 80) private String productId;
    @Size(max = 160) private String proprietaireEnregistre;
    @Size(max = 160) private String organisationEnregistree;
    @Size(max = 200) private String processeur;
    @Size(max = 80) private String ramInstallee;
    @Size(max = 80) private String ramUtilisable;
    @Size(max = 120) private String carteMereFabricant;
    @Size(max = 120) private String carteMereProduit;
    @Size(max = 120) private String biosVersion;
    @Size(max = 80) private String biosDate;
    @Size(max = 40) private String biosMode;
    @Size(max = 200) private String gpu;
    private String disques;
    @Size(max = 160) private String domaineGroupe;
    @Size(max = 255) private String adressesMac;
    @Size(max = 255) private String adressesIp;
    @Size(max = 120) private String utilisateurPrincipal;
    @Size(max = 40) private String secureBoot;
    @Size(max = 80) private String bitlocker;
    @Size(max = 120) private String antivirus;
    @Size(max = 40) private String statut;
    private String notes;

    @Valid
    private List<MachineIdentifiantDto> identifiants = new ArrayList<>();
}
