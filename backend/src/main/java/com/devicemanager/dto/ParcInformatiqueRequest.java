package com.devicemanager.dto;

import com.devicemanager.dto.coordonnees.AdressePostaleDto;
import com.devicemanager.dto.coordonnees.EmailCoordDto;
import com.devicemanager.dto.coordonnees.ReseauSocialDto;
import com.devicemanager.dto.coordonnees.TelephoneCoordDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Mise à jour d'un parc informatique (mêmes règles d'organisation qu'un atelier).
 */
@Data
public class ParcInformatiqueRequest {

    @NotBlank(message = "Le nom du parc est obligatoire")
    @Size(max = 160)
    private String nom;

    @Valid
    private AdressePostaleDto adresse;

    @Valid
    private List<EmailCoordDto> emails = new ArrayList<>();

    @Valid
    private List<TelephoneCoordDto> telephones = new ArrayList<>();

    @Valid
    private List<ReseauSocialDto> reseauxSociaux = new ArrayList<>();

    private List<Long> responsableIds = new ArrayList<>();

    @JsonProperty("utilise")
    private Boolean utilise;
}
