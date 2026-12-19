package com.devicemanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Identifiant machine. Le mot de passe n'est restitué en clair qu'au super-administrateur.
 * Constructeurs explicites requis avec {@code @Builder} pour Jackson.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineIdentifiantDto {
    private Long id;
    private String typeCompte;
    private String identifiant;
    /** Mot de passe en clair, uniquement pour un super-administrateur. */
    private String motDePasse;
    /** Indique qu'un mot de passe chiffré est enregistré, sans le révéler. */
    private Boolean motDePasseDefini;
    private String commentaire;
}
