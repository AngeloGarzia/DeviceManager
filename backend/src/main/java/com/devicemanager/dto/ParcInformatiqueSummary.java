package com.devicemanager.dto;

import com.devicemanager.dto.coordonnees.CoordonneesDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue synthétique d'un parc informatique de casino.
 */
@Data
@Builder
public class ParcInformatiqueSummary {
    private Long id;
    private String nom;
    private Long casinoId;
    private String casinoNom;
    private Long groupeId;
    private String groupeNom;
    private String label;
    private CoordonneesDto coordonnees;
    @Builder.Default
    private List<AtelierResponsableDto> responsables = new ArrayList<>();
    @Builder.Default
    private List<ParcSectionDto> sections = new ArrayList<>();
    @Builder.Default
    @JsonProperty("utilise")
    private boolean utilise = true;
    private long machineCount;
}
