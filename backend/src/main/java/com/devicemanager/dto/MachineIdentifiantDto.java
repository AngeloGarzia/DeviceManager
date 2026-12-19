package com.devicemanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Identifiant machine avec mot de passe en clair (API authentifiée).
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
    /** Mot de passe restitué en clair. */
    private String motDePasse;
    private String commentaire;
}
