package com.devicemanager.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Section d'un parc informatique.
 */
@Data
@Builder
public class ParcSectionDto {
    private Long id;
    private String nom;
    private long machineCount;
}
