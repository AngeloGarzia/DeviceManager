package com.devicemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Création / renommage d'une section de parc.
 */
@Data
public class ParcSectionRequest {

    @NotBlank(message = "Le nom de la section est obligatoire")
    @Size(max = 120)
    private String nom;
}
